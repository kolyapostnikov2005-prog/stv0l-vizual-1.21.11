package com.example;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class StorageClusterClient implements ClientModInitializer {
    private static final Pattern TRAILING_ROMAN_ENCHANT = Pattern.compile("^(.*\\s)(X|IX|VIII|VII|VI|IV|V|III|II)\\s*$");
    private static final Map<String, String> ROMAN_TO_NUM = Map.of(
            "II", "2", "III", "3", "IV", "4", "V", "5",
            "VI", "6", "VII", "7", "VIII", "8", "IX", "9", "X", "10");

    private static KeyMapping menuKey;
    private static KeyMapping zoomKey;
    private static KeyMapping freelookKey;
    private static KeyMapping teammateKey;
    private static KeyMapping replayKey;

    @Override
    public void onInitializeClient() {
        StorageClusterMod.loadConfig();

        // Defer secondary I/O & Wiki/Profile indexing off the render startup path for faster launch
        CompletableFuture.runAsync(() -> {
            CommandBindManager.load();
            ConfigManager.ensureDefaultProfiles();
            if (FeatureControlClient.isActive("holyassistant", StorageClusterMod.holyAssistantEnabled)) {
                HolyWikiAssistant.ensureSyncedAsync();
            }
        });

        WorldVisualsRenderer.register();
        FeatureControlClient.register();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("storage-cluster-finder", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.storage-cluster-finder.menu", com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.storage-cluster-finder.zoom", com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));
        freelookKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.storage-cluster-finder.freelook", com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, category));
        teammateKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.storage-cluster-finder.teammate", com.mojang.blaze3d.platform.InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_MIDDLE, category));
        replayKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.storage-cluster-finder.replay", com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F9, category));

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> EventTracker.onChatMessage(message));
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, timestamp) -> EventTracker.onChatMessage(message));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            HolyWikiOverlay.onScreenOpened(screen);
            if (HolyWikiOverlay.isVisibleFor(screen)) {
                ScreenEvents.afterRender(screen).register((s, guiGraphics, mouseX, mouseY, tickDelta) -> HolyWikiOverlay.render(s, guiGraphics, mouseX, mouseY));
                ScreenMouseEvents.allowMouseClick(screen).register((s, event) -> !HolyWikiOverlay.mouseClicked(s, event));
                ScreenMouseEvents.allowMouseDrag(screen).register((s, event, horiz, vert) -> !HolyWikiOverlay.mouseDragged(s, event));
                ScreenMouseEvents.allowMouseRelease(screen).register((s, event) -> !HolyWikiOverlay.mouseReleased(s));
                ScreenMouseEvents.allowMouseScroll(screen).register((s, mx, my, hAmt, vAmt) -> !HolyWikiOverlay.mouseScrolled(s, mx, my, vAmt));
                ScreenKeyboardEvents.allowKeyPress(screen).register((s, event) -> !HolyWikiOverlay.keyPressed(s, event));
            }
        });

        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            if (FeatureControlClient.isActive("numericenchants", StorageClusterMod.numericEnchantsEnabled) && lines.size() > 1) {
                for (int i = 1; i < lines.size(); ++i) {
                    String arabic;
                    Component comp = lines.get(i);
                    String raw = comp.getString();
                    Matcher m = TRAILING_ROMAN_ENCHANT.matcher(raw);
                    if (!m.matches() || (arabic = ROMAN_TO_NUM.get(m.group(2))) == null) continue;
                    lines.set(i, Component.literal(m.group(1) + arabic).setStyle(comp.getStyle()));
                }
            }
            AuctionHelper.appendTooltipPrice(stack, lines);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen != null) continue;
                client.setScreen(new VisualsMenuScreen(true));
            }
            while (replayKey.consumeClick()) {
                if (!FeatureControlClient.isBlocked("replay")) {
                    ReplayRollbackManager.triggerManualClip();
                }
            }

            StorageClusterMod.zoomHolding = FeatureControlClient.isActive("zoom", StorageClusterMod.zoomEnabled)
                    && client.screen == null && zoomKey.isDown();
            FreelookState.update(client, FeatureControlClient.isActive("freelook", StorageClusterMod.freelookEnabled) && freelookKey.isDown());

            ReplayRollbackManager.tick(client);

            if (client.level == null || client.player == null) {
                WorldVisualsRenderer.tick(client);
                TpsTracker.reset();
                return;
            }
            while (teammateKey.consumeClick()) {
                if (client.screen != null) continue;
                TeammateTracker.toggleTargetedTeammate(client);
            }
            if (FeatureControlClient.isActive("togglesprint", StorageClusterMod.toggleSprintEnabled) && client.screen == null && client.options.keyUp.isDown()
                    && !client.player.isShiftKeyDown() && !client.player.isUsingItem()
                    && !client.player.horizontalCollision && client.player.getFoodData().getFoodLevel() > 6) {
                client.player.setSprinting(true);
            }
            CommandBindManager.tick(client);
            TeammateTracker.update(client);
            EventTracker.tick(client);
            KeystrokesTracker.tick(client);
            WorldVisualsRenderer.tick(client);
            PvpCombatTracker.tick(client);
        });

        HudRenderCallback.EVENT.register((guiGraphics, tickDelta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) {
                return;
            }
            if (mc.screen instanceof HudEditorScreen) {
                return;
            }
            if (FeatureControlClient.isActive("watermark", StorageClusterMod.watermarkEnabled)) {
                HolyWorldHud.renderWatermark(guiGraphics, mc, false);
            }
            if (FeatureControlClient.isActive("cooldowns", StorageClusterMod.cooldownsEnabled)) {
                HolyWorldHud.renderCooldowns(guiGraphics, mc, false, false);
            }
            if (FeatureControlClient.isActive("buffs", StorageClusterMod.buffsEnabled)) {
                HolyWorldHud.renderBuffs(guiGraphics, mc, false, false);
            }
            if (FeatureControlClient.isActive("armorhud", StorageClusterMod.armorHudEnabled)) {
                HolyWorldHud.renderArmorHud(guiGraphics, mc, false, false);
            }
            if (FeatureControlClient.isActive("teammatearmor", StorageClusterMod.teammateArmorEnabled)) {
                HolyWorldHud.renderTeammateArmor(guiGraphics, mc, false, false);
            }
            if (FeatureControlClient.isActive("eventshud", StorageClusterMod.eventsHudEnabled)) {
                HolyWorldHud.renderEventsHud(guiGraphics, mc, false, false);
            }
            if (StorageClusterMod.pvpCounterEnabled) {
                HolyWorldHud.renderPvpCounter(guiGraphics, mc, false, false);
            }
            if (StorageClusterMod.hpHudEnabled) {
                HolyWorldHud.renderHpHud(guiGraphics, mc, false);
            }
            if (StorageClusterMod.coordsHudEnabled) {
                HolyWorldHud.renderCoordsHud(guiGraphics, mc, false);
            }
            if (FeatureControlClient.isActive("targethud", StorageClusterMod.targetHudEnabled)) {
                HolyWorldHud.renderTargetHud(guiGraphics, mc, false, false);
            }
            if (StorageClusterMod.sessionHudEnabled) {
                HolyWorldHud.renderSessionHud(guiGraphics, mc, false);
            }
            if (StorageClusterMod.comboHudEnabled) {
                HolyWorldHud.renderComboHud(guiGraphics, mc, false, false);
            }
            if (StorageClusterMod.arrayListHudEnabled) {
                HolyWorldHud.renderArrayListHud(guiGraphics, mc, false, false);
            }
            if (FeatureControlClient.isActive("keystrokes", StorageClusterMod.keystrokesEnabled)) {
                HolyWorldHud.renderKeystrokes(guiGraphics, mc, false, false);
            }
            HolyWorldHud.renderOffhandAndVignette(guiGraphics, mc);
            UseProgressRenderer.render(guiGraphics, mc);
            ReplayRollbackManager.renderHudBadge(guiGraphics, mc);
            if (FeatureControlClient.isActive("totemalert", StorageClusterMod.lowArmorAlertEnabled)) {
                HolyWorldHud.renderLowArmorAlert(guiGraphics, mc);
            }
            NotificationManager.render(guiGraphics, mc);
        });
    }
}
