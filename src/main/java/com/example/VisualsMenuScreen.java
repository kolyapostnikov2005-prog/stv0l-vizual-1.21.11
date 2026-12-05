package com.example;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/**
 * Redesigned sleek Right-Shift control center for STV0l VIZUAL 2.0.
 * Streamlined into 6 focused tabs with Modern Sans typography, named config profiles,
 * armor enchants/durability blink, circular Use Progress, trajectories, AI chat, and 10-min replay rollback.
 */
public class VisualsMenuScreen extends Screen {
    private static final int MIN_PANEL_W = 410;
    private static final int MAX_PANEL_W = 720;
    private static final int MIN_PANEL_H = 245;
    private static final int MAX_PANEL_H = 440;
    private static final int PANEL_RADIUS = 12;
    private static final long OPEN_ANIM_MS = 210L;
    private static final String[] TAB_NAMES = new String[]{
            "HUD \u0438 \u0411\u043e\u0439",
            "\u0411\u0440\u043e\u043d\u044f \u0438 \u0412\u0438\u0434",
            "FPS \u0438 \u0417\u0430\u043f\u0443\u0441\u043a",
            "\u0418\u0418 \u0438 \u0411\u0438\u043d\u0434\u044b",
            "\u041e\u0442\u043a\u0430\u0442 (30\u0441)",
            "\u041a\u043e\u043d\u0444\u0438\u0433\u0438 / UI"
    };

    private final List<ScrollEntry> scrollEntries = new ArrayList<>();
    private final List<SectionDivider> sectionDividers = new ArrayList<>();
    private final long openedAtMs;

    private int scrollOffset = 0;
    private float visualScroll = 0.0f;
    private int maxScroll = 0;
    private int paneX, paneY, paneW, paneH;
    private int panelX, panelY, panelW, panelH;

    private AbstractWidget activeScrollWidget = null;
    private boolean draggingScrollbar = false;
    private boolean draggingPanel = false;
    private boolean resizingPanel = false;
    private int panelDragOffsetX, panelDragOffsetY;
    private int resizeStartMouseX, resizeStartMouseY, resizeStartW, resizeStartH;

    private int recordingBindIdx = -1;
    private int recordedKey1 = 0;
    private boolean recordedTwoKeys = false;
    private int editingCommandIdx = -1;

    private String newProfileInput = "";
    private boolean editingProfileInput = false;
    private int profileBoxX, profileBoxY, profileBoxW, profileBoxH;
    private boolean hasProfileBox = false;

    public VisualsMenuScreen() {
        this(false);
    }

    public VisualsMenuScreen(boolean animateOpen) {
        super(Component.literal("STV0l VIZUAL 2.0"));
        this.openedAtMs = animateOpen && StorageClusterMod.menuAnimEnabled ? System.currentTimeMillis() : 0L;
    }

    @Override
    protected void init() {
        if (StorageClusterMod.currentTab < 0 || StorageClusterMod.currentTab >= TAB_NAMES.length) {
            StorageClusterMod.currentTab = 0;
        }
        if (StorageClusterMod.currentTab == 4 && FeatureControlClient.isBlocked("replay")) {
            StorageClusterMod.currentTab = 0;
        }
        if (StorageClusterMod.currentTab == 3 && FeatureControlClient.isBlocked("holyassistant") && FeatureControlClient.isBlocked("binds")) {
            StorageClusterMod.currentTab = 0;
        }
        this.scrollEntries.clear();
        this.sectionDividers.clear();
        this.activeScrollWidget = null;
        this.draggingScrollbar = false;
        this.recordingBindIdx = -1;
        this.recordedKey1 = 0;
        this.recordedTwoKeys = false;
        this.editingCommandIdx = -1;
        this.editingProfileInput = false;
        this.hasProfileBox = false;

        this.panelW = Mth.clamp(StorageClusterMod.menuW, MIN_PANEL_W, Math.min(MAX_PANEL_W, Math.max(MIN_PANEL_W, this.width - 14)));
        this.panelH = Mth.clamp(StorageClusterMod.menuH, MIN_PANEL_H, Math.min(MAX_PANEL_H, Math.max(MIN_PANEL_H, this.height - 14)));
        if (StorageClusterMod.menuX < 0 || StorageClusterMod.menuY < 0) {
            this.panelX = (this.width - this.panelW) / 2;
            this.panelY = (this.height - this.panelH) / 2;
        } else {
            this.panelX = Mth.clamp(StorageClusterMod.menuX, 4, Math.max(4, this.width - this.panelW - 4));
            this.panelY = Mth.clamp(StorageClusterMod.menuY, 4, Math.max(4, this.height - this.panelH - 4));
        }

        // Top-right header resize & reset controls (to the right of FPS/Ping chip)
        int hdrBtnY = this.panelY + 12;
        int hdrRight = this.panelX + this.panelW - 10;
        this.addRenderableWidget(new CustomButton(hdrRight - 16, hdrBtnY, 16, 15, FontHelper.styled("\u21ba"), b -> {
            StorageClusterMod.resetMenuGeometry();
            this.clearWidgets();
            this.init();
        }, false));
        this.addRenderableWidget(new CustomButton(hdrRight - 34, hdrBtnY, 16, 15, FontHelper.styled("+"), b -> this.nudgeMenuSize(36, 22), false));
        this.addRenderableWidget(new CustomButton(hdrRight - 52, hdrBtnY, 16, 15, FontHelper.styled("-"), b -> this.nudgeMenuSize(-36, -22), false));

        int tabX = this.panelX + 12;
        int tabY = this.panelY + 48;
        int tabW = 104;
        int tabSpacing = this.panelH < 290 ? 23 : 26;
        int tabH = tabSpacing - 4;
        int drawnTabs = 0;
        for (int i = 0; i < TAB_NAMES.length; i++) {
            String tabLabel = dynamicTabName(i);
            if (tabLabel == null) {
                continue;
            }
            this.addRenderableWidget(new TabButton(tabX, tabY + tabSpacing * drawnTabs, tabW, tabH, tabLabel, i));
            drawnTabs++;
        }

        this.addRenderableWidget(new CustomButton(tabX, this.panelY + this.panelH - 48, tabW, 18,
                FontHelper.styled("\u0420\u0435\u0434\u0430\u043a\u0442\u043e\u0440 HUD"),
                b -> Minecraft.getInstance().setScreen(new HudEditorScreen()), false));
        this.addRenderableWidget(new CustomButton(tabX, this.panelY + this.panelH - 26, tabW, 18,
                FontHelper.styled("\u0417\u0430\u043a\u0440\u044b\u0442\u044c"),
                b -> this.onClose(), true));

        this.paneX = this.panelX + 128;
        this.paneY = this.panelY + 46;
        this.paneW = this.panelW - 144;
        this.paneH = this.panelH - 58;

        this.buildTabContent();
        this.visualScroll = this.scrollOffset;
        this.applyScroll(Math.round(this.visualScroll));
    }

    private void nudgeMenuSize(int dw, int dh) {
        if (StorageClusterMod.menuX < 0 || StorageClusterMod.menuY < 0) {
            StorageClusterMod.menuX = this.panelX;
            StorageClusterMod.menuY = this.panelY;
        }
        int maxW = Math.min(MAX_PANEL_W, Math.max(MIN_PANEL_W, this.width - 14));
        int maxH = Math.min(MAX_PANEL_H, Math.max(MIN_PANEL_H, this.height - 14));
        int nextW = Mth.clamp(StorageClusterMod.menuW + dw, MIN_PANEL_W, maxW);
        int nextH = Mth.clamp(StorageClusterMod.menuH + dh, MIN_PANEL_H, maxH);
        StorageClusterMod.menuX = Mth.clamp(StorageClusterMod.menuX - (nextW - this.panelW) / 2, 4, Math.max(4, this.width - nextW - 4));
        StorageClusterMod.menuY = Mth.clamp(StorageClusterMod.menuY - (nextH - this.panelH) / 2, 4, Math.max(4, this.height - nextH - 4));
        StorageClusterMod.menuW = nextW;
        StorageClusterMod.menuH = nextH;
        StorageClusterMod.saveConfig();
        this.clearWidgets();
        this.init();
    }

    private static String dynamicTabName(int tabId) {
        if (tabId == 4 && FeatureControlClient.isBlocked("replay")) {
            return null;
        }
        if (tabId == 3) {
            boolean aiBlocked = FeatureControlClient.isBlocked("holyassistant");
            boolean bindsBlocked = FeatureControlClient.isBlocked("binds");
            if (aiBlocked && bindsBlocked) {
                return null;
            }
            if (aiBlocked) {
                return "\u0411\u0438\u043d\u0434\u044b";
            }
            if (bindsBlocked) {
                return "\u041d\u0435\u0439\u0440\u043e\u043d\u043a\u0430";
            }
        }
        return TAB_NAMES[tabId];
    }

