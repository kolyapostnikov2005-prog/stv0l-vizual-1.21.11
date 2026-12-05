/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Gui
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.PlayerFaceRenderer
 *  net.minecraft.client.multiplayer.PlayerInfo
 *  net.minecraft.client.player.AbstractClientPlayer
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.client.renderer.RenderPipelines
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Holder
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.resources.Identifier
 *  net.minecraft.util.Mth
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectCategory
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Inventory
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.entity.player.PlayerSkin
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemCooldowns
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 */
package com.example;

import com.example.CommandBindManager;
import com.example.CooldownTracker;
import com.example.EventTracker;
import com.example.GuiShapeUtils;
import com.example.KeystrokesTracker;
import com.example.PvpCombatTracker;
import com.example.StorageClusterMod;
import com.example.TeammateTracker;
import com.example.ThemeManager;
import com.example.TpsTracker;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public final class HolyWorldHud {
    private static final int CARD_RADIUS = 5;
    private static final long SESSION_START_MS = System.currentTimeMillis();
    private static final DateTimeFormatter CLOCK_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static float animatedTargetHp = 20.0f;
    private static float animatedTargetTrailHp = 20.0f;
    private static int lastTargetId = -1;
    private static final List<CoreItem> CORE_ITEMS = List.of(new CoreItem(Items.NETHERITE_SCRAP, "\u0422\u0440\u0430\u043f\u043a\u0430"), new CoreItem(Items.SNOWBALL, "\u041a\u043e\u043c \u0441\u043d\u0435\u0433\u0430"), new CoreItem(Items.ENDER_PEARL, "\u042d\u043d\u0434\u0435\u0440 \u0436\u0435\u043c\u0447\u0443\u0433"));
    private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final Map<Identifier, String> HOLYWORLD_FALLBACK_NAMES = HolyWorldHud.createFallbackNames();

    private HolyWorldHud() {
    }

    private static Map<Identifier, String> createFallbackNames() {
        HashMap<Identifier, String> map = new HashMap<Identifier, String>();
        map.put(BuiltInRegistries.ITEM.getKey(Items.NETHERITE_SCRAP), "\u0422\u0440\u0430\u043f\u043a\u0430");
        map.put(BuiltInRegistries.ITEM.getKey(Items.SNOWBALL), "\u041a\u043e\u043c \u0441\u043d\u0435\u0433\u0430");
        map.put(BuiltInRegistries.ITEM.getKey(Items.ENDER_PEARL), "\u042d\u043d\u0434\u0435\u0440 \u0436\u0435\u043c\u0447\u0443\u0433");
        map.put(BuiltInRegistries.ITEM.getKey(Items.PRISMARINE_SHARD), "\u0412\u0437\u0440\u044b\u0432\u043d\u0430\u044f \u0442\u0440\u0430\u043f\u043a\u0430");
        map.put(BuiltInRegistries.ITEM.getKey(Items.DRIED_KELP), "\u041f\u043b\u0430\u0441\u0442");
        map.put(BuiltInRegistries.ITEM.getKey(Items.NETHER_STAR), "\u0421\u0442\u0430\u043d");
        map.put(BuiltInRegistries.ITEM.getKey(Items.ENDER_EYE), "\u0414\u0435\u0437\u043e\u0440\u0438\u0435\u043d\u0442\u0430\u0446\u0438\u044f");
        map.put(BuiltInRegistries.ITEM.getKey(Items.SUGAR), "\u042f\u0432\u043d\u0430\u044f \u043f\u044b\u043b\u044c");
        map.put(BuiltInRegistries.ITEM.getKey(Items.PHANTOM_MEMBRANE), "\u0411\u043e\u0436\u044c\u044f \u0430\u0443\u0440\u0430");
        map.put(BuiltInRegistries.ITEM.getKey(Items.FIRE_CHARGE), "\u041e\u0433\u043d\u0435\u043d\u043d\u044b\u0439 \u0448\u0430\u0440");
        map.put(BuiltInRegistries.ITEM.getKey(Items.WIND_CHARGE), "\u0417\u0430\u0440\u044f\u0434 \u0432\u0435\u0442\u0440\u0430");
        map.put(BuiltInRegistries.ITEM.getKey(Items.CHORUS_FRUIT), "\u0425\u043e\u0440\u0443\u0441");
        map.put(BuiltInRegistries.ITEM.getKey(Items.GOLDEN_APPLE), "\u0417\u043e\u043b\u043e\u0442\u043e\u0435 \u044f\u0431\u043b\u043e\u043a\u043e");
        map.put(BuiltInRegistries.ITEM.getKey(Items.ENCHANTED_GOLDEN_APPLE), "\u0427\u0430\u0440\u043a\u0430");
        map.put(BuiltInRegistries.ITEM.getKey(Items.TOTEM_OF_UNDYING), "\u0422\u043e\u0442\u0435\u043c");
        return map;
    }

    public static WidgetBounds renderWatermark(GuiGraphics guiGraphics, Minecraft mc, boolean highlighted) {
        PlayerInfo info;
        if (mc.player == null) {
            return null;
        }
        int fps = mc.getFps();
        int ping = 0;
        if (mc.getConnection() != null && (info = mc.getConnection().getPlayerInfo(mc.player.getUUID())) != null) {
            ping = info.getLatency();
        }
        double bps = Math.hypot(mc.player.getX() - mc.player.xo, mc.player.getZ() - mc.player.zo) * 20.0;
        String brand = "STV0l VIZUAL";
        String tail = StorageClusterMod.watermarkStyle == 2 ? String.format(" \u2022 %d FPS \u2022 %dms", fps, ping) : String.format("  |  %d FPS  |  %dms  |  %.1f BPS", fps, ping, bps);
        int width = mc.font.width(brand + tail) + 16;
        int height = 16;
        float scale = StorageClusterMod.watermarkScale;
        int scaledW = Math.round((float)width * scale);
        int scaledH = Math.round((float)height * scale);
        int x = HolyWorldHud.clampX(StorageClusterMod.watermarkX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(StorageClusterMod.watermarkY, scaledH, guiGraphics.guiHeight());
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)x, (float)y);
        guiGraphics.pose().scale(scale);
        if (StorageClusterMod.watermarkStyle == 1) {
            int gradTop = ThemeManager.withAlpha(ThemeManager.primaryArgb(), 145);
            int gradBot = ThemeManager.panelBgArgb();
            GuiShapeUtils.fillRoundedRect(guiGraphics, 0, 0, width, height, StorageClusterMod.cardRadius, gradBot);
            guiGraphics.fillGradient(1, 1, width - 1, height / 2 + 2, gradTop, gradBot);
            GuiShapeUtils.drawRoundedBorder(guiGraphics, 0, 0, width, height, StorageClusterMod.cardRadius, highlighted ? ThemeManager.accentArgb() : ThemeManager.animatedGradientArgb(0.0f));
        } else {
            HolyWorldHud.drawCardFrame(guiGraphics, 0, 0, width, height, highlighted);
        }
        int brandColor = StorageClusterMod.watermarkStyle == 1 ? ThemeManager.animatedGradientArgb(0.15f) : ThemeManager.accentArgb();
        guiGraphics.drawString(mc.font, brand, 8, 4, brandColor, false);
        guiGraphics.drawString(mc.font, tail, 8 + mc.font.width(brand), 4, -1906448, false);
        guiGraphics.pose().popMatrix();
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    public static WidgetBounds renderHpHud(GuiGraphics guiGraphics, Minecraft mc, boolean highlighted) {
        if (mc.player == null) {
            return null;
        }
        float hp = Math.max(0.0f, mc.player.getHealth());
        float maxHp = Math.max(1.0f, mc.player.getMaxHealth());
        float abs = Math.max(0.0f, mc.player.getAbsorptionAmount());
        String hpStr = String.format("%.1f", Float.valueOf(hp));
        String absStr = abs > 0.05f ? String.format(" +%.1f", Float.valueOf(abs)) : "";
        String full = "\u2665 " + hpStr + absStr;
        int width = Math.max(58, mc.font.width(full) + 14);
        int height = 16;
        float scale = StorageClusterMod.hpHudScale;
        int scaledW = Math.round((float)width * scale);
        int scaledH = Math.round((float)height * scale);
        int x = HolyWorldHud.clampX(StorageClusterMod.hpHudX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(StorageClusterMod.hpHudY, scaledH, guiGraphics.guiHeight());
        float ratio = hp / maxHp;
        int hpColor = ratio > 0.65f ? -11870592 : (ratio > 0.35f ? -278748 : -495247);
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)x, (float)y);
        guiGraphics.pose().scale(scale);
        HolyWorldHud.drawCardFrame(guiGraphics, 0, 0, width, height, highlighted);
        guiGraphics.drawString(mc.font, "\u2665", 7, 4, -1096636, false);
        int numX = 7 + mc.font.width("\u2665 ");
        guiGraphics.drawString(mc.font, hpStr, numX, 4, hpColor, false);
        if (!absStr.isEmpty()) {
            guiGraphics.drawString(mc.font, absStr, numX + mc.font.width(hpStr), 4, -340971, false);
        }
        guiGraphics.pose().popMatrix();
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    public static WidgetBounds renderCoordsHud(GuiGraphics guiGraphics, Minecraft mc, boolean highlighted) {
        if (mc.player == null || mc.level == null) {
            return null;
        }
        BlockPos pos = mc.player.blockPosition();
        String dir = HolyWorldHud.facingLabel(mc.player.getYRot());
        String dim = mc.level.dimension() == Level.NETHER ? "\u00a7c\u0410\u0434" : (mc.level.dimension() == Level.END ? "\u00a7d\u042d\u043d\u0434" : "\u00a7a\u041c\u0438\u0440");
        String coordsPart = String.format("%d / %d / %d", pos.getX(), pos.getY(), pos.getZ());
        String biomePart = StorageClusterMod.coordsShowBiome ? HolyWorldHud.formatBiome(mc, pos) : "";
        String full = "XYZ: " + coordsPart + "  \u2022  " + dir + "  \u2022  " + ChatFormatting.stripFormatting((String)dim) + (String)(biomePart.isEmpty() ? "" : "  \u2022  " + biomePart);
        int width = Math.max(120, mc.font.width(full) + 14);
        int height = 16;
        float scale = StorageClusterMod.coordsHudScale;
        int scaledW = Math.round((float)width * scale);
        int scaledH = Math.round((float)height * scale);
        int x = HolyWorldHud.clampX(StorageClusterMod.coordsHudX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(StorageClusterMod.coordsHudY, scaledH, guiGraphics.guiHeight());
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)x, (float)y);
        guiGraphics.pose().scale(scale);
        HolyWorldHud.drawCardFrame(guiGraphics, 0, 0, width, height, highlighted);
        guiGraphics.drawString(mc.font, "XYZ: ", 7, 4, ThemeManager.accentArgb(), false);
        int cx = 7 + mc.font.width("XYZ: ");
        guiGraphics.drawString(mc.font, coordsPart, cx, 4, -920071, false);
        String mid = "  \u2022  " + dir + "  \u2022  ";
        int mx = cx + mc.font.width(coordsPart);
        guiGraphics.drawString(mc.font, mid, mx, 4, -7035976, false);
        int dx = mx + mc.font.width(mid);
        guiGraphics.drawString(mc.font, dim, dx, 4, -1, false);
        if (!biomePart.isEmpty()) {
            guiGraphics.drawString(mc.font, "  \u2022  " + biomePart, dx + mc.font.width(dim), 4, -3418655, false);
        }
        guiGraphics.pose().popMatrix();
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    public static WidgetBounds renderTargetHud(GuiGraphics guiGraphics, Minecraft mc, boolean editorPreview, boolean highlighted) {
        float abs;
        float maxHp;
        float hp;
        String name;
        LivingEntity target;
        if (mc.player == null) {
            return null;
        }
        String rawName = "";
        AbstractClientPlayer facePlayer = null;
        List<ItemStack> targetArmor = List.of();
        Entity entity = mc.crosshairPickEntity;
        if (entity instanceof LivingEntity && !(target = (LivingEntity)entity).isInvisibleTo((Player)mc.player)) {
            rawName = target.getScoreboardName();
            name = HolyWorldHud.trimToMax(ChatFormatting.stripFormatting((String)target.getDisplayName().getString()), 16);
            hp = Math.max(0.0f, target.getHealth());
            maxHp = Math.max(1.0f, target.getMaxHealth());
            abs = Math.max(0.0f, target.getAbsorptionAmount());
            if (target instanceof AbstractClientPlayer) {
                AbstractClientPlayer acp = (AbstractClientPlayer)target;
                facePlayer = acp;
            }
            if (target instanceof Player) {
                Player p = (Player)target;
                targetArmor = HolyWorldHud.collectArmor(p);
            }
            if (lastTargetId != target.getId()) {
                lastTargetId = target.getId();
                animatedTargetHp = hp;
                animatedTargetTrailHp = hp;
            } else {
                animatedTargetHp = Mth.lerp((float)0.26f, (float)animatedTargetHp, (float)hp);
                animatedTargetTrailHp = Mth.lerp((float)0.06f, (float)animatedTargetTrailHp, (float)hp);
            }
        } else if (editorPreview) {
            rawName = "Preview";
            name = "\u041a\u0438\u0442-\u0421\u043e\u043f\u0435\u0440\u043d\u0438\u043a";
            hp = 15.5f;
            maxHp = 20.0f;
            abs = 4.0f;
            animatedTargetHp = 15.5f;
            animatedTargetTrailHp = 18.2f;
            facePlayer = mc.player;
            targetArmor = HolyWorldHud.previewArmor();
        } else {
            lastTargetId = -1;
            return null;
        }
        boolean showFace = StorageClusterMod.targetHudShowFace && facePlayer != null;
        int pops = PvpCombatTracker.getPopCountFor(rawName);
        Object popBadge = pops > 0 ? " \u26a1" + pops : "";
        String hpText = String.format("%.1f", Float.valueOf(hp)) + (abs > 0.05f ? String.format(" +%.1f", Float.valueOf(abs)) : "") + " HP" + (String)popBadge;
        int leftPad = showFace ? 32 : 7;
        int armorW = targetArmor.size() * 14;
        int topNeed = leftPad + mc.font.width(name) + 12 + mc.font.width(hpText) + 7;
        int width = Math.max(152, Math.max(topNeed, leftPad + armorW + 10));
        int height = showFace || !targetArmor.isEmpty() ? 36 : 30;
        float scale = StorageClusterMod.targetHudScale;
        int scaledW = Math.round((float)width * scale);
        int scaledH = Math.round((float)height * scale);
        int x = HolyWorldHud.clampX(StorageClusterMod.targetHudX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(StorageClusterMod.targetHudY, scaledH, guiGraphics.guiHeight());
        float ratio = Mth.clamp((float)(animatedTargetHp / maxHp), (float)0.0f, (float)1.0f);
        float trailRatio = Mth.clamp((float)Math.max(ratio, animatedTargetTrailHp / maxHp), (float)0.0f, (float)1.0f);
        int barColor = ratio > 0.6f ? -11870592 : (ratio > 0.3f ? -278748 : -495247);
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)x, (float)y);
        guiGraphics.pose().scale(scale);
        HolyWorldHud.drawCardFrame(guiGraphics, 0, 0, width, height, highlighted);
        if (showFace) {
            GuiShapeUtils.fillRoundedRect(guiGraphics, 5, 5, 24, 24, 3, -1442048213);
            PlayerFaceRenderer.draw((GuiGraphics)guiGraphics, (PlayerSkin)facePlayer.getSkin(), (int)6, (int)6, (int)22);
        }
        guiGraphics.drawString(mc.font, name, leftPad, 5, -460036, false);
        guiGraphics.drawString(mc.font, hpText, width - 7 - mc.font.width(hpText), 5, pops > 0 ? -278748 : ThemeManager.accentArgb(), false);
        if (!targetArmor.isEmpty()) {
            int ax = leftPad;
            for (ItemStack itemStack : targetArmor) {
                guiGraphics.pose().pushMatrix();
                guiGraphics.pose().translate((float)ax, 14.0f);
                guiGraphics.pose().scale(0.68f);
                guiGraphics.renderItem(itemStack, 0, 0);
                guiGraphics.pose().popMatrix();
                ax += 13;
            }
        }
        int barX = leftPad;
        int barY = height - 10;
        int n = width - leftPad - 7;
        GuiShapeUtils.fillRoundedRect(guiGraphics, barX, barY, n, 5, 2, -15393748);
        int trailW = Math.max(2, Math.round((float)n * trailRatio));
        GuiShapeUtils.fillRoundedRect(guiGraphics, barX, barY, trailW, 5, 2, -1141070427);
        int fillW = Math.max(2, Math.round((float)n * ratio));
        GuiShapeUtils.fillRoundedRect(guiGraphics, barX, barY, fillW, 5, 2, barColor);
        guiGraphics.pose().popMatrix();
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    public static WidgetBounds renderComboHud(GuiGraphics guiGraphics, Minecraft mc, boolean editorPreview, boolean highlighted) {
        if (mc.player == null) {
            return null;
        }
        int combo = PvpCombatTracker.getComboCount();
        int hits = PvpCombatTracker.getSessionHits();
        int pops = PvpCombatTracker.getTotalPoppedVisible();
        if (combo == 0 && hits == 0 && pops == 0 && !editorPreview) {
            return null;
        }
        int shownCombo = editorPreview && combo == 0 ? 4 : combo;
        Object comboPart = shownCombo > 0 ? "COMBO x" + shownCombo : "PvP \u0421\u0442\u0430\u0442";
        String sub = String.format("  \u2022  \u0423\u0434\u0430\u0440\u044b: %d  \u2022  \u0422\u043e\u0442\u0435\u043c\u044b: %d", editorPreview && hits == 0 ? 18 : hits, editorPreview && pops == 0 ? 2 : pops);
        int width = Math.max(120, mc.font.width((String)comboPart + sub) + 16);
        int height = 16;
        float scale = StorageClusterMod.comboHudScale;
        int scaledW = Math.round((float)width * scale);
        int scaledH = Math.round((float)height * scale);
        int x = HolyWorldHud.clampX(StorageClusterMod.comboHudX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(StorageClusterMod.comboHudY, scaledH, guiGraphics.guiHeight());
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)x, (float)y);
        guiGraphics.pose().scale(scale);
        HolyWorldHud.drawCardFrame(guiGraphics, 0, 0, width, height, highlighted);
        guiGraphics.drawString(mc.font, (String)comboPart, 7, 4, shownCombo >= 3 ? -340971 : ThemeManager.accentArgb(), false);
        guiGraphics.drawString(mc.font, sub, 7 + mc.font.width((String)comboPart), 4, -1906448, false);
        guiGraphics.pose().popMatrix();
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    public static void renderOffhandAndVignette(GuiGraphics guiGraphics, Minecraft mc) {
        ItemStack off;
        double bps;
        if (mc.player == null) {
            return;
        }
        int sw = guiGraphics.guiWidth();
        int sh = guiGraphics.guiHeight();
        float dmgAlpha = StorageClusterMod.damageVignetteEnabled ? PvpCombatTracker.getDamageFlashAlpha() : 0.0f;
        float hpRatio = mc.player.getHealth() / Math.max(1.0f, mc.player.getMaxHealth());
        float lowHpAlpha = StorageClusterMod.lowHpPulseEnabled && hpRatio <= 0.3f && mc.player.isAlive() ? 0.28f + 0.18f * (float)Math.sin((double)System.currentTimeMillis() / 180.0) : 0.0f;
        float pulse = Math.max(dmgAlpha * 0.45f, lowHpAlpha);
        if (pulse > 0.02f) {
            int alpha = Math.min(130, Math.round(pulse * 220.0f));
            int col = ThemeManager.withAlpha(dmgAlpha > lowHpAlpha ? -1096636 : -2349530, alpha);
            int thick = 6;
            guiGraphics.fill(0, 0, sw, thick, col);
            guiGraphics.fill(0, sh - thick, sw, sh, col);
            guiGraphics.fill(0, thick, thick, sh - thick, col);
            guiGraphics.fill(sw - thick, thick, sw, sh - thick, col);
        }
        if (StorageClusterMod.speedLinesEnabled && ((bps = Math.hypot(mc.player.getX() - mc.player.xo, mc.player.getZ() - mc.player.zo) * 20.0) > 6.2 || mc.player.isFallFlying())) {
            float speedRatio = Mth.clamp((float)((float)((bps - 5.5) / 14.0)), (float)0.15f, (float)1.0f);
            long phase = System.currentTimeMillis() / 45L;
            int streakCol = ThemeManager.withAlpha(ThemeManager.accentArgb(), Math.round(95.0f * speedRatio));
            for (int i = 0; i < 14; ++i) {
                long seed = (phase + (long)i * 7919L) * 104729L;
                boolean leftSide = i % 2 == 0;
                int sy = (int)Math.abs(seed % (long)Math.max(40, sh - 20)) + 10;
                int len = 18 + (int)((float)Math.abs((seed >> 4) % 34L) * speedRatio);
                int sx = leftSide ? 0 : sw - len;
                guiGraphics.fill(sx, sy, sx + len, sy + 1, streakCol);
            }
        }
        if (StorageClusterMod.offhandHudEnabled && !(off = mc.player.getOffhandItem()).isEmpty()) {
            String countTxt = off.getCount() > 1 ? "x" + off.getCount() : "1";
            int px = sw / 2 + 98;
            int py = sh - 21;
            int pw = 24 + mc.font.width(countTxt);
            if (px + pw < sw - 4) {
                GuiShapeUtils.drawStyledCard(guiGraphics, px, py, pw, 20, false);
                guiGraphics.renderItem(off, px + 3, py + 2);
                guiGraphics.drawString(mc.font, countTxt, px + 20, py + 6, -920071, false);
            }
        }
        if (FeatureControlClient.isActive("totemhud", StorageClusterMod.lowTotemHudEnabled)) {
            int totems = HolyWorldHud.countItem(mc.player.getInventory(), Items.TOTEM_OF_UNDYING);
            if (totems > 0 || mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING) || (FeatureControlClient.isActive("combattimer", StorageClusterMod.combatTimerEnabled) && PvpCombatTracker.getCombatSecondsRemaining() > 0.05f)) {
                String totemTxt = "\u0422\u043e\u0442: " + totems;
                int tx = sw / 2 - 98 - (24 + mc.font.width(totemTxt));
                int ty = sh - 21;
                if (tx >= 4) {
                    boolean lowWarn = totems <= 1;
                    boolean blink = lowWarn && (System.currentTimeMillis() / 320L) % 2L == 0L;
                    GuiShapeUtils.drawStyledCard(guiGraphics, tx, ty, 24 + mc.font.width(totemTxt), 20, blink);
                    guiGraphics.renderItem(new ItemStack((ItemLike)Items.TOTEM_OF_UNDYING), tx + 3, ty + 2);
                    int tCol = totems == 0 ? -495247 : (totems == 1 ? -278748 : -920071);
                    guiGraphics.drawString(mc.font, totemTxt, tx + 20, ty + 6, tCol, false);
                }
            }
        }
        if (FeatureControlClient.isActive("combattimer", StorageClusterMod.combatTimerEnabled)) {
            float ktSec = PvpCombatTracker.getCombatSecondsRemaining();
            if (ktSec > 0.05f) {
                String ktTxt = String.format("\u2694 \u041a\u0422 %.1f\u0441", Float.valueOf(ktSec));
                int kw = FontHelper.width(mc.font, ktTxt) + 12;
                int kx = (sw - kw) / 2;
                int ky = sh - 54;
                GuiShapeUtils.fillRoundedRect(guiGraphics, kx, ky, kw, 14, 4, 0xCC1E1016);
                GuiShapeUtils.drawRoundedBorder(guiGraphics, kx, ky, kw, 14, 4, ktSec <= 3.0f ? 0xFFFACC15 : 0xFFFB7185);
                FontHelper.draw(guiGraphics, mc.font, ktTxt, kx + 6, ky + 3, 0xFFFEE2E2, false);
            }
        }
    }

    public static WidgetBounds renderArrayListHud(GuiGraphics guiGraphics, Minecraft mc, boolean editorPreview, boolean highlighted) {
        if (mc.player == null) {
            return null;
        }
        ArrayList<String> active = new ArrayList<String>();
        if (FeatureControlClient.isActive("chinahat", StorageClusterMod.chinaHatEnabled)) {
            active.add("ChinaHat");
        }
        if (FeatureControlClient.isActive("jumpcircles", StorageClusterMod.jumpCirclesEnabled)) {
            active.add("JumpCircles");
        }
        if (FeatureControlClient.isActive("trails", StorageClusterMod.trailsEnabled)) {
            active.add("Trails");
        }
        if (FeatureControlClient.isActive("orbitcrystals", StorageClusterMod.orbitCrystalsEnabled)) {
            active.add("OrbitCrystals");
        }
        if (FeatureControlClient.isActive("halo", StorageClusterMod.haloEnabled)) {
            active.add("WhaleHalo");
        }
        if (FeatureControlClient.isActive("feetaura", StorageClusterMod.feetAuraEnabled)) {
            active.add("FeetAura");
        }
        if (FeatureControlClient.isActive("hitparticles", StorageClusterMod.hitParticlesEnabled)) {
            active.add("HitParticles");
        }
        if (FeatureControlClient.isActive("hitmarker", StorageClusterMod.hitmarkerEnabled)) {
            active.add("Hitmarker");
        }
        if (FeatureControlClient.isActive("viewmodel", StorageClusterMod.viewModelEnabled)) {
            active.add("ViewModel");
        }
        if (FeatureControlClient.isActive("fullbright", StorageClusterMod.fullBrightEnabled)) {
            active.add("FullBright");
        }
        if (FeatureControlClient.isActive("aspectratio", StorageClusterMod.aspectRatioEnabled)) {
            active.add(String.format("Aspect %.2f", Float.valueOf(StorageClusterMod.aspectRatioValue)));
        }
        if (FeatureControlClient.isActive("blockoverlay", StorageClusterMod.blockOverlayEnabled)) {
            active.add("BlockOverlay");
        }
        if (FeatureControlClient.isActive("worldparticles", StorageClusterMod.worldParticlesEnabled)) {
            active.add("WorldParticles");
        }
        if (FeatureControlClient.isActive("togglesprint", StorageClusterMod.toggleSprintEnabled)) {
            active.add("ToggleSprint");
        }
        if (FeatureControlClient.isActive("binds", StorageClusterMod.bindsEnabled) && CommandBindManager.getBinds().stream().anyMatch(b -> b.enabled)) {
            active.add("KeyBinds");
        }
        if (active.isEmpty()) {
            if (!editorPreview) {
                return null;
            }
            active.add("STV0l Visuals");
        }
        active.sort((a, b) -> Integer.compare(mc.font.width(b), mc.font.width(a)));
        int maxShown = Math.min(10, active.size());
        int maxW = 60;
        for (int i = 0; i < maxShown; ++i) {
            int w = mc.font.width((String)active.get(i)) + 14;
            if (w <= maxW) continue;
            maxW = w;
        }
        int rowH = 13;
        int height = maxShown * rowH + 2;
        float scale = StorageClusterMod.arrayListHudScale;
        int scaledW = Math.round((float)maxW * scale);
        int scaledH = Math.round((float)height * scale);
        int defaultX = guiGraphics.guiWidth() - scaledW - 10;
        int x = HolyWorldHud.clampX(StorageClusterMod.arrayListHudX < 0 ? defaultX : StorageClusterMod.arrayListHudX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(StorageClusterMod.arrayListHudY, scaledH, guiGraphics.guiHeight());
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)x, (float)y);
        guiGraphics.pose().scale(scale);
        if (highlighted) {
            GuiShapeUtils.drawRoundedBorder(guiGraphics, -2, -2, maxW + 4, height + 4, 5, ThemeManager.accentArgb());
        }
        for (int i = 0; i < maxShown; ++i) {
            String label = (String)active.get(i);
            int pillW = mc.font.width(label) + 12;
            int px = maxW - pillW;
            int py = i * rowH;
            int col = ThemeManager.animatedGradientArgb((float)i * 0.08f);
            GuiShapeUtils.fillRoundedRect(guiGraphics, px, py, pillW, 12, 3, ThemeManager.panelBgArgb());
            guiGraphics.fill(maxW - 2, py + 2, maxW, py + 10, col);
            guiGraphics.drawString(mc.font, label, px + 5, py + 2, col, false);
        }
        guiGraphics.pose().popMatrix();
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    public static WidgetBounds renderSessionHud(GuiGraphics guiGraphics, Minecraft mc, boolean highlighted) {
        if (mc.player == null) {
            return null;
        }
        long elapsedSec = Math.max(0L, (System.currentTimeMillis() - SESSION_START_MS) / 1000L);
        long h = elapsedSec / 3600L;
        long m = elapsedSec % 3600L / 60L;
        long s = elapsedSec % 60L;
        String dur = h > 0L ? String.format("%d:%02d:%02d", h, m, s) : String.format("%02d:%02d", m, s);
        String clock = LocalTime.now().format(CLOCK_FMT);
        String tpsPart = StorageClusterMod.tpsInSessionEnabled ? String.format("  \u2022  %.1f TPS", Float.valueOf(TpsTracker.getTps())) : "";
        String line = clock + "  \u2022  \u0421\u0435\u0441\u0441\u0438\u044f: " + dur + tpsPart;
        int width = Math.max(120, mc.font.width(line) + 16);
        int height = 16;
        float scale = StorageClusterMod.sessionHudScale;
        int scaledW = Math.round((float)width * scale);
        int scaledH = Math.round((float)height * scale);
        int x = HolyWorldHud.clampX(StorageClusterMod.sessionHudX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(StorageClusterMod.sessionHudY, scaledH, guiGraphics.guiHeight());
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)x, (float)y);
        guiGraphics.pose().scale(scale);
        HolyWorldHud.drawCardFrame(guiGraphics, 0, 0, width, height, highlighted);
        guiGraphics.drawString(mc.font, clock, 7, 4, ThemeManager.accentArgb(), false);
        guiGraphics.drawString(mc.font, "  \u2022  \u0421\u0435\u0441\u0441\u0438\u044f: " + dur + tpsPart, 7 + mc.font.width(clock), 4, -1906448, false);
        guiGraphics.pose().popMatrix();
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    private static String formatBiome(Minecraft mc, BlockPos pos) {
        if (mc.level == null) {
            return "";
        }
        String id = mc.level.getBiome(pos).unwrapKey().map(k -> k.identifier().getPath()).orElse("");
        if (id.isEmpty()) {
            return "";
        }
        String clean = id.replace('_', ' ');
        return HolyWorldHud.trimToMax(Character.toUpperCase(clean.charAt(0)) + clean.substring(1), 16);
    }

    public static WidgetBounds renderKeystrokes(GuiGraphics guiGraphics, Minecraft mc, boolean editorPreview, boolean highlighted) {
        if (mc.options == null) {
            return null;
        }
        int keySize = 24;
        int gap = 2;
        int width = keySize * 3 + gap * 2 + 8;
        int height = 6 + keySize * 2 + gap * 2 + 16 + gap + 12;
        float scale = StorageClusterMod.keystrokesScale;
        int scaledW = Math.round((float)width * scale);
        int scaledH = Math.round((float)height * scale);
        int x = HolyWorldHud.clampX(StorageClusterMod.keystrokesX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(StorageClusterMod.keystrokesY, scaledH, guiGraphics.guiHeight());
        boolean up = !editorPreview && mc.options.keyUp.isDown();
        boolean left = !editorPreview && mc.options.keyLeft.isDown();
        boolean down = !editorPreview && mc.options.keyDown.isDown();
        boolean right = !editorPreview && mc.options.keyRight.isDown();
        boolean jump = !editorPreview && mc.options.keyJump.isDown();
        boolean lmb = !editorPreview && mc.options.keyAttack.isDown();
        boolean rmb = !editorPreview && mc.options.keyUse.isDown();
        int lCps = KeystrokesTracker.getLeftCps();
        int rCps = KeystrokesTracker.getRightCps();
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)x, (float)y);
        guiGraphics.pose().scale(scale);
        if (highlighted) {
            GuiShapeUtils.fillRoundedRect(guiGraphics, -2, -2, width + 4, height + 4, 6, 0x44000000);
            GuiShapeUtils.drawRoundedBorder(guiGraphics, -2, -2, width + 4, height + 4, 6, ThemeManager.accentArgb());
        }
        int padX = 4;
        int row0Y = 3;
        int row1Y = row0Y + keySize + gap;
        int row2Y = row1Y + keySize + gap;
        int row3Y = row2Y + 16 + gap;
        HolyWorldHud.drawKeyBox(guiGraphics, mc, padX + keySize + gap, row0Y, keySize, keySize, "W", null, up);
        HolyWorldHud.drawKeyBox(guiGraphics, mc, padX, row1Y, keySize, keySize, "A", null, left);
        HolyWorldHud.drawKeyBox(guiGraphics, mc, padX + keySize + gap, row1Y, keySize, keySize, "S", null, down);
        HolyWorldHud.drawKeyBox(guiGraphics, mc, padX + (keySize + gap) * 2, row1Y, keySize, keySize, "D", null, right);
        int halfMouseW = (keySize * 3 + gap * 2 - gap) / 2;
        HolyWorldHud.drawKeyBox(guiGraphics, mc, padX, row2Y, halfMouseW, 16, "\u041b\u041a\u041c", lCps > 0 ? Integer.toString(lCps) : null, lmb);
        HolyWorldHud.drawKeyBox(guiGraphics, mc, padX + halfMouseW + gap, row2Y, halfMouseW, 16, "\u041f\u041a\u041c", rCps > 0 ? Integer.toString(rCps) : null, rmb);
        int spaceW = keySize * 3 + gap * 2;
        HolyWorldHud.drawKeyBox(guiGraphics, mc, padX, row3Y, spaceW, 12, "\u041f\u0420\u041e\u0411\u0415\u041b", null, jump);
        guiGraphics.pose().popMatrix();
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    private static void drawKeyBox(GuiGraphics g, Minecraft mc, int x, int y, int w, int h, String label, String sub, boolean pressed) {
        int textColor;
        int bg = pressed ? ThemeManager.withAlpha(ThemeManager.primaryArgb(), 180) : ThemeManager.panelBgArgb();
        int border = pressed ? ThemeManager.accentArgb() : ThemeManager.borderArgb();
        GuiShapeUtils.fillRoundedRect(g, x, y, w, h, 4, bg);
        GuiShapeUtils.drawRoundedBorder(g, x, y, w, h, 4, border);
        int n = textColor = pressed ? -1 : -1906448;
        if (sub != null && !sub.isEmpty()) {
            String full = label + " " + sub;
            g.drawCenteredString(mc.font, full, x + w / 2, y + (h - 8) / 2, textColor);
        } else {
            g.drawCenteredString(mc.font, label, x + w / 2, y + (h - 8) / 2, textColor);
        }
    }

    private static String facingLabel(float yRot) {
        float yaw = Mth.wrapDegrees((float)yRot);
        if (yaw >= -22.5f && yaw < 22.5f) {
            return "\u042e (+Z)";
        }
        if (yaw >= 22.5f && yaw < 67.5f) {
            return "\u042e\u0417 (-X+Z)";
        }
        if (yaw >= 67.5f && yaw < 112.5f) {
            return "\u0417 (-X)";
        }
        if (yaw >= 112.5f && yaw < 157.5f) {
            return "\u0421\u0417 (-X-Z)";
        }
        if (yaw >= 157.5f || yaw < -157.5f) {
            return "\u0421 (-Z)";
        }
        if (yaw >= -157.5f && yaw < -112.5f) {
            return "\u0421\u0412 (+X-Z)";
        }
        if (yaw >= -112.5f && yaw < -67.5f) {
            return "\u0412 (+X)";
        }
        return "\u042e\u0412 (+X+Z)";
    }

    public static WidgetBounds renderCooldowns(GuiGraphics guiGraphics, Minecraft mc, boolean editorPreview, boolean highlighted) {
        int n;
        if (mc.player == null) {
            return null;
        }
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        LinkedHashMap<Identifier, CooldownTracker.ActiveCooldown> activeMap = new LinkedHashMap<Identifier, CooldownTracker.ActiveCooldown>();
        ItemCooldowns itemCooldowns = mc.player.getCooldowns();
        if (itemCooldowns instanceof CooldownTracker) {
            CooldownTracker tracker = (CooldownTracker)itemCooldowns;
            for (CooldownTracker.ActiveCooldown activeCooldown : tracker.im_stv0l$getActiveCooldowns(partialTick)) {
                activeMap.put(activeCooldown.group(), activeCooldown);
            }
        }
        Map<Identifier, ItemStack> inventoryByGroup = HolyWorldHud.collectInventoryGroups(mc);
        ArrayList<CooldownRow> rows = new ArrayList<CooldownRow>();
        for (CoreItem core : CORE_ITEMS) {
            String name;
            Identifier group = BuiltInRegistries.ITEM.getKey(core.item());
            CooldownTracker.ActiveCooldown active = (CooldownTracker.ActiveCooldown)activeMap.remove(group);
            ItemStack invStack = inventoryByGroup.get(group);
            ItemStack icon = invStack != null ? invStack : new ItemStack((ItemLike)core.item());
            String string = name = invStack != null ? HolyWorldHud.cleanName(invStack.getHoverName().getString(), core.displayName()) : core.displayName();
            if (active != null) {
                rows.add(new CooldownRow(icon, name, active.remainingSeconds(), active.progress(), true));
                continue;
            }
            if (StorageClusterMod.onlyActiveCooldowns && !editorPreview) continue;
            rows.add(new CooldownRow(icon, name, 0.0f, 0.0f, false));
        }
        for (Object extra : activeMap.values()) {
            ItemStack invStack = inventoryByGroup.get(((CooldownTracker.ActiveCooldown)extra).group());
            ItemStack icon = invStack != null ? invStack : BuiltInRegistries.ITEM.getOptional(((CooldownTracker.ActiveCooldown)extra).group()).map(ItemStack::new).orElse(new ItemStack((ItemLike)Items.CLOCK));
            String fallback = HOLYWORLD_FALLBACK_NAMES.getOrDefault(((CooldownTracker.ActiveCooldown)extra).group(), HolyWorldHud.cleanName(icon.getHoverName().getString(), ((CooldownTracker.ActiveCooldown)extra).group().getPath()));
            String name = invStack != null ? HolyWorldHud.cleanName(invStack.getHoverName().getString(), fallback) : fallback;
            rows.add(new CooldownRow(icon, name, ((CooldownTracker.ActiveCooldown)extra).remainingSeconds(), ((CooldownTracker.ActiveCooldown)extra).progress(), true));
        }
        if (editorPreview && rows.stream().noneMatch(CooldownRow::active)) {
            rows.clear();
            rows.add(new CooldownRow(new ItemStack((ItemLike)Items.NETHERITE_SCRAP), "\u0422\u0440\u0430\u043f\u043a\u0430", 18.4f, 0.61f, true));
            rows.add(new CooldownRow(new ItemStack((ItemLike)Items.SNOWBALL), "\u041a\u043e\u043c \u0441\u043d\u0435\u0433\u0430", 24.0f, 0.8f, true));
            rows.add(new CooldownRow(new ItemStack((ItemLike)Items.ENDER_PEARL), "\u042d\u043d\u0434\u0435\u0440 \u0436\u0435\u043c\u0447\u0443\u0433", 0.0f, 0.0f, false));
        }
        if (rows.isEmpty()) {
            return null;
        }
        n = 154;
        for (CooldownRow row : rows) {
            String timer;
            String string = timer = row.active() ? HolyWorldHud.formatCooldownTime(row.remainingSeconds()) : "\u0413\u043e\u0442\u043e\u0432\u043e";
            int rowNeed = 26 + mc.font.width(row.name()) + 12 + mc.font.width(timer) + 6;
            if (rowNeed <= n) continue;
            n = rowNeed;
        }
        int headerH = 18;
        int rowH = 20;
        int height = headerH + rows.size() * rowH + 4;
        float scale = StorageClusterMod.cooldownsScale;
        int scaledW = Math.round((float)n * scale);
        int scaledH = Math.round((float)height * scale);
        int x = HolyWorldHud.clampX(StorageClusterMod.cooldownsX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(StorageClusterMod.cooldownsY, scaledH, guiGraphics.guiHeight());
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)x, (float)y);
        guiGraphics.pose().scale(scale);
        HolyWorldHud.drawCardFrame(guiGraphics, 0, 0, n, height, highlighted);
        guiGraphics.drawString(mc.font, "Cooldowns", 7, 5, ThemeManager.accentArgb(), false);
        String tag = "HolyWorld";
        guiGraphics.drawString(mc.font, tag, n - 7 - mc.font.width(tag), 5, -10193781, false);
        guiGraphics.fill(5, headerH - 1, n - 5, headerH, ThemeManager.borderArgb());
        for (int i = 0; i < rows.size(); ++i) {
            CooldownRow row = (CooldownRow)rows.get(i);
            int rowY = headerH + 1 + i * rowH;
            guiGraphics.renderItem(row.icon(), 6, rowY + 2);
            int nameColor = row.active() ? -920071 : -3418655;
            guiGraphics.drawString(mc.font, row.name(), 26, rowY + 6, nameColor, false);
            String timerText = row.active() ? HolyWorldHud.formatCooldownTime(row.remainingSeconds()) : "\u0413\u043e\u0442\u043e\u0432\u043e";
            int timerColor = row.active() ? HolyWorldHud.cooldownColor(row.remainingSeconds(), row.progress()) : -11870592;
            guiGraphics.drawString(mc.font, timerText, n - 7 - mc.font.width(timerText), rowY + 6, timerColor, false);
            if (!row.active()) continue;
            int barX = 26;
            int barW = Math.max(10, n - 33);
            int barY = rowY + 17;
            GuiShapeUtils.fillRoundedRect(guiGraphics, barX, barY, barW, 2, 1, -14801608);
            int fillW = Math.max(2, Math.round((float)barW * row.progress()));
            GuiShapeUtils.fillRoundedRect(guiGraphics, barX, barY, fillW, 2, 1, timerColor);
        }
        guiGraphics.pose().popMatrix();
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    public static WidgetBounds renderBuffs(GuiGraphics guiGraphics, Minecraft mc, boolean editorPreview, boolean highlighted) {
        if (mc.player == null) {
            return null;
        }
        ArrayList<BuffRow> rows = new ArrayList<BuffRow>();
        ArrayList<MobEffectInstance> sorted = new ArrayList<MobEffectInstance>(mc.player.getActiveEffects());
        sorted.sort(Comparator.comparing((MobEffectInstance e) -> ((MobEffect)e.getEffect().value()).getCategory() == MobEffectCategory.HARMFUL).thenComparingInt(MobEffectInstance::getDuration));
        for (MobEffectInstance mobEffectInstance : sorted) {
            if (!mobEffectInstance.showIcon() && !mobEffectInstance.isVisible()) continue;
            String baseName = ((MobEffect)mobEffectInstance.getEffect().value()).getDisplayName().getString();
            String label = mobEffectInstance.getAmplifier() > 0 ? baseName + " " + HolyWorldHud.toRoman(mobEffectInstance.getAmplifier() + 1) : baseName;
            boolean infinite = mobEffectInstance.isInfiniteDuration();
            String timeText = infinite ? "\u221e" : HolyWorldHud.formatEffectTime(mobEffectInstance.getDuration());
            boolean harmful = ((MobEffect)mobEffectInstance.getEffect().value()).getCategory() == MobEffectCategory.HARMFUL;
            boolean expiring = !infinite && mobEffectInstance.getDuration() < 200;
            rows.add(new BuffRow((Holder<MobEffect>)mobEffectInstance.getEffect(), HolyWorldHud.trimToMax(label, 22), timeText, harmful, expiring));
        }
        if (rows.isEmpty()) {
            if (!editorPreview) {
                return null;
            }
            rows.add(new BuffRow((Holder<MobEffect>)MobEffects.STRENGTH, "\u0421\u0438\u043b\u0430 II", "02:45", false, false));
            rows.add(new BuffRow((Holder<MobEffect>)MobEffects.SPEED, "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c II", "01:18", false, false));
            rows.add(new BuffRow((Holder<MobEffect>)MobEffects.FIRE_RESISTANCE, "\u041e\u0433\u043d\u0435\u0441\u0442\u043e\u0439\u043a\u043e\u0441\u0442\u044c", "05:00", false, false));
        }
        int width = 150;
        for (BuffRow row : rows) {
            int rowNeed = 23 + mc.font.width(row.name()) + 12 + mc.font.width(row.timeText()) + 7;
            if (rowNeed <= width) continue;
            width = rowNeed;
        }
        int n = 18;
        int rowH = 16;
        int height = n + rows.size() * rowH + 4;
        float scale = StorageClusterMod.buffsScale;
        int scaledW = Math.round((float)width * scale);
        int scaledH = Math.round((float)height * scale);
        int x = HolyWorldHud.clampX(StorageClusterMod.buffsX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(StorageClusterMod.buffsY, scaledH, guiGraphics.guiHeight());
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)x, (float)y);
        guiGraphics.pose().scale(scale);
        HolyWorldHud.drawCardFrame(guiGraphics, 0, 0, width, height, highlighted);
        guiGraphics.drawString(mc.font, "\u0411\u0430\u0444\u044b", 7, 5, ThemeManager.accentArgb(), false);
        String countText = "(" + rows.size() + ")";
        guiGraphics.drawString(mc.font, countText, width - 7 - mc.font.width(countText), 5, -10193781, false);
        guiGraphics.fill(5, n - 1, width - 5, n, ThemeManager.borderArgb());
        for (int i = 0; i < rows.size(); ++i) {
            BuffRow row = (BuffRow)rows.get(i);
            int rowY = n + 2 + i * rowH;
            Identifier sprite = Gui.getMobEffectSprite(row.effect());
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, 6, rowY + 1, 12, 12);
            int nameColor = row.harmful() ? -219739 : -1906448;
            guiGraphics.drawString(mc.font, row.name(), 22, rowY + 3, nameColor, false);
            int timeColor = row.expiringSoon() ? -495247 : ThemeManager.accentArgb();
            guiGraphics.drawString(mc.font, row.timeText(), width - 7 - mc.font.width(row.timeText()), rowY + 3, timeColor, false);
        }
        guiGraphics.pose().popMatrix();
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    public static WidgetBounds renderArmorHud(GuiGraphics guiGraphics, Minecraft mc, boolean editorPreview, boolean highlighted) {
        if (mc.player == null) {
            return null;
        }
        List<ItemStack> equipped = HolyWorldHud.collectArmor((Player)mc.player);
        if (equipped.isEmpty()) {
            if (!editorPreview) {
                return null;
            }
            equipped = HolyWorldHud.previewArmor();
        }
        return HolyWorldHud.renderArmorCard(guiGraphics, mc, "\u0411\u0440\u043e\u043d\u044f", null, equipped, StorageClusterMod.armorX, StorageClusterMod.armorY, StorageClusterMod.armorScale, highlighted);
    }

    public static WidgetBounds renderTeammateArmor(GuiGraphics guiGraphics, Minecraft mc, boolean editorPreview, boolean highlighted) {
        String subLabel;
        String title;
        List<ItemStack> equipped;
        if (mc.player == null) {
            return null;
        }
        Player teammate = TeammateTracker.getNearestVisibleTeammate();
        if (teammate != null) {
            equipped = HolyWorldHud.collectArmor(teammate);
            if (equipped.isEmpty() && !editorPreview) {
                return null;
            }
            title = "\u0422\u0438\u043c\u0435\u0439\u0442";
            subLabel = HolyWorldHud.trimToMax(teammate.getScoreboardName(), 12);
        } else {
            if (!editorPreview) {
                return null;
            }
            equipped = HolyWorldHud.previewArmor();
            title = "\u0422\u0438\u043c\u0435\u0439\u0442";
            subLabel = "\u0421\u041a\u041c \u043d\u0430 \u0438\u0433\u0440\u043e\u043a\u0430";
        }
        if (equipped.isEmpty()) {
            equipped = HolyWorldHud.previewArmor();
        }
        return HolyWorldHud.renderArmorCard(guiGraphics, mc, title, subLabel, equipped, StorageClusterMod.teammateArmorX, StorageClusterMod.teammateArmorY, StorageClusterMod.teammateArmorScale, highlighted);
    }

    public static WidgetBounds renderEventsHud(GuiGraphics guiGraphics, Minecraft mc, boolean editorPreview, boolean highlighted) {
        if (mc.player == null) {
            return null;
        }
        long now = System.currentTimeMillis();
        List<EventTracker.TrackedEntry> entries = EventTracker.getEntries(null);
        ArrayList<String[]> lines = new ArrayList<String[]>();
        int limit = Math.min(4, entries.size());
        for (int i = 0; i < limit; ++i) {
            EventTracker.TrackedEntry e = entries.get(i);
            String prefix = e.kind() == EventTracker.EntryKind.MINE ? "\u26cf " : "\u2605 ";
            String name = HolyWorldHud.trimToMax(prefix + e.title(), 20);
            Object timer = EventTracker.formatRemaining(e, now);
            if (!e.coords().isEmpty()) {
                timer = (String)timer + " [" + e.coords() + "]";
            }
            lines.add(new String[]{name, HolyWorldHud.trimToMax((String)timer, 20), e.kind() == EventTracker.EntryKind.MINE ? "M" : "E"});
        }
        if (lines.isEmpty()) {
            if (!editorPreview) {
                return null;
            }
            lines.add(new String[]{"\u2605 \u0413\u0440\u0443\u0437 / \u0410\u0438\u0440\u0434\u0440\u043e\u043f", "04:12", "E"});
            lines.add(new String[]{"\u26cf \u0410\u0432\u0442\u043e-\u0448\u0430\u0445\u0442\u0430", "08:45", "M"});
        }
        int width = 176;
        for (String[] pair : lines) {
            int need = 14 + mc.font.width(pair[0]) + 10 + mc.font.width(pair[1]);
            if (need <= width) continue;
            width = need;
        }
        int headerH = 18;
        int rowH = 15;
        int height = headerH + lines.size() * rowH + 4;
        float scale = StorageClusterMod.eventsScale;
        int scaledW = Math.round((float)width * scale);
        int scaledH = Math.round((float)height * scale);
        int x = HolyWorldHud.clampX(StorageClusterMod.eventsX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(StorageClusterMod.eventsY, scaledH, guiGraphics.guiHeight());
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)x, (float)y);
        guiGraphics.pose().scale(scale);
        HolyWorldHud.drawCardFrame(guiGraphics, 0, 0, width, height, highlighted);
        guiGraphics.drawString(mc.font, "\u0418\u0432\u0435\u043d\u0442\u044b / \u0428\u0430\u0445\u0442\u044b", 7, 5, ThemeManager.accentArgb(), false);
        guiGraphics.fill(5, headerH - 1, width - 5, headerH, ThemeManager.borderArgb());
        for (int i = 0; i < lines.size(); ++i) {
            String[] pair = (String[])lines.get(i);
            int rowY = headerH + 2 + i * rowH;
            int nameColor = pair[2].equals("M") ? -139193 : -1906448;
            guiGraphics.drawString(mc.font, pair[0], 7, rowY + 2, nameColor, false);
            guiGraphics.drawString(mc.font, pair[1], width - 7 - mc.font.width(pair[1]), rowY + 2, -11870592, false);
        }
        guiGraphics.pose().popMatrix();
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    public static WidgetBounds renderPvpCounter(GuiGraphics guiGraphics, Minecraft mc, boolean editorPreview, boolean highlighted) {
        Item[] itemArray;
        if (mc.player == null) {
            return null;
        }
        if (StorageClusterMod.pvpCounterFullEnabled) {
            Item[] itemArray2 = new Item[10];
            itemArray2[0] = Items.TOTEM_OF_UNDYING;
            itemArray2[1] = Items.ENCHANTED_GOLDEN_APPLE;
            itemArray2[2] = Items.GOLDEN_APPLE;
            itemArray2[3] = Items.ENDER_PEARL;
            itemArray2[4] = Items.NETHERITE_SCRAP;
            itemArray2[5] = Items.SNOWBALL;
            itemArray2[6] = Items.DRIED_KELP;
            itemArray2[7] = Items.NETHER_STAR;
            itemArray2[8] = Items.ENDER_EYE;
            itemArray = itemArray2;
            itemArray2[9] = Items.PHANTOM_MEMBRANE;
        } else {
            Item[] itemArray3 = new Item[6];
            itemArray3[0] = Items.TOTEM_OF_UNDYING;
            itemArray3[1] = Items.ENCHANTED_GOLDEN_APPLE;
            itemArray3[2] = Items.GOLDEN_APPLE;
            itemArray3[3] = Items.ENDER_PEARL;
            itemArray3[4] = Items.NETHERITE_SCRAP;
            itemArray = itemArray3;
            itemArray3[5] = Items.SNOWBALL;
        }
        Item[] tracked = itemArray;
        Inventory inv = mc.player.getInventory();
        ArrayList<CounterSlot> slots = new ArrayList<CounterSlot>(tracked.length);
        int totalCount = 0;
        for (Item item : tracked) {
            int count = HolyWorldHud.countItem(inv, item);
            totalCount += count;
            slots.add(new CounterSlot(item, count));
        }
        if (totalCount == 0 && !editorPreview) {
            return null;
        }
        int cellW = 24;
        int width = 10 + slots.size() * cellW;
        int headerH = 16;
        int height = headerH + 28;
        float scale = StorageClusterMod.pvpCounterScale;
        int scaledW = Math.round((float)width * scale);
        int scaledH = Math.round((float)height * scale);
        int x = HolyWorldHud.clampX(StorageClusterMod.pvpCounterX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(StorageClusterMod.pvpCounterY, scaledH, guiGraphics.guiHeight());
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)x, (float)y);
        guiGraphics.pose().scale(scale);
        HolyWorldHud.drawCardFrame(guiGraphics, 0, 0, width, height, highlighted);
        guiGraphics.drawString(mc.font, "\u0420\u0435\u0441\u0443\u0440\u0441\u044b PvP", 7, 4, ThemeManager.accentArgb(), false);
        guiGraphics.fill(5, headerH - 1, width - 5, headerH, ThemeManager.borderArgb());
        for (int i = 0; i < slots.size(); ++i) {
            CounterSlot slot = (CounterSlot)slots.get(i);
            int cx = 6 + i * cellW;
            guiGraphics.renderItem(new ItemStack((ItemLike)slot.item()), cx + 4, headerH + 1);
            String txt = Integer.toString(slot.count());
            int color = slot.count() == 0 ? -10193781 : -920071;
            guiGraphics.drawString(mc.font, txt, cx + (cellW - mc.font.width(txt)) / 2, headerH + 18, color, false);
        }
        guiGraphics.pose().popMatrix();
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    public static void renderLowArmorAlert(GuiGraphics guiGraphics, Minecraft mc) {
        if (mc.player == null) {
            return;
        }
        String[] slotNames = new String[]{"\u0428\u043b\u0435\u043c", "\u041d\u0430\u0433\u0440\u0443\u0434\u043d\u0438\u043a", "\u041f\u043e\u043d\u043e\u0436\u0438", "\u0411\u043e\u0442\u0438\u043d\u043a\u0438"};
        String worstName = null;
        int worstPct = 100;
        for (int i = 0; i < ARMOR_SLOTS.length; ++i) {
            int max;
            int rem;
            int pct;
            ItemStack stack = mc.player.getItemBySlot(ARMOR_SLOTS[i]);
            if (stack.isEmpty() || !stack.isDamageableItem() || stack.getMaxDamage() <= 0 || (pct = Math.round((float)(rem = Math.max(0, (max = stack.getMaxDamage()) - stack.getDamageValue())) / (float)max * 100.0f)) > 15 || pct >= worstPct) continue;
            worstPct = pct;
            worstName = slotNames[i];
        }
        if (worstName == null) {
            return;
        }
        boolean blink = System.currentTimeMillis() / 350L % 2L == 0L;
        int color = blink ? -495247 : -219739;
        String msg = "\u26a0 " + worstName + ": " + worstPct + "% \u043f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u0438!";
        int w = mc.font.width(msg) + 16;
        int x = (guiGraphics.guiWidth() - w) / 2;
        int y = guiGraphics.guiHeight() - 72;
        GuiShapeUtils.fillRoundedRect(guiGraphics, x, y, w, 16, 4, -870708466);
        GuiShapeUtils.drawRoundedBorder(guiGraphics, x, y, w, 16, 4, color);
        guiGraphics.drawString(mc.font, msg, x + 8, y + 4, color, false);
    }

    private static WidgetBounds renderArmorCard(GuiGraphics guiGraphics, Minecraft mc, String title, String rightLabel, List<ItemStack> equipped, int rawX, int rawY, float scale, boolean highlighted) {
        int slotW = 30;
        int minHeaderW = 14 + mc.font.width(title) + (rightLabel != null ? 10 + mc.font.width(rightLabel) : 0);
        int width = Math.max(Math.max(106, minHeaderW), 12 + equipped.size() * slotW);
        int headerH = 16;
        int height = headerH + 29;
        int scaledW = Math.round((float)width * scale);
        int scaledH = Math.round((float)height * scale);
        int x = HolyWorldHud.clampX(rawX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(rawY, scaledH, guiGraphics.guiHeight());
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)x, (float)y);
        guiGraphics.pose().scale(scale);
        HolyWorldHud.drawCardFrame(guiGraphics, 0, 0, width, height, highlighted);
        guiGraphics.drawString(mc.font, title, 7, 4, ThemeManager.accentArgb(), false);
        if (rightLabel != null && !rightLabel.isEmpty()) {
            guiGraphics.drawString(mc.font, rightLabel, width - 7 - mc.font.width(rightLabel), 4, -7035976, false);
        }
        guiGraphics.fill(5, headerH - 1, width - 5, headerH, ThemeManager.borderArgb());
        for (int i = 0; i < equipped.size(); ++i) {
            ItemStack stack = equipped.get(i);
            int cellX = 6 + i * slotW;
            int itemY = headerH + 1;
            guiGraphics.renderItem(stack, cellX + 7, itemY);
            if (!stack.isDamageableItem() || stack.getMaxDamage() <= 0) continue;
            int max = stack.getMaxDamage();
            int remaining = Math.max(0, max - stack.getDamageValue());
            float ratio = (float)remaining / (float)max;
            int pct = Math.round(ratio * 100.0f);
            String text = pct + "%";
            boolean blink = (System.currentTimeMillis() / 320L) % 2L == 0L;
            int color = pct > 60 ? -13637531 : (pct > 30 ? -29416 : (blink ? -495247 : -219739));
            guiGraphics.drawString(mc.font, text, cellX + (slotW - mc.font.width(text)) / 2, itemY + 17, color, false);
        }
        guiGraphics.pose().popMatrix();
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    private static int countItem(Inventory inv, Item target) {
        int sum = 0;
        for (int i = 0; i < inv.getContainerSize(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty() || !stack.is(target)) continue;
            sum += stack.getCount();
        }
        return sum;
    }

    private static List<ItemStack> collectArmor(Player player) {
        ArrayList<ItemStack> equipped = new ArrayList<ItemStack>(4);
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            equipped.add(stack);
        }
        return equipped;
    }

    private static List<ItemStack> previewArmor() {
        return List.of(new ItemStack((ItemLike)Items.NETHERITE_HELMET), new ItemStack((ItemLike)Items.NETHERITE_CHESTPLATE), new ItemStack((ItemLike)Items.NETHERITE_LEGGINGS), new ItemStack((ItemLike)Items.NETHERITE_BOOTS));
    }

    private static void drawCardFrame(GuiGraphics guiGraphics, int x, int y, int width, int height, boolean highlighted) {
        GuiShapeUtils.drawStyledCard(guiGraphics, x, y, width, height, highlighted);
    }

    private static Map<Identifier, ItemStack> collectInventoryGroups(Minecraft mc) {
        HashMap<Identifier, ItemStack> map = new HashMap<Identifier, ItemStack>();
        if (mc.player == null) {
            return map;
        }
        Inventory inv = mc.player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) continue;
            Identifier group = mc.player.getCooldowns().getCooldownGroup(stack);
            map.putIfAbsent(group, stack);
        }
        return map;
    }

    private static String cleanName(String raw, String fallback) {
        String stripped = ChatFormatting.stripFormatting((String)raw);
        if (stripped == null || stripped.isBlank()) {
            return fallback;
        }
        return HolyWorldHud.trimToMax(stripped.trim(), 22);
    }

    private static String trimToMax(String text, int maxLen) {
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen - 1) + "\u2026";
    }

    private static String formatCooldownTime(float seconds) {
        if (seconds >= 60.0f) {
            int total = (int)Math.ceil(seconds);
            return String.format("%d:%02d", total / 60, total % 60);
        }
        return String.format("%.1f\u0441", Float.valueOf(seconds));
    }

    private static String formatEffectTime(int ticks) {
        int totalSec = Math.max(0, ticks / 20);
        int mins = totalSec / 60;
        int secs = totalSec % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    private static int cooldownColor(float remainingSeconds, float progress) {
        if (remainingSeconds <= 3.0f || progress <= 0.2f) {
            return ThemeManager.accentArgb();
        }
        if (progress <= 0.55f) {
            return -278748;
        }
        return -495247;
    }

    private static String toRoman(int level) {
        return switch (level) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            case 7 -> "VII";
            case 8 -> "VIII";
            case 9 -> "IX";
            case 10 -> "X";
            default -> Integer.toString(level);
        };
    }

    public static WidgetBounds computeScoreboardVanillaBounds(Minecraft mc, GuiGraphics guiGraphics, Objective objective) {
        if (mc == null || mc.font == null) {
            return new WidgetBounds(Math.max(2, guiGraphics.guiWidth() - 122), Math.max(2, guiGraphics.guiHeight() / 2 - 36), 120, 72);
        }
        if (objective == null) {
            int w = 118;
            int h = 68;
            return new WidgetBounds(Math.max(2, guiGraphics.guiWidth() - w - 1), Math.max(2, guiGraphics.guiHeight() / 2 - h / 2), w, h);
        }
        Scoreboard sb = objective.getScoreboard();
        NumberFormat defaultFmt = objective.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT);
        int maxW = mc.font.width(objective.getDisplayName());
        int colonW = mc.font.width(": ");
        int count = 0;
        for (PlayerScoreEntry entry : sb.listPlayerScores(objective)) {
            if (entry.isHidden()) continue;
            if (count >= 15) break;
            Component formatted = entry.formatValue(defaultFmt);
            int scoreW = mc.font.width(formatted);
            int lineW = mc.font.width(entry.ownerName()) + (scoreW > 0 ? colonW + scoreW : 0);
            maxW = Math.max(maxW, lineW);
            count++;
        }
        int listH = count * 9;
        int bottomY = guiGraphics.guiHeight() / 2 + listH / 3;
        int topY = bottomY - count * 9 - 10;
        int leftX = guiGraphics.guiWidth() - maxW - 5;
        return new WidgetBounds(leftX, topY, Math.max(48, maxW + 4), Math.max(20, listH + 10));
    }

    public static WidgetBounds resolveScoreboardBounds(GuiGraphics guiGraphics, WidgetBounds vanillaBounds) {
        float scale = StorageClusterMod.scoreboardScale;
        int scaledW = Math.max(20, Math.round((float)vanillaBounds.width() * scale));
        int scaledH = Math.max(16, Math.round((float)vanillaBounds.height() * scale));
        int defaultX = vanillaBounds.x() - Math.round((scale - 1.0f) * (float)vanillaBounds.width());
        int rawX = StorageClusterMod.scoreboardX >= 0 ? StorageClusterMod.scoreboardX : defaultX;
        int rawY = StorageClusterMod.scoreboardY >= 0 ? StorageClusterMod.scoreboardY : vanillaBounds.y();
        int x = HolyWorldHud.clampX(rawX, scaledW, guiGraphics.guiWidth());
        int y = HolyWorldHud.clampY(rawY, scaledH, guiGraphics.guiHeight());
        return new WidgetBounds(x, y, scaledW, scaledH);
    }

    public static WidgetBounds renderScoreboardPreview(GuiGraphics guiGraphics, Minecraft mc, boolean highlighted) {
        if (mc.level == null) {
            return null;
        }
        Objective active = mc.level.getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR);
        WidgetBounds vanilla = HolyWorldHud.computeScoreboardVanillaBounds(mc, guiGraphics, active);
        WidgetBounds target = HolyWorldHud.resolveScoreboardBounds(guiGraphics, vanilla);
        float scale = StorageClusterMod.scoreboardScale;
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float)target.x(), (float)target.y());
        guiGraphics.pose().scale(scale);
        int rawW = vanilla.width();
        int rawH = vanilla.height();
        HolyWorldHud.drawCardFrame(guiGraphics, 0, 0, rawW, rawH, highlighted);
        String title = active != null ? HolyWorldHud.trimToMax(active.getDisplayName().getString(), 18) : "HolyWorld Board";
        guiGraphics.drawString(mc.font, title, 5, 3, ThemeManager.accentArgb(), false);
        guiGraphics.fill(4, 13, rawW - 4, 14, ThemeManager.borderArgb());
        if (active != null) {
            Scoreboard sb = active.getScoreboard();
            NumberFormat defaultFmt = active.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT);
            int row = 0;
            for (PlayerScoreEntry entry : sb.listPlayerScores(active)) {
                if (entry.isHidden() || row >= 6) continue;
                int ry = 16 + row * 9;
                if (ry + 9 > rawH - 3) break;
                String line = HolyWorldHud.trimToMax(entry.ownerName().getString(), 14);
                guiGraphics.drawString(mc.font, line, 5, ry, -1906448, false);
                String sc = entry.formatValue(defaultFmt).getString();
                if (!sc.isEmpty()) {
                    guiGraphics.drawString(mc.font, sc, Math.max(5, rawW - 5 - mc.font.width(sc)), ry, -495247, false);
                }
                row++;
            }
        } else {
            guiGraphics.drawString(mc.font, "\u0411\u043e\u0430\u0440\u0434 (Scoreboard)", 5, 18, -1906448, false);
            guiGraphics.drawString(mc.font, "\u041f\u0435\u0440\u0435\u0442\u0430\u0449\u0438 \u0432\u043b\u0435\u0432\u043e/\u0432\u0432\u0435\u0440\u0445", 5, 30, -7035976, false);
            guiGraphics.drawString(mc.font, "\u041a\u043e\u043b\u0451\u0441\u0438\u043a\u043e \u2014 \u0440\u0430\u0437\u043c\u0435\u0440", 5, 42, ThemeManager.accentArgb(), false);
        }
        guiGraphics.pose().popMatrix();
        return target;
    }

    public static int clampX(int x, int width, int screenWidth) {
        return Math.max(2, Math.min(x, Math.max(2, screenWidth - width - 2)));
    }

    public static int clampY(int y, int height, int screenHeight) {
        return Math.max(2, Math.min(y, Math.max(2, screenHeight - height - 2)));
    }

    public record WidgetBounds(int x, int y, int width, int height) {
        public boolean contains(double mouseX, double mouseY) {
            return mouseX >= (double)this.x && mouseX <= (double)(this.x + this.width) && mouseY >= (double)this.y && mouseY <= (double)(this.y + this.height);
        }
    }

    private record CoreItem(Item item, String displayName) {
    }

    private record CooldownRow(ItemStack icon, String name, float remainingSeconds, float progress, boolean active) {
    }

    private record BuffRow(Holder<MobEffect> effect, String name, String timeText, boolean harmful, boolean expiringSoon) {
    }

    private record CounterSlot(Item item, int count) {
    }
}