    private void buildTabContent() {
        int fullW = this.paneW;
        int halfW = (this.paneW - 8) / 2;
        int col1 = this.paneX;
        int col2 = this.paneX + halfW + 8;
        int rowH = 19;
        int step = 22;
        int tab = StorageClusterMod.currentTab;
        FeatureGrid grid = new FeatureGrid(col1, col2, halfW, fullW, rowH, step, this.paneY);

        if (tab == 0) { // HUD и Бой
            grid.section("\u041e\u0441\u043d\u043e\u0432\u043d\u043e\u0439 HUD");
            grid.toggle("watermark", "\u0421\u0442\u0430\u0442\u0443\u0441-\u0447\u0438\u043f (FPS / Ping)", () -> StorageClusterMod.watermarkEnabled, v -> StorageClusterMod.watermarkEnabled = v);
            grid.toggle("cooldowns", "Cooldowns (HW)", () -> StorageClusterMod.cooldownsEnabled, v -> StorageClusterMod.cooldownsEnabled = v);
            grid.toggle("buffs", "\u0411\u0430\u0444\u044b / \u042d\u0444\u0444\u0435\u043a\u0442\u044b", () -> StorageClusterMod.buffsEnabled, v -> StorageClusterMod.buffsEnabled = v);
            grid.toggle("armorhud", "\u041f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u044c \u0431\u0440\u043e\u043d\u0438 HUD", () -> StorageClusterMod.armorHudEnabled, v -> StorageClusterMod.armorHudEnabled = v);
            grid.toggle("targethud", "\u0426\u0435\u043b\u044c (TargetHUD)", () -> StorageClusterMod.targetHudEnabled, v -> StorageClusterMod.targetHudEnabled = v);
            grid.toggle("eventshud", "\u0418\u0432\u0435\u043d\u0442\u044b HolyWorld", () -> StorageClusterMod.eventsHudEnabled, v -> StorageClusterMod.eventsHudEnabled = v);
            grid.toggle("keystrokes", "\u041a\u043b\u0430\u0432\u0438\u0448\u0438 + CPS", () -> StorageClusterMod.keystrokesEnabled, v -> StorageClusterMod.keystrokesEnabled = v);
            grid.toggle("auctionhelper", "\u041f\u043e\u043c\u043e\u0449\u043d\u0438\u043a /ah", () -> StorageClusterMod.auctionHelperEnabled, v -> StorageClusterMod.auctionHelperEnabled = v);
            grid.toggle("scoreboard", "\u0414\u0432\u0438\u0433\u0430\u0442\u044c \u0411\u043e\u0430\u0440\u0434 (Scoreboard)", () -> StorageClusterMod.scoreboardCustomEnabled, v -> StorageClusterMod.scoreboardCustomEnabled = v);
            grid.toggle("totemhud", "\u0421\u0447\u0451\u0442\u0447\u0438\u043a \u0442\u043e\u0442\u0435\u043c\u043e\u0432", () -> StorageClusterMod.lowTotemHudEnabled, v -> StorageClusterMod.lowTotemHudEnabled = v);
            grid.toggle("combattimer", "\u0422\u0430\u0439\u043c\u0435\u0440 \u041a\u0422 (\u0431\u043e\u0439)", () -> StorageClusterMod.combatTimerEnabled, v -> StorageClusterMod.combatTimerEnabled = v);

            grid.gap(5);
            grid.section("\u0411\u043e\u0439, HolyWorld (2.4) \u0438 PvP");
            grid.toggle(null, "HolyWorld-\u0440\u0435\u0436\u0438\u043c (\u041f\u0440\u0430\u0432\u0438\u043b\u043e 2.4)", () -> StorageClusterMod.holyWorldLegitMode, v -> {
                StorageClusterMod.holyWorldLegitMode = v;
                StorageClusterMod.enforceHolyWorldCompliance();
                StorageClusterMod.saveConfig();
                if (v) {
                    NotificationManager.push("HolyWorld 2.4", "\u0412\u0441\u0435 \u0437\u0430\u043f\u0440\u0435\u0449\u0451\u043d\u043d\u044b\u0435 \u0444\u0443\u043d\u043a\u0446\u0438\u0438 \u043e\u0442\u043a\u043b\u044e\u0447\u0435\u043d\u044b!", false);
                }
                this.clearWidgets();
                this.init();
            });
            grid.toggle("critindicator", "\u0418\u043d\u0434\u0438\u043a\u0430\u0442\u043e\u0440 \u043a\u0440\u0438\u0442\u0430 (\u041f\u0440\u0438\u0446\u0435\u043b)", () -> StorageClusterMod.critIndicatorEnabled, v -> StorageClusterMod.critIndicatorEnabled = v);
            grid.toggle("useprogress", "Use Progress (\u043a\u0440\u0443\u0433-\u0442\u0430\u0439\u043c\u0435\u0440)", () -> StorageClusterMod.useProgressEnabled, v -> StorageClusterMod.useProgressEnabled = v);
            grid.toggle("hidepotionparticles", "\u0423\u0431\u0440\u0430\u0442\u044c \u0441\u043f\u0438\u0440\u0430\u043b\u044c \u0437\u0435\u043b\u0438\u0439 (1-\u0435 \u043b\u0438\u0446\u043e)", () -> StorageClusterMod.hideFirstPersonPotionParticles, v -> StorageClusterMod.hideFirstPersonPotionParticles = v);
            grid.toggle("togglesprint", "\u0410\u0432\u0442\u043e-\u0441\u043f\u0440\u0438\u043d\u0442 (Toggle)", () -> StorageClusterMod.toggleSprintEnabled, v -> StorageClusterMod.toggleSprintEnabled = v);
            grid.toggle("customcrosshair", "\u041a\u0430\u0441\u0442\u043e\u043c\u043d\u044b\u0439 \u043f\u0440\u0438\u0446\u0435\u043b", () -> StorageClusterMod.customCrosshairEnabled, v -> StorageClusterMod.customCrosshairEnabled = v);
            grid.cycle("customcrosshair", () -> "\u0424\u043e\u0440\u043c\u0430 \u043f\u0440\u0438\u0446\u0435\u043b\u0430: " + StorageClusterMod.crosshairStyleLabel(), StorageClusterMod::cycleCrosshairStyle);
            grid.toggle("hitmarker", "\u0425\u0438\u0442\u043c\u0430\u0440\u043a\u0435\u0440 + HitSound", () -> StorageClusterMod.hitmarkerEnabled, v -> {
                StorageClusterMod.hitmarkerEnabled = v;
                StorageClusterMod.hitSoundEnabled = v;
            });
            grid.toggle("zoom", "Zoom (\u043f\u0440\u0438\u0431\u043b\u0438\u0436\u0435\u043d\u0438\u0435 C)", () -> StorageClusterMod.zoomEnabled, v -> StorageClusterMod.zoomEnabled = v);
            grid.toggle("freelook", "\u041e\u0431\u0437\u043e\u0440 360\u00b0 (Left Alt)", () -> StorageClusterMod.freelookEnabled, v -> StorageClusterMod.freelookEnabled = v);
            grid.toggle("totemalert", "\u0410\u043b\u0435\u0440\u0442 \u0442\u043e\u0442\u0435\u043c\u043e\u0432 / \u0431\u0440\u043e\u043d\u0438", () -> StorageClusterMod.lowArmorAlertEnabled, v -> {
                StorageClusterMod.lowArmorAlertEnabled = v;
                StorageClusterMod.totemAlertEnabled = v;
            });
            grid.toggle("numericenchants", "\u0427\u0430\u0440\u044b \u0446\u0438\u0444\u0440\u0430\u043c\u0438 (V\u21925)", () -> StorageClusterMod.numericEnchantsEnabled, v -> StorageClusterMod.numericEnchantsEnabled = v);

            this.maxScroll = Math.max(0, (grid.finishY() + 4) - (this.paneY + this.paneH));
        } else if (tab == 1) { // Броня и Вид
            grid.section("\u041a\u0430\u0441\u0442\u043e\u043c\u043d\u044b\u0435 \u0447\u0430\u0440\u044b \u0438 \u041c\u043e\u0440\u0433\u0430\u043d\u0438\u0435 \u043f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u0438");
            grid.toggle("armorenchant", "\u041a\u0430\u0441\u0442\u043e\u043c\u043d\u044b\u0435 \u0447\u0430\u0440\u044b \u0431\u0440\u043e\u043d\u0438", () -> StorageClusterMod.customArmorEnchantEnabled, v -> StorageClusterMod.customArmorEnchantEnabled = v);
            grid.cycle("armorenchant", () -> "\u0412\u0438\u0434 \u0447\u0430\u0440: " + ArmorVisualsHandler.enchantStyleLabel(), ArmorVisualsHandler::cycleEnchantStyle);
            grid.toggle("armorblink", "\u041c\u043e\u0440\u0433\u0430\u043d\u0438\u0435 \u0431\u0440\u043e\u043d\u0438 (% HP)", () -> StorageClusterMod.armorDurabilityBlinkEnabled, v -> StorageClusterMod.armorDurabilityBlinkEnabled = v);
            grid.toggle("armorblink", "\u041c\u043e\u0440\u0433\u0430\u043d\u0438\u0435 \u0442\u043e\u043b\u044c\u043a\u043e \u043c\u043e\u0435\u0439 \u0431\u0440\u043e\u043d\u0438", () -> StorageClusterMod.armorDurabilityBlinkSelfOnly, v -> {
                if (StorageClusterMod.holyWorldLegitMode && !v) {
                    StorageClusterMod.armorDurabilityBlinkSelfOnly = true;
                    NotificationManager.push("HolyWorld 2.4", "\u041c\u043e\u0440\u0433\u0430\u043d\u0438\u0435 \u0447\u0443\u0436\u043e\u0439 \u0431\u0440\u043e\u043d\u0438 \u0437\u0430\u043f\u0440\u0435\u0449\u0435\u043d\u043e \u043f\u043e 2.4", true);
                    return;
                }
                StorageClusterMod.armorDurabilityBlinkSelfOnly = v;
            });
            grid.sliderFull("armorblink", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u043c\u043e\u0440\u0433\u0430\u043d\u0438\u044f (<=30% \u043a\u0440\u0430\u0441\u043d / 30-60% \u043e\u0440\u0430\u043d\u0436 / >60% \u0437\u0435\u043b\u0451\u043d)", 0.5f, 2.5f, 0.1f, false,
                    () -> StorageClusterMod.armorDurabilityBlinkSpeed, v -> StorageClusterMod.armorDurabilityBlinkSpeed = v);

            grid.gap(5);
            grid.section("\u041e\u0441\u0442\u0430\u0432\u043b\u0435\u043d\u043d\u044b\u0435 \u0447\u0438\u0441\u0442\u044b\u0435 \u0432\u0438\u0437\u0443\u0430\u043b\u044b");
            grid.toggle("chinahat", "China Hat (\u043a\u043e\u043d\u0443\u0441)", () -> StorageClusterMod.chinaHatEnabled, v -> StorageClusterMod.chinaHatEnabled = v);
            grid.toggle("jumpcircles", "Jump Circles (\u043f\u0440\u044b\u0436\u043a\u0438)", () -> StorageClusterMod.jumpCirclesEnabled, v -> StorageClusterMod.jumpCirclesEnabled = v);
            grid.toggle("lowfire", "\u041d\u0438\u0437\u043a\u0438\u0439 \u043e\u0433\u043e\u043d\u044c / \u0449\u0438\u0442", () -> StorageClusterMod.lowFireEnabled, v -> {
                StorageClusterMod.lowFireEnabled = v;
                StorageClusterMod.lowShieldEnabled = v;
            });
            grid.toggle("nohurtcam", "\u0411\u0435\u0437 \u0442\u0440\u044f\u0441\u043a\u0438 \u0443\u0440\u043e\u043d\u0430", () -> StorageClusterMod.noHurtCamEnabled, v -> StorageClusterMod.noHurtCamEnabled = v);
            grid.toggle("fullbright", "\u042f\u0440\u043a\u043e\u0441\u0442\u044c (FullBright)", () -> StorageClusterMod.fullBrightEnabled, v -> StorageClusterMod.fullBrightEnabled = v);
            grid.toggle("blockoverlay", "\u0420\u0430\u043c\u043a\u0430 \u0431\u043b\u043e\u043a\u0430 (BlockOverlay)", () -> StorageClusterMod.blockOverlayEnabled, v -> StorageClusterMod.blockOverlayEnabled = v);
            grid.toggle("viewmodel", "\u041a\u0430\u0441\u0442\u043e\u043c\u043d\u0430\u044f \u0440\u0443\u043a\u0430 (ViewModel)", () -> StorageClusterMod.viewModelEnabled, v -> StorageClusterMod.viewModelEnabled = v);
            grid.cycle("viewmodel", () -> "\u0412\u0437\u043c\u0430\u0445: " + StorageClusterMod.swingStyleLabel(), StorageClusterMod::cycleSwingStyle);
            grid.sliderHalf("viewmodel", "\u0420\u0430\u0437\u043c\u0435\u0440 \u0440\u0443\u043a\u0438", 0.45f, 1.3f, 0.05f, false, () -> StorageClusterMod.handScale, v -> StorageClusterMod.handScale = v);
            grid.sliderHalf("viewmodel", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u0432\u0437\u043c\u0430\u0445\u0430", 0.5f, 2.0f, 0.05f, false, () -> StorageClusterMod.swingSpeed, v -> StorageClusterMod.swingSpeed = v);
            grid.toggle("aspectratio", "Aspect Ratio (4:3 / 16:10)", () -> StorageClusterMod.aspectRatioEnabled, v -> StorageClusterMod.aspectRatioEnabled = v);

            this.maxScroll = Math.max(0, (grid.finishY() + 4) - (this.paneY + this.paneH));
        } else if (tab == 2) { // FPS и Запуск
            grid.section("\u0423\u0441\u043a\u043e\u0440\u0435\u043d\u0438\u0435 \u0437\u0430\u043f\u0443\u0441\u043a\u0430 \u0438 \u0416\u0451\u0441\u0442\u043a\u0430\u044f \u0441\u0442\u0430\u0431\u0438\u043b\u0438\u0437\u0430\u0446\u0438\u044f FPS");
            grid.toggle("fastboot", "\u0411\u044b\u0441\u0442\u0440\u044b\u0439 \u0437\u0430\u043f\u0443\u0441\u043a (Fast Boot)", () -> StorageClusterMod.fastStartupEnabled, v -> StorageClusterMod.fastStartupEnabled = v);
            grid.toggle("fpsstabilizer", "\u0421\u0442\u0430\u0431\u0438\u043b\u0438\u0437\u0430\u0442\u043e\u0440 FPS (Culling)", () -> StorageClusterMod.fpsStabilizerEnabled, v -> StorageClusterMod.fpsStabilizerEnabled = v);
            grid.sliderHalf("fpsstabilizer", "\u041b\u0438\u043c\u0438\u0442 \u0447\u0430\u0441\u0442\u0438\u0446/\u0441\u0435\u043a", 40.0f, 500.0f, 20.0f, true, () -> (float) StorageClusterMod.maxParticlesPerSec, v -> StorageClusterMod.maxParticlesPerSec = Math.round(v));
            grid.sliderHalf("fpsstabilizer", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u0432 (\u043c)", 12.0f, 64.0f, 2.0f, true, () -> (float) StorageClusterMod.entityCullDistance, v -> StorageClusterMod.entityCullDistance = Math.round(v));
            grid.toggle(null, "\u0424\u0438\u043b\u044c\u0442\u0440 \u0442\u044f\u0436\u0451\u043b\u044b\u0445 \u0447\u0430\u0441\u0442\u0438\u0446", () -> StorageClusterMod.optimizeParticlesEnabled, v -> StorageClusterMod.optimizeParticlesEnabled = v);
            grid.toggle(null, "\u0411\u0435\u0437 \u0442\u0435\u043d\u0435\u0439 \u0441\u0443\u0449\u043d\u043e\u0441\u0442\u0435\u0439", () -> StorageClusterMod.noEntityShadowsEnabled, v -> StorageClusterMod.noEntityShadowsEnabled = v);
            grid.toggle(null, "\u0421\u043a\u0440\u044b\u0442\u044c \u043e\u0431\u043b\u0430\u043a\u0430 \u0438 \u043e\u0441\u0430\u0434\u043a\u0438", () -> StorageClusterMod.hideCloudsEnabled, v -> {
                StorageClusterMod.hideCloudsEnabled = v;
                StorageClusterMod.hideWeatherEnabled = v;
            });
            grid.toggle(null, "\u0423\u0431\u0440\u0430\u0442\u044c \u0442\u0443\u043c\u0430\u043d (FPS)", () -> StorageClusterMod.customFogMode == 1, v -> {
                StorageClusterMod.customFogMode = v ? 1 : 0;
                StorageClusterMod.noFogEnabled = v;
            });
            grid.toggle(null, "\u0411\u0435\u0437 \u0447\u0430\u0441\u0442\u0438\u0446 \u043b\u043e\u043c\u0430\u043d\u0438\u044f/\u0432\u0437\u0440\u044b\u0432\u043e\u0432", () -> StorageClusterMod.noBlockBreakParticlesEnabled, v -> {
                StorageClusterMod.noBlockBreakParticlesEnabled = v;
                StorageClusterMod.noExplosionParticlesEnabled = v;
            });
            grid.toggle(null, "15 FPS \u0432 \u0444\u043e\u043d\u0435 (Alt-Tab)", () -> StorageClusterMod.unfocusedFpsLimitEnabled, v -> StorageClusterMod.unfocusedFpsLimitEnabled = v);
            grid.toggle(null, "\u0411\u0435\u0437 \u0431\u043b\u0435\u0441\u043a\u0430 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u0432", () -> StorageClusterMod.noGlintEnabled, v -> StorageClusterMod.noGlintEnabled = v);
            grid.toggle(null, "\u0421\u043a\u0440\u044b\u0442\u044c \u0442\u0430\u0431\u043b\u0438\u0447\u043a\u0438 >14\u043c", () -> StorageClusterMod.hideDistantSignsEnabled, v -> StorageClusterMod.hideDistantSignsEnabled = v);
            grid.toggle("blockentitycull", "Culling \u0441\u0443\u043d\u0434\u0443\u043a\u043e\u0432/\u0433\u043e\u043b\u043e\u0432/\u0444\u043b\u0430\u0433\u043e\u0432", () -> StorageClusterMod.cullDistantBlockEntitiesEnabled, v -> StorageClusterMod.cullDistantBlockEntitiesEnabled = v);
            grid.sliderHalf("blockentitycull", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0441\u0443\u043d\u0434\u0443\u043a\u043e\u0432 (\u043c)", 10.0f, 64.0f, 2.0f, true, () -> (float) StorageClusterMod.blockEntityCullDistance, v -> StorageClusterMod.blockEntityCullDistance = Math.round(v));
            grid.gap(4);
            grid.button(null, "\u26a1 \u0422\u0443\u0440\u0431\u043e FPS (1 \u043a\u043b\u0438\u043a)", b -> {
                StorageClusterMod.applyMaxFpsPreset();
                NotificationManager.push("FPS", "\u0422\u0443\u0440\u0431\u043e FPS \u0432\u043a\u043b\u044e\u0447\u0451\u043d!", false);
                Minecraft.getInstance().setScreen(new VisualsMenuScreen());
            });
            grid.button(null, "\u2694 \u0411\u0430\u043b\u0430\u043d\u0441 PvP", b -> {
                StorageClusterMod.applyWhalePvpPreset();
                NotificationManager.push("\u041f\u0440\u043e\u0444\u0438\u043b\u044c", "\u0411\u0430\u043b\u0430\u043d\u0441 PvP \u043f\u0440\u0438\u043c\u0435\u043d\u0451\u043d", false);
                Minecraft.getInstance().setScreen(new VisualsMenuScreen());
            });

            this.maxScroll = Math.max(0, (grid.finishY() + 4) - (this.paneY + this.paneH));
        } else if (tab == 3) { // ИИ и Бинды
            if (!FeatureControlClient.isBlocked("holyassistant")) {
                grid.section("\u041e\u0431\u043d\u043e\u0432\u043b\u0451\u043d\u043d\u0430\u044f \u041d\u0435\u0439\u0440\u043e\u043d\u043a\u0430 (Wiki, \u0427\u0430\u0440\u044b, PvP)");
                grid.button("holyassistant", "\u2726 \u041e\u0442\u043a\u0440\u044b\u0442\u044c \u0447\u0430\u0442 \u0418\u0418 \u0441\u0435\u0439\u0447\u0430\u0441", b -> Minecraft.getInstance().setScreen(new HolyAiChatScreen(this)));
                grid.toggle("holyassistant", "\u041e\u043a\u043d\u043e \u0418\u0418 \u0432 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u0435", () -> StorageClusterMod.holyAssistantEnabled, v -> {
                    StorageClusterMod.holyAssistantEnabled = v;
                    if (v) {
                        HolyWikiAssistant.ensureSyncedAsync();
                    }
                });
                grid.button("holyassistant", "\u0421\u0438\u043d\u0445\u0440. Wiki HolyWorld", b -> {
                    HolyWikiAssistant.resyncAsync();
                    NotificationManager.push("\u0418\u0418", "\u0421\u0438\u043d\u0445\u0440\u043e\u043d\u0438\u0437\u0430\u0446\u0438\u044f Wiki \u0437\u0430\u043f\u0443\u0449\u0435\u043d\u0430", false);
                });
                grid.button("eventshud", "\u041e\u0447\u0438\u0441\u0442\u0438\u0442\u044c \u0441\u043f\u0438\u0441\u043e\u043a \u0438\u0432\u0435\u043d\u0442\u043e\u0432", b -> EventTracker.clear());
                grid.gap(5);
            }

            int y = grid.finishY();
            if (!FeatureControlClient.isBlocked("binds")) {
                y = this.addSection(y, "\u0411\u0438\u043d\u0434\u044b \u043a\u043e\u043c\u0430\u043d\u0434 (1-2 \u043a\u043b\u0430\u0432\u0438\u0448\u0438)");
                this.addToggle(col1, y, halfW, rowH, "\u0412\u043a\u043b\u044e\u0447\u0438\u0442\u044c \u0431\u0438\u043d\u0434\u044b", () -> StorageClusterMod.bindsEnabled, v -> {
                    StorageClusterMod.bindsEnabled = v;
                    if (v) FeatureControlClient.requestCheckOnToggle();
                });
                this.addScroll(new CustomButton(col2, y, halfW, rowH, FontHelper.styled("+ \u0414\u043e\u0431\u0430\u0432\u0438\u0442\u044c \u0431\u0438\u043d\u0434"), b -> {
                    if (CommandBindManager.addBind("/home") != null) {
                        Minecraft.getInstance().setScreen(new VisualsMenuScreen());
                    } else {
                        NotificationManager.push("\u0411\u0438\u043d\u0434\u044b", "\u041c\u0430\u043a\u0441\u0438\u043c\u0443\u043c 16 \u0431\u0438\u043d\u0434\u043e\u0432", false);
                    }
                }, false), y);
                y += step + 2;
                List<CommandBindManager.CommandBind> binds = CommandBindManager.getBinds();
                for (int i = 0; i < binds.size(); i++) {
                    this.addScroll(new BindRowWidget(col1, y, fullW, 21, i), y);
                    y += 24;
                }
            }
            this.maxScroll = Math.max(0, (y + 4) - (this.paneY + this.paneH));
        } else if (tab == 4 && !FeatureControlClient.isBlocked("replay")) { // Откат (30с)
            int y = this.paneY;
            y = this.addSection(y, "\u041b\u0451\u0433\u043a\u0438\u0439 \u043e\u0442\u043a\u0430\u0442 \u044d\u043a\u0440\u0430\u043d\u0430 (\u0431\u0435\u0437 \u043f\u0440\u043e\u0441\u0430\u0434\u043a\u0438 FPS)");
            this.addToggle(col1, y, halfW, rowH, "\u0410\u0432\u0442\u043e-\u0437\u0430\u043f\u0438\u0441\u044c (\u0430\u0432\u0442\u043e-\u043e\u0442\u043a\u0430\u0442)", () -> StorageClusterMod.replayEnabled, v -> {
                StorageClusterMod.replayEnabled = v;
                if (v) FeatureControlClient.requestCheckOnToggle();
            });
            this.addScroll(new CustomButton(col2, y, halfW, rowH, FontHelper.styled("\u25cf \u0417\u0430\u043f\u0438\u0441\u0430\u0442\u044c 30\u0441 \u0441\u0435\u0439\u0447\u0430\u0441 (F9)"), b -> ReplayRollbackManager.triggerManualClip(), false), y);
            y += step;
            this.addScroll(new SliderWidget(col1, y, halfW, rowH, "\u0418\u043d\u0442\u0435\u0440\u0432\u0430\u043b (\u043c\u0438\u043d)", 2.0f, 30.0f, 1.0f, true, () -> (float) StorageClusterMod.replayIntervalMinutes, v -> StorageClusterMod.replayIntervalMinutes = Math.round(v)), y);
            this.addScroll(new SliderWidget(col2, y, halfW, rowH, "\u0414\u043b\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c (\u0441\u0435\u043a)", 10.0f, 60.0f, 5.0f, true, () -> (float) StorageClusterMod.replayDurationSeconds, v -> StorageClusterMod.replayDurationSeconds = Math.round(v)), y);
            y += step;
            this.addScroll(new SliderWidget(col1, y, halfW, rowH, "FPS \u043a\u043b\u0438\u043f\u0430", 8.0f, 20.0f, 2.0f, true, () -> (float) StorageClusterMod.replayFps, v -> StorageClusterMod.replayFps = Math.round(v)), y);
            this.addScroll(new SliderWidget(col2, y, halfW, rowH, "\u0421\u0436\u0430\u0442\u0438\u0435 \u0440\u0430\u0437\u043c\u0435\u0440\u0430 (2x-4x)", 2.0f, 4.0f, 1.0f, true, () -> (float) StorageClusterMod.replayDownscale, v -> StorageClusterMod.replayDownscale = Math.round(v)), y);
            y += step;
            this.addScroll(new SliderWidget(col1, y, halfW, rowH, "\u041c\u0430\u043a\u0441. \u0444\u0430\u0439\u043b\u043e\u0432", 2.0f, 20.0f, 1.0f, true, () -> (float) StorageClusterMod.replayMaxClips, v -> StorageClusterMod.replayMaxClips = Math.round(v)), y);
            this.addScroll(new CustomButton(col2, y, halfW, rowH, FontHelper.styled("\u041e\u0442\u043a\u0440\u044b\u0442\u044c \u043f\u0430\u043f\u043a\u0443 \u043a\u043b\u0438\u043f\u043e\u0432"), b -> openFolder(ReplayRollbackManager.getClipsDir().toString()), false), y);
            this.maxScroll = 0;
        } else if (tab == 5) { // Конфиги и Стиль
            int y = this.paneY;
            y = this.addSection(y, "\u041a\u043e\u043d\u0444\u0438\u0433\u0438 (\u041f\u0440\u043e\u0444\u0438\u043b\u0438)");
            this.hasProfileBox = true;
            this.profileBoxX = col1;
            this.profileBoxY = y;
            this.profileBoxW = fullW - 108;
            this.profileBoxH = rowH;
            this.addScroll(new CustomButton(col1 + fullW - 102, y, 102, rowH, FontHelper.styled("+ \u0421\u043e\u0445\u0440\u0430\u043d\u0438\u0442\u044c \u043a\u043e\u043d\u0444\u0438\u0433"), b -> {
                String targetName = newProfileInput.isBlank() ? StorageClusterMod.activeProfileName : newProfileInput;
                if (ConfigManager.saveProfile(targetName)) {
                    NotificationManager.push("\u041a\u043e\u043d\u0444\u0438\u0433", "\u0421\u043e\u0445\u0440\u0430\u043d\u0451\u043d: " + StorageClusterMod.activeProfileName, false);
                    newProfileInput = "";
                    Minecraft.getInstance().setScreen(new VisualsMenuScreen());
                }
            }, false), y);
            y += step;

            List<String> profiles = ConfigManager.listProfiles();
            for (String prof : profiles) {
                boolean active = prof.equalsIgnoreCase(StorageClusterMod.activeProfileName);
                int loadW = fullW - 84;
                String label = (active ? "\u2605 " : "") + prof + (active ? " (\u0430\u043a\u0442\u0438\u0432\u0435\u043d)" : "");
                this.addScroll(new CustomButton(col1, y, loadW, rowH, FontHelper.styled(label), b -> {
                    if (ConfigManager.loadProfile(prof)) {
                        NotificationManager.push("\u041a\u043e\u043d\u0444\u0438\u0433", "\u0417\u0430\u0433\u0440\u0443\u0436\u0435\u043d: " + prof, false);
                        Minecraft.getInstance().setScreen(new VisualsMenuScreen());
                    }
                }, false), y);
                this.addScroll(new CustomButton(col1 + loadW + 4, y, 48, rowH, FontHelper.styled("\u0421\u043e\u0445\u0440."), b -> {
                    ConfigManager.saveProfile(prof);
                    NotificationManager.push("\u041a\u043e\u043d\u0444\u0438\u0433", "\u041e\u0431\u043d\u043e\u0432\u043b\u0451\u043d: " + prof, false);
                }, false), y);
                this.addScroll(new CustomButton(col1 + loadW + 56, y, 28, rowH, FontHelper.styled("\u2715"), b -> {
                    ConfigManager.deleteProfile(prof);
                    Minecraft.getInstance().setScreen(new VisualsMenuScreen());
                }, true), y);
                y += step;
            }

            y += 4;
            y = this.addSection(y, "\u0414\u0438\u0437\u0430\u0439\u043d, \u0428\u0440\u0438\u0444\u0442 \u0438 \u0426\u0432\u0435\u0442\u0430");
            this.addToggle(col1, y, halfW, rowH, "\u0421\u043e\u0432\u0440\u0435\u043c\u0435\u043d\u043d\u044b\u0439 \u0448\u0440\u0438\u0444\u0442 (Sans)", () -> StorageClusterMod.customFontEnabled, v -> StorageClusterMod.customFontEnabled = v);
            this.addCycleButton(col2, y, halfW, rowH, () -> "\u0422\u0435\u043c\u0430: " + ThemeManager.themeLabel(), ThemeManager::cycleTheme);
            y += step;
            this.addCycleButton(col1, y, halfW, rowH, () -> "\u041a\u0430\u0440\u0442\u043e\u0447\u043a\u0438: " + ThemeManager.cardStyleLabel(), ThemeManager::cycleCardStyle);
            this.addToggle(col2, y, halfW, rowH, "Blur (\u0440\u0430\u0437\u043c\u044b\u0442\u0438\u0435 \u0444\u043e\u043d\u0430)", () -> StorageClusterMod.blurEnabled, v -> StorageClusterMod.blurEnabled = v);
            y += step;
            this.addScroll(new SliderWidget(col1, y, halfW, rowH, "\u041e\u0442\u0442\u0435\u043d\u043e\u043a (RGB)", 0.0f, 360.0f, 3.0f, true, () -> StorageClusterMod.customHue, v -> {
                StorageClusterMod.customHue = v;
                StorageClusterMod.themeMode = 6;
            }), y);
            this.addScroll(new SliderWidget(col2, y, halfW, rowH, "\u041d\u0430\u0441\u044b\u0449\u0435\u043d\u043d\u043e\u0441\u0442\u044c RGB", 0.2f, 1.0f, 0.03f, false, () -> StorageClusterMod.customSat, v -> {
                StorageClusterMod.customSat = v;
                StorageClusterMod.themeMode = 6;
            }), y);
            y += step;
            this.addScroll(new SliderWidget(col1, y, halfW, rowH, "\u0421\u043a\u0440\u0443\u0433\u043b\u0435\u043d\u0438\u0435 \u0443\u0433\u043b\u043e\u0432", 0.0f, 8.0f, 1.0f, true, () -> (float) StorageClusterMod.cardRadius, v -> StorageClusterMod.cardRadius = Math.round(v)), y);
            this.addScroll(new SliderWidget(col2, y, halfW, rowH, "\u041f\u0440\u043e\u0437\u0440\u0430\u0447\u043d\u043e\u0441\u0442\u044c HUD", 0.35f, 0.95f, 0.05f, false, () -> StorageClusterMod.hudAlpha, v -> StorageClusterMod.hudAlpha = v), y);
            y += step;
            this.addToggle(col1, y, halfW, rowH, "\u0421\u0433\u043b\u0430\u0436\u0438\u0432\u0430\u043d\u0438\u0435 (AA)", () -> StorageClusterMod.smoothUiEnabled, v -> StorageClusterMod.smoothUiEnabled = v);
            this.addToggle(col2, y, halfW, rowH, "\u0417\u0432\u0443\u043a \u043a\u043b\u0438\u043a\u0430 \u0432 \u043c\u0435\u043d\u044e", () -> StorageClusterMod.menuSoundsEnabled, v -> StorageClusterMod.menuSoundsEnabled = v);

            this.maxScroll = Math.max(0, (y + step + 4) - (this.paneY + this.paneH));
        }

        this.scrollOffset = Mth.clamp(this.scrollOffset, 0, this.maxScroll);
    }

    private void addToggle(int x, int y, int w, int h, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
        this.addScroll(new ToggleButton(x, y, w, h, label, getter, v -> {
            setter.accept(v);
            StorageClusterMod.saveConfig();
        }), y);
    }

    private void addCycleButton(int x, int y, int w, int h, Supplier<String> labelSup, Runnable action) {
        this.addScroll(new CustomButton(x, y, w, h, FontHelper.styled(labelSup.get()), b -> {
            action.run();
            b.setMessage(FontHelper.styled(labelSup.get()));
        }, false), y);
    }

    private int addSection(int y, String title) {
        this.sectionDividers.add(new SectionDivider(y, title));
        return y + 15;
    }

    private void addScroll(AbstractWidget widget, int baseY) {
        this.scrollEntries.add(new ScrollEntry(widget, baseY));
    }

    private void applyScroll(int offsetInt) {
        for (ScrollEntry entry : this.scrollEntries) {
            entry.widget().setY(entry.baseY() - offsetInt);
        }
    }

    private static void openFolder(String dir) {
        try {
            new ProcessBuilder("explorer.exe", dir).start();
        } catch (IOException ignored) {
        }
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (StorageClusterMod.blurEnabled && this.minecraft != null && this.minecraft.level != null) {
            try {
                guiGraphics.blurBeforeThisStratum();
            } catch (Throwable ignored) {
            }
        }
        if (StorageClusterMod.menuAnimEnabled) {
            this.visualScroll = Mth.lerp(0.28f, this.visualScroll, (float) this.scrollOffset);
            if (Math.abs(this.visualScroll - (float) this.scrollOffset) < 0.4f) {
                this.visualScroll = this.scrollOffset;
            }
        } else {
            this.visualScroll = this.scrollOffset;
        }
        int curScroll = Math.round(this.visualScroll);
        this.applyScroll(curScroll);

        float anim = 1.0f;
        if (this.openedAtMs > 0L) {
            float raw = Mth.clamp((float) (System.currentTimeMillis() - this.openedAtMs) / (float) OPEN_ANIM_MS, 0.0f, 1.0f);
            float inv = 1.0f - raw;
            anim = 1.0f - inv * inv * inv;
        }
        guiGraphics.fill(0, 0, this.width, this.height, Math.round(145.0f * anim) << 24);

        int x = this.panelX;
        int y = this.panelY;
        int cx = x + this.panelW / 2;
        int cy = y + this.panelH / 2;
        float scale = 0.92f + 0.08f * anim;
        boolean scaled = scale < 0.999f;
        if (scaled) {
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate((float) cx, (float) cy);
            guiGraphics.pose().scale(scale);
            guiGraphics.pose().translate((float) (-cx), (float) (-cy));
        }

        // Sleek obsidian glass frame + outer glow
        GuiShapeUtils.drawSoftShadow(guiGraphics, x, y, this.panelW, this.panelH, PANEL_RADIUS, Math.round(135.0f * anim));
        if (StorageClusterMod.menuGlowEnabled) {
            GuiShapeUtils.drawRoundedBorder(guiGraphics, x - 1, y - 1, this.panelW + 2, this.panelH + 2, PANEL_RADIUS + 1,
                    ThemeManager.withAlpha(ThemeManager.accentArgb(), Math.round(65.0f * anim)));
        }
        GuiShapeUtils.fillRoundedRect(guiGraphics, x, y, this.panelW, this.panelH, PANEL_RADIUS, ThemeManager.withAlpha(0x0A0F1A, Math.round(240.0f * anim)));
        // Header sheen
        GuiShapeUtils.fillRoundedRect(guiGraphics, x + 1, y + 1, this.panelW - 2, 36, PANEL_RADIUS - 1,
                ThemeManager.withAlpha(ThemeManager.primaryArgb(), Math.round(42.0f * anim)));
        // Left navigation rail background
        GuiShapeUtils.fillRoundedRect(guiGraphics, x + 6, y + 42, 114, this.panelH - 48, 8, ThemeManager.withAlpha(0x060A12, Math.round(175.0f * anim)));
        GuiShapeUtils.drawRoundedBorder(guiGraphics, x, y, this.panelW, this.panelH, PANEL_RADIUS, ThemeManager.withAlpha(ThemeManager.borderArgb(), 210));
        GuiShapeUtils.fillRoundedTopAccent(guiGraphics, x, y, this.panelW, PANEL_RADIUS, ThemeManager.accentArgb());

        // Top Header Brand + Profile & Live FPS Chip (left of [-][+][↺])
        FontHelper.draw(guiGraphics, this.font, "STV0l VIZUAL 2.0", x + 16, y + 10, ThemeManager.accentArgb(), false);
        String hwBadge = StorageClusterMod.holyWorldLegitMode ? "  \u2022  HW 2.4 \u2713" : "";
        String activeTabTitle = dynamicTabName(StorageClusterMod.currentTab);
        if (activeTabTitle == null) activeTabTitle = TAB_NAMES[0];
        FontHelper.draw(guiGraphics, this.font, "\u041f\u0440\u043e\u0444\u0438\u043b\u044c: " + StorageClusterMod.activeProfileName + "  \u2022  " + activeTabTitle + hwBadge, x + 16, y + 22, 0xFF94A3B8, false);

        Minecraft mc = Minecraft.getInstance();
        int fps = mc != null ? mc.getFps() : 0;
        int ping = 0;
        if (mc != null && mc.player != null && mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) {
                ping = info.getLatency();
            }
        }
        String statChip = fps + " FPS | " + ping + "ms";
        int chipW = FontHelper.width(this.font, statChip) + 12;
        int chipX = x + this.panelW - 68 - chipW;
        if (chipX > x + 150) {
            GuiShapeUtils.fillRoundedRect(guiGraphics, chipX, y + 11, chipW, 17, 5, 0xCC0F172A);
            GuiShapeUtils.drawRoundedBorder(guiGraphics, chipX, y + 11, chipW, 17, 5, ThemeManager.withAlpha(ThemeManager.accentArgb(), 140));
            FontHelper.draw(guiGraphics, this.font, statChip, chipX + 6, y + 15, 0xFFE2E8F0, false);
        }

        guiGraphics.fill(x + 12, y + 38, x + this.panelW - 12, y + 39, ThemeManager.withAlpha(ThemeManager.borderArgb(), 130));

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.enableScissor(this.paneX - 3, this.paneY - 1, this.paneX + this.paneW + 8, this.paneY + this.paneH + 1);
        for (SectionDivider div : this.sectionDividers) {
            int dy = div.y() - curScroll;
            if (dy + 15 < this.paneY || dy > this.paneY + this.paneH) {
                continue;
            }
            FontHelper.draw(guiGraphics, this.font, div.title(), this.paneX + 2, dy + 2, ThemeManager.accentArgb(), false);
            int titleW = FontHelper.width(this.font, div.title());
            guiGraphics.fill(this.paneX + titleW + 8, dy + 6, this.paneX + this.paneW - 2, dy + 7, ThemeManager.withAlpha(ThemeManager.borderArgb(), 110));
        }

        if (StorageClusterMod.currentTab == 4 && !FeatureControlClient.isBlocked("replay")) {
            this.renderReplayStatusCard(guiGraphics, this.paneX, this.paneY + 114 - curScroll, this.paneW);
        } else if (StorageClusterMod.currentTab == 5 && this.hasProfileBox) {
            this.renderProfileInputBox(guiGraphics, this.profileBoxX, this.profileBoxY - curScroll, this.profileBoxW, this.profileBoxH);
        }

        boolean inPane = mouseX >= this.paneX && mouseX <= this.paneX + this.paneW && mouseY >= this.paneY && mouseY < this.paneY + this.paneH;
        int subMouseX = inPane ? mouseX : -9999;
        int subMouseY = inPane ? mouseY : -9999;
        for (ScrollEntry entry : this.scrollEntries) {
            AbstractWidget w = entry.widget();
            if (w.getY() + w.getHeight() < this.paneY || w.getY() > this.paneY + this.paneH) {
                continue;
            }
            w.render(guiGraphics, subMouseX, subMouseY, partialTick);
        }
        guiGraphics.disableScissor();

        if (this.maxScroll > 0) {
            int barX = this.paneX + this.paneW + 4;
            int barW = 3;
            GuiShapeUtils.fillRoundedRect(guiGraphics, barX, this.paneY, barW, this.paneH, 2, 0x55334155);
            int totalH = this.paneH + this.maxScroll;
            int thumbH = Math.max(22, Math.round((float) this.paneH * ((float) this.paneH / (float) totalH)));
            int thumbY = this.paneY + Math.round((float) (this.paneH - thumbH) * ((float) curScroll / (float) this.maxScroll));
            GuiShapeUtils.fillRoundedRect(guiGraphics, barX, thumbY, barW, thumbH, 2, ThemeManager.accentArgb());
        }

        // Bottom-right corner resize grip
        boolean gripHover = this.resizingPanel || (mouseX >= x + this.panelW - 14 && mouseX <= x + this.panelW && mouseY >= y + this.panelH - 14 && mouseY <= y + this.panelH);
        int gripCol = gripHover ? ThemeManager.accentArgb() : 0x8864748B;
        int gx = x + this.panelW - 4;
        int gy = y + this.panelH - 4;
        guiGraphics.fill(gx - 2, gy - 1, gx, gy, gripCol);
        guiGraphics.fill(gx - 1, gy - 2, gx, gy, gripCol);
        guiGraphics.fill(gx - 6, gy - 1, gx - 5, gy, gripCol);
        guiGraphics.fill(gx - 5, gy - 2, gx - 4, gy - 1, gripCol);
        guiGraphics.fill(gx - 4, gy - 3, gx - 3, gy - 2, gripCol);
        guiGraphics.fill(gx - 3, gy - 4, gx - 2, gy - 3, gripCol);
        guiGraphics.fill(gx - 2, gy - 5, gx - 1, gy - 4, gripCol);
        if (this.resizingPanel) {
            String dim = this.panelW + "x" + this.panelH;
            int dw = FontHelper.width(this.font, dim) + 8;
            GuiShapeUtils.fillRoundedRect(guiGraphics, gx - dw - 8, gy - 16, dw, 12, 3, 0xCC0A0F1A);
            FontHelper.draw(guiGraphics, this.font, dim, gx - dw - 4, gy - 14, ThemeManager.accentArgb(), false);
        }

        if (scaled) {
            guiGraphics.pose().popMatrix();
        }
    }

    private void renderReplayStatusCard(GuiGraphics g, int x, int y, int w) {
        GuiShapeUtils.fillRoundedRect(g, x, y, w, 46, 6, 0xB80F172A);
        GuiShapeUtils.drawRoundedBorder(g, x, y, w, 46, 6, ReplayRollbackManager.isRecording() ? 0xFFEF4444 : ThemeManager.borderArgb());
        String status = "\u0421\u0442\u0430\u0442\u0443\u0441: " + ReplayRollbackManager.getStatusLabel();
        FontHelper.draw(g, this.font, status, x + 10, y + 8, ReplayRollbackManager.isRecording() ? 0xFFFCA5A5 : ThemeManager.accentArgb(), false);
        FontHelper.draw(g, this.font, "\u041f\u0430\u043f\u043a\u0430: " + ReplayRollbackManager.getClipsDir().toString(), x + 10, y + 21, 0xFF94A3B8, false);
        FontHelper.draw(g, this.font, "\u0424\u043e\u0440\u043c\u0430\u0442: MJPEG .avi (\u043e\u0442\u043a\u0440\u044b\u0432\u0430\u0435\u0442\u0441\u044f \u0432 Windows / VLC / Discord, \u043a\u043e\u0434\u0438\u0440\u0443\u0435\u0442\u0441\u044f \u0432 \u0444\u043e\u043d\u0435)", x + 10, y + 33, 0xFF64748B, false);
    }

    private void renderProfileInputBox(GuiGraphics g, int x, int y, int w, int h) {
        GuiShapeUtils.fillRoundedRect(g, x, y, w, h, 5, this.editingProfileInput ? 0xE60F172A : 0xB80F172A);
        GuiShapeUtils.drawRoundedBorder(g, x, y, w, h, 5, this.editingProfileInput ? ThemeManager.accentArgb() : ThemeManager.borderArgb());
        String shown = this.newProfileInput.isEmpty() && !this.editingProfileInput
                ? "\u0418\u043c\u044f \u043d\u043e\u0432\u043e\u0433\u043e \u043a\u043e\u043d\u0444\u0438\u0433\u0430 (\u043d\u0430\u043f\u0440\u0438\u043c\u0435\u0440: pvp_holik)..."
                : this.newProfileInput + (this.editingProfileInput && System.currentTimeMillis() / 500L % 2L == 0L ? "_" : "");
        FontHelper.draw(g, this.font, shown, x + 7, y + 6, this.newProfileInput.isEmpty() && !this.editingProfileInput ? 0xFF64748B : 0xFFF8FAFC, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        if (event.button() == 0 && mx >= this.panelX + this.panelW - 14 && mx <= this.panelX + this.panelW + 2
                && my >= this.panelY + this.panelH - 14 && my <= this.panelY + this.panelH + 2) {
            this.resizingPanel = true;
            this.resizeStartMouseX = (int) Math.round(mx);
            this.resizeStartMouseY = (int) Math.round(my);
            this.resizeStartW = this.panelW;
            this.resizeStartH = this.panelH;
            if (StorageClusterMod.menuX < 0 || StorageClusterMod.menuY < 0) {
                StorageClusterMod.menuX = this.panelX;
                StorageClusterMod.menuY = this.panelY;
            }
            return true;
        }
        if (this.maxScroll > 0 && mx >= this.paneX + this.paneW && mx <= this.paneX + this.paneW + 10 && my >= this.paneY && my <= this.paneY + this.paneH) {
            this.draggingScrollbar = true;
            this.updateScrollFromMouse(my);
            return true;
        }
        this.editingCommandIdx = -1;
        this.editingProfileInput = false;
        int curScroll = Math.round(this.visualScroll);
        if (StorageClusterMod.currentTab == 5 && this.hasProfileBox && mx >= this.profileBoxX && mx <= this.profileBoxX + this.profileBoxW
                && my >= this.profileBoxY - curScroll && my <= this.profileBoxY - curScroll + this.profileBoxH) {
            this.editingProfileInput = true;
            return true;
        }
        if (mx >= this.paneX && mx <= this.paneX + this.paneW && my >= this.paneY && my < this.paneY + this.paneH) {
            for (int i = this.scrollEntries.size() - 1; i >= 0; i--) {
                AbstractWidget w = this.scrollEntries.get(i).widget();
                if (w.getY() + w.getHeight() < this.paneY || w.getY() > this.paneY + this.paneH || !w.mouseClicked(event, doubleClick)) {
                    continue;
                }
                this.activeScrollWidget = w;
                return true;
            }
        }
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        if (event.button() == 0 && mx >= this.panelX && mx <= this.panelX + this.panelW && my >= this.panelY && my <= this.panelY + 38) {
            this.draggingPanel = true;
            this.panelDragOffsetX = (int) Math.round(mx) - this.panelX;
            this.panelDragOffsetY = (int) Math.round(my) - this.panelY;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (this.draggingPanel) {
            StorageClusterMod.menuX = Mth.clamp((int) Math.round(event.x()) - this.panelDragOffsetX, 4, Math.max(4, this.width - this.panelW - 4));
            StorageClusterMod.menuY = Mth.clamp((int) Math.round(event.y()) - this.panelDragOffsetY, 4, Math.max(4, this.height - this.panelH - 4));
            this.clearWidgets();
            this.init();
            return true;
        }
        if (this.resizingPanel) {
            int dw = (int) Math.round(event.x()) - this.resizeStartMouseX;
            int dh = (int) Math.round(event.y()) - this.resizeStartMouseY;
            int maxW = Math.min(MAX_PANEL_W, Math.max(MIN_PANEL_W, this.width - this.panelX - 4));
            int maxH = Math.min(MAX_PANEL_H, Math.max(MIN_PANEL_H, this.height - this.panelY - 4));
            StorageClusterMod.menuW = Mth.clamp(this.resizeStartW + dw, MIN_PANEL_W, Math.max(MIN_PANEL_W, maxW));
            StorageClusterMod.menuH = Mth.clamp(this.resizeStartH + dh, MIN_PANEL_H, Math.max(MIN_PANEL_H, maxH));
            this.clearWidgets();
            this.init();
            return true;
        }
        if (this.draggingScrollbar) {
            this.updateScrollFromMouse(event.y());
            return true;
        }
        if (this.activeScrollWidget != null && this.activeScrollWidget.mouseDragged(event, deltaX, deltaY)) {
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.draggingPanel || this.resizingPanel) {
            this.draggingPanel = false;
            this.resizingPanel = false;
            StorageClusterMod.saveConfig();
            return true;
        }
        this.draggingScrollbar = false;
        if (this.activeScrollWidget != null) {
            AbstractWidget w = this.activeScrollWidget;
            this.activeScrollWidget = null;
            w.mouseReleased(event);
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.maxScroll > 0 && mouseX >= this.paneX - 4 && mouseX <= this.paneX + this.paneW + 12 && mouseY >= this.paneY && mouseY <= this.paneY + this.paneH) {
            this.scrollOffset = Mth.clamp(this.scrollOffset - (int) Math.round(verticalAmount * 24.0), 0, this.maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (this.editingProfileInput) {
            if (key == 256) {
                this.editingProfileInput = false;
                return true;
            }
            if (key == 257 || key == 335) {
                if (ConfigManager.saveProfile(this.newProfileInput)) {
                    NotificationManager.push("\u041a\u043e\u043d\u0444\u0438\u0433", "\u0421\u043e\u0445\u0440\u0430\u043d\u0451\u043d: " + StorageClusterMod.activeProfileName, false);
                    this.newProfileInput = "";
                    Minecraft.getInstance().setScreen(new VisualsMenuScreen());
                }
                return true;
            }
            if (key == 259 && !this.newProfileInput.isEmpty()) {
                this.newProfileInput = this.newProfileInput.substring(0, this.newProfileInput.length() - 1);
                return true;
            }
            return true;
        }
        if (this.recordingBindIdx >= 0 && this.recordingBindIdx < CommandBindManager.getBinds().size()) {
            CommandBindManager.CommandBind bind = CommandBindManager.getBinds().get(this.recordingBindIdx);
            if (key == 256) {
                this.recordingBindIdx = -1;
                this.recordedKey1 = 0;
                this.recordedTwoKeys = false;
                return true;
            }
            if (key == 259 || key == 261) {
                bind.key1 = 0;
                bind.key2 = 0;
                bind.enabled = false;
                CommandBindManager.save();
                this.recordingBindIdx = -1;
                this.recordedKey1 = 0;
                this.recordedTwoKeys = false;
                return true;
            }
            if (key > 0) {
                if (this.recordedKey1 == 0) {
                    this.recordedKey1 = key;
                    this.recordedTwoKeys = false;
                } else if (key != this.recordedKey1) {
                    bind.key1 = this.recordedKey1;
                    bind.key2 = key;
                    bind.enabled = true;
                    this.recordedTwoKeys = true;
                    CommandBindManager.save();
                    this.recordingBindIdx = -1;
                    this.recordedKey1 = 0;
                }
            }
            return true;
        }
        if (this.editingCommandIdx >= 0 && this.editingCommandIdx < CommandBindManager.getBinds().size()) {
            CommandBindManager.CommandBind bind = CommandBindManager.getBinds().get(this.editingCommandIdx);
            if (key == 256 || key == 257 || key == 335) {
                this.editingCommandIdx = -1;
                CommandBindManager.save();
                return true;
            }
            if (key == 259) {
                if (!bind.command.isEmpty()) {
                    bind.command = bind.command.substring(0, bind.command.length() - 1);
                    CommandBindManager.save();
                }
                return true;
            }
            if (key == 86 && (event.modifiers() & 2) != 0 && this.minecraft != null && this.minecraft.keyboardHandler != null) {
                String clip = this.minecraft.keyboardHandler.getClipboard();
                if (clip != null && !clip.isEmpty()) {
                    String combined = bind.command + clip.replaceAll("[\r\n]+", " ");
                    bind.command = combined.length() > 64 ? combined.substring(0, 64) : combined;
                    CommandBindManager.save();
                }
                return true;
            }
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (this.recordingBindIdx >= 0 && this.recordingBindIdx < CommandBindManager.getBinds().size()
                && this.recordedKey1 != 0 && !this.recordedTwoKeys && event.key() == this.recordedKey1) {
            CommandBindManager.CommandBind bind = CommandBindManager.getBinds().get(this.recordingBindIdx);
            bind.key1 = this.recordedKey1;
            bind.key2 = 0;
            bind.enabled = true;
            CommandBindManager.save();
            this.recordingBindIdx = -1;
            this.recordedKey1 = 0;
            return true;
        }
        return super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (this.editingProfileInput) {
            if (event.isAllowedChatCharacter() && this.newProfileInput.length() < 24) {
                this.newProfileInput = this.newProfileInput + event.codepointAsString();
            }
            return true;
        }
        if (this.editingCommandIdx >= 0 && this.editingCommandIdx < CommandBindManager.getBinds().size()) {
            CommandBindManager.CommandBind bind = CommandBindManager.getBinds().get(this.editingCommandIdx);
            if (event.isAllowedChatCharacter() && bind.command.length() < 64) {
                bind.command = bind.command + event.codepointAsString();
                CommandBindManager.save();
            }
            return true;
        }
        return super.charTyped(event);
    }

    private void updateScrollFromMouse(double my) {
        if (this.maxScroll <= 0) {
            return;
        }
        float ratio = Mth.clamp((float) ((my - this.paneY) / Math.max(1, this.paneH)), 0.0f, 1.0f);
        this.scrollOffset = Math.round(ratio * this.maxScroll);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static void playClickSound() {
        if (!StorageClusterMod.menuSoundsEnabled) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.getSoundManager() != null) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        }
    }

    public static class TabButton extends Button {
        private final int tabId;

        public TabButton(int x, int y, int width, int height, String text, int tabId) {
            super(x, y, width, height, FontHelper.styled(text), button -> {
                if (StorageClusterMod.currentTab != tabId) {
                    VisualsMenuScreen.playClickSound();
                    StorageClusterMod.currentTab = tabId;
                    Minecraft.getInstance().setScreen(new VisualsMenuScreen());
                }
            }, Button.DEFAULT_NARRATION);
            this.tabId = tabId;
        }

        @Override
        protected void renderContents(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            boolean active = StorageClusterMod.currentTab == this.tabId;
            boolean hovered = this.isHovered();
            int bgColor = active ? ThemeManager.withAlpha(ThemeManager.primaryArgb(), 135) : (hovered ? 0xAA1E293B : 0x55111827);
            GuiShapeUtils.fillRoundedRect(guiGraphics, this.getX(), this.getY(), this.width, this.height, 6, bgColor);
            if (active) {
                GuiShapeUtils.drawRoundedBorder(guiGraphics, this.getX(), this.getY(), this.width, this.height, 6, ThemeManager.withAlpha(ThemeManager.accentArgb(), 220));
                GuiShapeUtils.fillRoundedRect(guiGraphics, this.getX() + 3, this.getY() + 4, 2, this.height - 8, 1, ThemeManager.accentArgb());
            }
            Minecraft mc = Minecraft.getInstance();
            int textColor = active ? 0xFFFFFFFF : (hovered ? 0xFFE2E8F0 : 0xFF94A3B8);
            guiGraphics.drawCenteredString(mc.font, FontHelper.styled(this.getMessage()), this.getX() + this.width / 2, this.getY() + (this.height - 8) / 2, textColor);
        }
    }

    public static class CustomButton extends Button {
        private final boolean dangerStyle;

        public CustomButton(int x, int y, int width, int height, Component message, Button.OnPress onPress) {
            this(x, y, width, height, message, onPress, false);
        }

        public CustomButton(int x, int y, int width, int height, Component message, Button.OnPress onPress, boolean dangerStyle) {
            super(x, y, width, height, message, button -> {
                VisualsMenuScreen.playClickSound();
                onPress.onPress(button);
            }, Button.DEFAULT_NARRATION);
            this.dangerStyle = dangerStyle;
        }

        @Override
        protected void renderContents(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            int bgColor;
            int borderColor;
            if (this.dangerStyle) {
                bgColor = this.isHovered() ? 0xEEB91C1C : 0xAA7F1D1D;
                borderColor = 0xFFFB7185;
            } else {
                bgColor = this.isHovered() ? ThemeManager.withAlpha(ThemeManager.primaryArgb(), 155) : ThemeManager.withAlpha(ThemeManager.primaryArgb(), 78);
                borderColor = this.isHovered() ? ThemeManager.accentArgb() : ThemeManager.withAlpha(ThemeManager.primaryArgb(), 200);
            }
            GuiShapeUtils.fillRoundedRect(guiGraphics, this.getX(), this.getY(), this.width, this.height, 6, bgColor);
            GuiShapeUtils.drawRoundedBorder(guiGraphics, this.getX(), this.getY(), this.width, this.height, 6, borderColor);
            Minecraft mc = Minecraft.getInstance();
            guiGraphics.drawCenteredString(mc.font, FontHelper.styled(this.getMessage()), this.getX() + this.width / 2, this.getY() + (this.height - 8) / 2, 0xFFF8FAFC);
        }
    }

    public static class ToggleButton extends Button {
        private final String text;
        private final BooleanSupplier getter;
        private float animProgress;

        public ToggleButton(int x, int y, int width, int height, String text, BooleanSupplier getter, Consumer<Boolean> setter) {
            super(x, y, width, height, Component.literal(text), button -> {
                VisualsMenuScreen.playClickSound();
                setter.accept(!getter.getAsBoolean());
            }, Button.DEFAULT_NARRATION);
            this.text = text;
            this.getter = getter;
            this.animProgress = getter.getAsBoolean() ? 1.0f : 0.0f;
        }

        @Override
        protected void renderContents(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            boolean enabled = this.getter.getAsBoolean();
            this.animProgress = Mth.lerp(0.28f, this.animProgress, enabled ? 1.0f : 0.0f);
            boolean hovered = this.isHovered();
            int bgColor = hovered ? 0xCC1E293B : 0x990F172A;
            GuiShapeUtils.fillRoundedRect(guiGraphics, this.getX(), this.getY(), this.width, this.height, 6, bgColor);
            if (this.animProgress > 0.05f) {
                GuiShapeUtils.drawRoundedBorder(guiGraphics, this.getX(), this.getY(), this.width, this.height, 6,
                        ThemeManager.withAlpha(ThemeManager.primaryArgb(), Math.round(115.0f * this.animProgress)));
            }
            Minecraft mc = Minecraft.getInstance();
            FontHelper.draw(guiGraphics, mc.font, this.text, this.getX() + 7, this.getY() + 6, hovered ? 0xFFFFFFFF : 0xFFE2E8F0, false);

            int toggleWidth = 22;
            int toggleHeight = 10;
            int toggleX = this.getX() + this.width - toggleWidth - 6;
            int toggleY = this.getY() + (this.height - toggleHeight) / 2;
            int trackColor = ThemeManager.lerpArgb(0xFF334155, ThemeManager.primaryArgb(), this.animProgress);
            GuiShapeUtils.fillRoundedRect(guiGraphics, toggleX, toggleY, toggleWidth, toggleHeight, 5, trackColor);
            int knobTravel = toggleWidth - toggleHeight;
            int knobX = toggleX + 1 + Math.round((float) knobTravel * this.animProgress);
            GuiShapeUtils.fillRoundedRect(guiGraphics, knobX, toggleY + 1, toggleHeight - 2, toggleHeight - 2, 4, 0xFFFFFFFF);
        }
    }

    public static class SliderWidget extends AbstractWidget {
        private final String label;
        private final float min;
        private final float max;
        private final float step;
        private final boolean integerMode;
        private final Supplier<Float> getter;
        private final Consumer<Float> setter;

        public SliderWidget(int x, int y, int width, int height, String label, float min, float max, float step, boolean integerMode, Supplier<Float> getter, Consumer<Float> setter) {
            super(x, y, width, height, Component.literal(label));
            this.label = label;
            this.min = min;
            this.max = max;
            this.step = step;
            this.integerMode = integerMode;
            this.getter = getter;
            this.setter = setter;
        }

        private void updateFromMouse(double mouseX) {
            float t = Mth.clamp((float) ((mouseX - this.getX()) / this.width), 0.0f, 1.0f);
            float raw = this.min + t * (this.max - this.min);
            float snapped = Math.round(raw / this.step) * this.step;
            this.setter.accept(Mth.clamp(snapped, this.min, this.max));
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            this.updateFromMouse(event.x());
        }

        @Override
        protected void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
            this.updateFromMouse(event.x());
        }

        @Override
        public void onRelease(MouseButtonEvent event) {
            StorageClusterMod.saveConfig();
        }

        @Override
        protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            float val = Mth.clamp(this.getter.get(), this.min, this.max);
            float ratio = (val - this.min) / (this.max - this.min);
            int bgColor = this.isHovered() ? 0xCC1E293B : 0x990F172A;
            GuiShapeUtils.fillRoundedRect(guiGraphics, this.getX(), this.getY(), this.width, this.height, 6, bgColor);
            int fillW = Math.max(0, Math.round((float) this.width * ratio));
            if (fillW >= 6) {
                GuiShapeUtils.fillRoundedRect(guiGraphics, this.getX(), this.getY(), fillW, this.height, 6, ThemeManager.withAlpha(ThemeManager.primaryArgb(), 85));
            }
            if (fillW >= 3) {
                GuiShapeUtils.fillRoundedRect(guiGraphics, this.getX() + 3, this.getY() + this.height - 2, Math.max(2, fillW - 6), 2, 1, ThemeManager.accentArgb());
                int thumbX = Mth.clamp(this.getX() + fillW - 2, this.getX() + 2, this.getX() + this.width - 5);
                GuiShapeUtils.fillRoundedRect(guiGraphics, thumbX, this.getY() + this.height - 4, 3, 4, 1, 0xFFFFFFFF);
            }
            Minecraft mc = Minecraft.getInstance();
            String valueText = this.integerMode ? Integer.toString(Math.round(val)) : String.format("%.2f", val);
            FontHelper.draw(guiGraphics, mc.font, this.label, this.getX() + 7, this.getY() + 6, 0xFFE2E8F0, false);
            FontHelper.draw(guiGraphics, mc.font, valueText, this.getX() + this.width - FontHelper.width(mc.font, valueText) - 7, this.getY() + 6, ThemeManager.accentArgb(), false);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        }
    }

    public class BindRowWidget extends AbstractWidget {
        private final int bindIndex;

        public BindRowWidget(int x, int y, int width, int height, int bindIndex) {
            super(x, y, width, height, Component.empty());
            this.bindIndex = bindIndex;
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            if (this.bindIndex < 0 || this.bindIndex >= CommandBindManager.getBinds().size()) {
                return false;
            }
            double mx = event.x();
            double my = event.y();
            if (mx < this.getX() || mx > this.getX() + this.width || my < this.getY() || my > this.getY() + this.height) {
                return false;
            }
            CommandBindManager.CommandBind bind = CommandBindManager.getBinds().get(this.bindIndex);
            int x = this.getX();
            int enW = 20;
            int keyX = x + enW + 4;
            int keyW = 92;
            int cmdX = keyX + keyW + 4;
            int delW = 16;
            int modeW = 36;
            int delX = x + this.width - delW - 2;
            int modeX = delX - modeW - 3;
            int cmdW = Math.max(40, modeX - cmdX - 4);
            VisualsMenuScreen.playClickSound();
            if (mx <= x + enW + 2) {
                bind.enabled = !bind.enabled;
                CommandBindManager.save();
                return true;
            }
            if (mx >= keyX && mx <= keyX + keyW) {
                VisualsMenuScreen.this.recordingBindIdx = this.bindIndex;
                VisualsMenuScreen.this.recordedKey1 = 0;
                VisualsMenuScreen.this.recordedTwoKeys = false;
                VisualsMenuScreen.this.editingCommandIdx = -1;
                return true;
            }
            if (mx >= cmdX && mx <= cmdX + cmdW) {
                VisualsMenuScreen.this.editingCommandIdx = this.bindIndex;
                VisualsMenuScreen.this.recordingBindIdx = -1;
                return true;
            }
            if (mx >= modeX && mx <= modeX + modeW) {
                bind.openChatOnly = !bind.openChatOnly;
                CommandBindManager.save();
                return true;
            }
            if (mx >= delX) {
                CommandBindManager.removeBind(this.bindIndex);
                Minecraft.getInstance().setScreen(new VisualsMenuScreen());
                return true;
            }
            return true;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            if (this.bindIndex < 0 || this.bindIndex >= CommandBindManager.getBinds().size()) {
                return;
            }
            CommandBindManager.CommandBind bind = CommandBindManager.getBinds().get(this.bindIndex);
            int x = this.getX();
            int y = this.getY();
            int h = this.height;
            GuiShapeUtils.fillRoundedRect(g, x, y, this.width, h, 5, 0x990F172A);
            GuiShapeUtils.drawRoundedBorder(g, x, y, this.width, h, 5, bind.enabled ? ThemeManager.withAlpha(ThemeManager.primaryArgb(), 120) : ThemeManager.withAlpha(ThemeManager.borderArgb(), 130));
            Minecraft mc = Minecraft.getInstance();
            int enW = 18;
            GuiShapeUtils.fillRoundedRect(g, x + 3, y + 3, enW, h - 6, 4, bind.enabled ? ThemeManager.primaryArgb() : 0xFF334155);
            FontHelper.drawCentered(g, mc.font, bind.enabled ? "\u2713" : " ", x + 3 + enW / 2, y + 6, 0xFFFFFFFF);

            int keyX = x + enW + 6;
            int keyW = 92;
            boolean recording = VisualsMenuScreen.this.recordingBindIdx == this.bindIndex;
            GuiShapeUtils.fillRoundedRect(g, keyX, y + 3, keyW, h - 6, 4, recording ? 0xCC1E3A8A : 0xCC1E293B);
            GuiShapeUtils.drawRoundedBorder(g, keyX, y + 3, keyW, h - 6, 4, recording ? ThemeManager.accentArgb() : ThemeManager.borderArgb());
            String keyTxt = recording ? (VisualsMenuScreen.this.recordedKey1 != 0 ? CommandBindManager.keyLabel(VisualsMenuScreen.this.recordedKey1) + " + ?" : "\u0416\u043c\u0438 1-2 \u043a\u043b...") : bind.formatKeys();
            FontHelper.drawCentered(g, mc.font, this.trimToWidth(mc, keyTxt, keyW - 6), keyX + keyW / 2, y + 6, recording ? 0xFF7DD3FC : 0xFFE2E8F0);

            int delW = 16;
            int modeW = 36;
            int delX = x + this.width - delW - 3;
            int modeX = delX - modeW - 3;
            GuiShapeUtils.fillRoundedRect(g, modeX, y + 3, modeW, h - 6, 4, 0xCC1E293B);
            FontHelper.drawCentered(g, mc.font, bind.openChatOnly ? "\u0427\u0430\u0442" : "\u0421\u0440\u0430\u0437\u0443", modeX + modeW / 2, y + 6, ThemeManager.accentArgb());

            GuiShapeUtils.fillRoundedRect(g, delX, y + 3, delW, h - 6, 4, 0xAA991B1B);
            FontHelper.drawCentered(g, mc.font, "\u2715", delX + delW / 2, y + 6, 0xFFFCA5A5);

            int cmdX = keyX + keyW + 4;
            int cmdW = Math.max(40, modeX - cmdX - 4);
            boolean editing = VisualsMenuScreen.this.editingCommandIdx == this.bindIndex;
            GuiShapeUtils.fillRoundedRect(g, cmdX, y + 3, cmdW, h - 6, 4, editing ? 0xEE0F172A : 0xAA0B111E);
            GuiShapeUtils.drawRoundedBorder(g, cmdX, y + 3, cmdW, h - 6, 4, editing ? ThemeManager.accentArgb() : ThemeManager.withAlpha(ThemeManager.borderArgb(), 150));
            String rawCmd = bind.command;
            String shown = rawCmd.isEmpty() && !editing ? "/\u043a\u043e\u043c\u0430\u043d\u0434\u0430..." : rawCmd;
            if (editing && System.currentTimeMillis() / 500L % 2L == 0L) {
                shown = shown + "_";
            }
            FontHelper.draw(g, mc.font, this.trimToWidth(mc, shown, cmdW - 8), cmdX + 4, y + 6, rawCmd.isEmpty() && !editing ? 0xFF64748B : 0xFFF8FAFC, false);
        }

        private String trimToWidth(Minecraft mc, String s, int maxW) {
            if (FontHelper.width(mc.font, s) <= maxW) {
                return s;
            }
            String out = s;
            while (!out.isEmpty() && FontHelper.width(mc.font, out) > maxW) {
                out = out.substring(1);
            }
            return out;
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        }
    }

    private final class FeatureGrid {
        private final int col1, col2, halfW, fullW, rowH, step;
        private int y;
        private int col = 0;
        private String pendingSection = null;

        FeatureGrid(int col1, int col2, int halfW, int fullW, int rowH, int step, int startY) {
            this.col1 = col1;
            this.col2 = col2;
            this.halfW = halfW;
            this.fullW = fullW;
            this.rowH = rowH;
            this.step = step;
            this.y = startY;
        }

        void section(String title) {
            this.flushRow();
            this.pendingSection = title;
        }

        void gap(int px) {
            this.flushRow();
            if (this.pendingSection == null) {
                this.y += px;
            }
        }

        void toggle(String featureId, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
            if (featureId != null && FeatureControlClient.isBlocked(featureId)) {
                return;
            }
            this.ensureSection();
            int x = this.col == 0 ? this.col1 : this.col2;
            VisualsMenuScreen.this.addToggle(x, this.y, this.halfW, this.rowH, label, getter, v -> {
                setter.accept(v);
                if (v && featureId != null) {
                    FeatureControlClient.requestCheckOnToggle();
                }
            });
            this.advanceHalf();
        }

        void cycle(String featureId, Supplier<String> labelSup, Runnable action) {
            if (featureId != null && FeatureControlClient.isBlocked(featureId)) {
                return;
            }
            this.ensureSection();
            int x = this.col == 0 ? this.col1 : this.col2;
            VisualsMenuScreen.this.addCycleButton(x, this.y, this.halfW, this.rowH, labelSup, action);
            this.advanceHalf();
        }

        void button(String featureId, String label, Button.OnPress onPress) {
            if (featureId != null && FeatureControlClient.isBlocked(featureId)) {
                return;
            }
            this.ensureSection();
            int x = this.col == 0 ? this.col1 : this.col2;
            VisualsMenuScreen.this.addScroll(new CustomButton(x, this.y, this.halfW, this.rowH, FontHelper.styled(label), onPress, false), this.y);
            this.advanceHalf();
        }

        void sliderHalf(String featureId, String label, float min, float max, float stepVal, boolean intMode,
                        Supplier<Float> getter, Consumer<Float> setter) {
            if (featureId != null && FeatureControlClient.isBlocked(featureId)) {
                return;
            }
            this.ensureSection();
            int x = this.col == 0 ? this.col1 : this.col2;
            VisualsMenuScreen.this.addScroll(new SliderWidget(x, this.y, this.halfW, this.rowH, label, min, max, stepVal, intMode, getter, setter), this.y);
            this.advanceHalf();
        }

        void sliderFull(String featureId, String label, float min, float max, float stepVal, boolean intMode,
                        Supplier<Float> getter, Consumer<Float> setter) {
            if (featureId != null && FeatureControlClient.isBlocked(featureId)) {
                return;
            }
            this.ensureSection();
            this.flushRow();
            VisualsMenuScreen.this.addScroll(new SliderWidget(this.col1, this.y, this.fullW, this.rowH, label, min, max, stepVal, intMode, getter, setter), this.y);
            this.y += this.step;
        }

        int finishY() {
            this.flushRow();
            return this.y;
        }

        private void ensureSection() {
            if (this.pendingSection != null) {
                this.y = VisualsMenuScreen.this.addSection(this.y, this.pendingSection);
                this.pendingSection = null;
                this.col = 0;
            }
        }

        private void advanceHalf() {
            if (this.col == 0) {
                this.col = 1;
            } else {
                this.col = 0;
                this.y += this.step;
            }
        }

        private void flushRow() {
            if (this.col == 1) {
                this.col = 0;
                this.y += this.step;
            }
        }
    }

    private record SectionDivider(int y, String title) {
    }

    private record ScrollEntry(AbstractWidget widget, int baseY) {
    }
}
