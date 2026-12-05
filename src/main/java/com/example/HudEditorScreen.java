/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.input.MouseButtonEvent
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 */
package com.example;

import com.example.GuiShapeUtils;
import com.example.HolyWorldHud;
import com.example.StorageClusterMod;
import com.example.ThemeManager;
import com.example.VisualsMenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class HudEditorScreen
extends Screen {
    private DragTarget dragTarget = DragTarget.NONE;
    private DragTarget selectedTarget = DragTarget.COOLDOWNS;
    private int dragOffsetX;
    private int dragOffsetY;
    private HolyWorldHud.WidgetBounds watermarkBounds;
    private HolyWorldHud.WidgetBounds cooldownsBounds;
    private HolyWorldHud.WidgetBounds buffsBounds;
    private HolyWorldHud.WidgetBounds armorBounds;
    private HolyWorldHud.WidgetBounds teammateArmorBounds;
    private HolyWorldHud.WidgetBounds eventsBounds;
    private HolyWorldHud.WidgetBounds pvpCounterBounds;
    private HolyWorldHud.WidgetBounds hpHudBounds;
    private HolyWorldHud.WidgetBounds coordsHudBounds;
    private HolyWorldHud.WidgetBounds targetHudBounds;
    private HolyWorldHud.WidgetBounds sessionHudBounds;
    private HolyWorldHud.WidgetBounds comboHudBounds;
    private HolyWorldHud.WidgetBounds arrayListBounds;
    private HolyWorldHud.WidgetBounds keystrokesBounds;
    private HolyWorldHud.WidgetBounds scoreboardBounds;

    public HudEditorScreen() {
        super((Component)Component.literal((String)"\u0420\u0435\u0434\u0430\u043a\u0442\u043e\u0440 HUD"));
    }

    protected void init() {
        int centerX = this.width / 2;
        int btnY = this.height - 28;
        this.addRenderableWidget(new VisualsMenuScreen.CustomButton(centerX - 185, btnY, 24, 18, (Component)Component.literal((String)"-"), b -> this.adjustScale(this.selectedTarget, -0.05f)));
        this.addRenderableWidget(new VisualsMenuScreen.CustomButton(centerX - 157, btnY, 24, 18, (Component)Component.literal((String)"+"), b -> this.adjustScale(this.selectedTarget, 0.05f)));
        this.addRenderableWidget(new VisualsMenuScreen.CustomButton(centerX - 125, btnY, 120, 18, (Component)Component.literal((String)"\u0421\u0431\u0440\u043e\u0441\u0438\u0442\u044c \u0432\u0441\u0451"), b -> StorageClusterMod.resetHudPositions()));
        this.addRenderableWidget(new VisualsMenuScreen.CustomButton(centerX + 5, btnY, 105, 18, (Component)Component.literal((String)"\u0413\u043e\u0442\u043e\u0432\u043e"), b -> this.onClose()));
    }

    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    }

    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (StorageClusterMod.blurEnabled && this.minecraft != null && this.minecraft.level != null) {
            try {
                guiGraphics.blurBeforeThisStratum();
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        guiGraphics.fill(0, 0, this.width, this.height, -2013265920);
        guiGraphics.drawCenteredString(this.font, "\u00a7b\u041b\u041a\u041c \u2014 \u043f\u0435\u0440\u0435\u0442\u0430\u0449\u0438\u0442\u044c  \u00a78|  \u00a7e\u041a\u043e\u043b\u0451\u0441\u0438\u043a\u043e \u0438\u043b\u0438 \u00ab- / +\u00bb \u2014 \u0440\u0430\u0437\u043c\u0435\u0440  \u00a78|  \u00a77ESC \u2014 \u0441\u043e\u0445\u0440\u0430\u043d\u0438\u0442\u044c", this.width / 2, 12, -1);
        Minecraft mc = Minecraft.getInstance();
        switch (this.dragTarget.ordinal()) {
            case 1: {
                if (this.watermarkBounds == null) break;
                StorageClusterMod.watermarkX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.watermarkBounds.width(), this.width);
                StorageClusterMod.watermarkY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.watermarkBounds.height(), this.height);
                break;
            }
            case 2: {
                if (this.cooldownsBounds == null) break;
                StorageClusterMod.cooldownsX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.cooldownsBounds.width(), this.width);
                StorageClusterMod.cooldownsY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.cooldownsBounds.height(), this.height);
                break;
            }
            case 3: {
                if (this.buffsBounds == null) break;
                StorageClusterMod.buffsX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.buffsBounds.width(), this.width);
                StorageClusterMod.buffsY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.buffsBounds.height(), this.height);
                break;
            }
            case 4: {
                if (this.armorBounds == null) break;
                StorageClusterMod.armorX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.armorBounds.width(), this.width);
                StorageClusterMod.armorY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.armorBounds.height(), this.height);
                break;
            }
            case 5: {
                if (this.teammateArmorBounds == null) break;
                StorageClusterMod.teammateArmorX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.teammateArmorBounds.width(), this.width);
                StorageClusterMod.teammateArmorY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.teammateArmorBounds.height(), this.height);
                break;
            }
            case 6: {
                if (this.eventsBounds == null) break;
                StorageClusterMod.eventsX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.eventsBounds.width(), this.width);
                StorageClusterMod.eventsY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.eventsBounds.height(), this.height);
                break;
            }
            case 7: {
                if (this.pvpCounterBounds == null) break;
                StorageClusterMod.pvpCounterX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.pvpCounterBounds.width(), this.width);
                StorageClusterMod.pvpCounterY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.pvpCounterBounds.height(), this.height);
                break;
            }
            case 8: {
                if (this.hpHudBounds == null) break;
                StorageClusterMod.hpHudX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.hpHudBounds.width(), this.width);
                StorageClusterMod.hpHudY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.hpHudBounds.height(), this.height);
                break;
            }
            case 9: {
                if (this.coordsHudBounds == null) break;
                StorageClusterMod.coordsHudX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.coordsHudBounds.width(), this.width);
                StorageClusterMod.coordsHudY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.coordsHudBounds.height(), this.height);
                break;
            }
            case 10: {
                if (this.targetHudBounds == null) break;
                StorageClusterMod.targetHudX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.targetHudBounds.width(), this.width);
                StorageClusterMod.targetHudY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.targetHudBounds.height(), this.height);
                break;
            }
            case 11: {
                if (this.sessionHudBounds == null) break;
                StorageClusterMod.sessionHudX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.sessionHudBounds.width(), this.width);
                StorageClusterMod.sessionHudY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.sessionHudBounds.height(), this.height);
                break;
            }
            case 12: {
                if (this.comboHudBounds == null) break;
                StorageClusterMod.comboHudX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.comboHudBounds.width(), this.width);
                StorageClusterMod.comboHudY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.comboHudBounds.height(), this.height);
                break;
            }
            case 13: {
                if (this.arrayListBounds == null) break;
                StorageClusterMod.arrayListHudX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.arrayListBounds.width(), this.width);
                StorageClusterMod.arrayListHudY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.arrayListBounds.height(), this.height);
                break;
            }
            case 14: {
                if (this.keystrokesBounds == null) break;
                StorageClusterMod.keystrokesX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.keystrokesBounds.width(), this.width);
                StorageClusterMod.keystrokesY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.keystrokesBounds.height(), this.height);
                break;
            }
            case 15: {
                if (this.scoreboardBounds == null) break;
                StorageClusterMod.scoreboardX = HolyWorldHud.clampX(mouseX - this.dragOffsetX, this.scoreboardBounds.width(), this.width);
                StorageClusterMod.scoreboardY = HolyWorldHud.clampY(mouseY - this.dragOffsetY, this.scoreboardBounds.height(), this.height);
                break;
            }
        }
        boolean hlWatermark = this.isHighlighted(DragTarget.WATERMARK, this.watermarkBounds, mouseX, mouseY);
        boolean hlCooldowns = this.isHighlighted(DragTarget.COOLDOWNS, this.cooldownsBounds, mouseX, mouseY);
        boolean hlBuffs = this.isHighlighted(DragTarget.BUFFS, this.buffsBounds, mouseX, mouseY);
        boolean hlArmor = this.isHighlighted(DragTarget.ARMOR, this.armorBounds, mouseX, mouseY);
        boolean hlTeammate = this.isHighlighted(DragTarget.TEAMMATE_ARMOR, this.teammateArmorBounds, mouseX, mouseY);
        boolean hlEvents = this.isHighlighted(DragTarget.EVENTS, this.eventsBounds, mouseX, mouseY);
        boolean hlCounter = this.isHighlighted(DragTarget.PVP_COUNTER, this.pvpCounterBounds, mouseX, mouseY);
        boolean hlHp = this.isHighlighted(DragTarget.HP_HUD, this.hpHudBounds, mouseX, mouseY);
        boolean hlCoords = this.isHighlighted(DragTarget.COORDS_HUD, this.coordsHudBounds, mouseX, mouseY);
        boolean hlTarget = this.isHighlighted(DragTarget.TARGET_HUD, this.targetHudBounds, mouseX, mouseY);
        boolean hlSession = this.isHighlighted(DragTarget.SESSION_HUD, this.sessionHudBounds, mouseX, mouseY);
        boolean hlCombo = this.isHighlighted(DragTarget.COMBO_HUD, this.comboHudBounds, mouseX, mouseY);
        boolean hlArray = this.isHighlighted(DragTarget.ARRAY_LIST, this.arrayListBounds, mouseX, mouseY);
        boolean hlKeys = this.isHighlighted(DragTarget.KEYSTROKES, this.keystrokesBounds, mouseX, mouseY);
        boolean hlBoard = this.isHighlighted(DragTarget.SCOREBOARD, this.scoreboardBounds, mouseX, mouseY);
        this.watermarkBounds = FeatureControlClient.isActive("watermark", StorageClusterMod.watermarkEnabled) ? HolyWorldHud.renderWatermark(guiGraphics, mc, hlWatermark) : null;
        this.cooldownsBounds = FeatureControlClient.isActive("cooldowns", StorageClusterMod.cooldownsEnabled) ? HolyWorldHud.renderCooldowns(guiGraphics, mc, true, hlCooldowns) : null;
        this.buffsBounds = FeatureControlClient.isActive("buffs", StorageClusterMod.buffsEnabled) ? HolyWorldHud.renderBuffs(guiGraphics, mc, true, hlBuffs) : null;
        this.armorBounds = FeatureControlClient.isActive("armorhud", StorageClusterMod.armorHudEnabled) ? HolyWorldHud.renderArmorHud(guiGraphics, mc, true, hlArmor) : null;
        this.teammateArmorBounds = FeatureControlClient.isActive("teammatearmor", StorageClusterMod.teammateArmorEnabled) ? HolyWorldHud.renderTeammateArmor(guiGraphics, mc, true, hlTeammate) : null;
        this.eventsBounds = FeatureControlClient.isActive("eventshud", StorageClusterMod.eventsHudEnabled) ? HolyWorldHud.renderEventsHud(guiGraphics, mc, true, hlEvents) : null;
        this.pvpCounterBounds = StorageClusterMod.pvpCounterEnabled ? HolyWorldHud.renderPvpCounter(guiGraphics, mc, true, hlCounter) : null;
        this.hpHudBounds = StorageClusterMod.hpHudEnabled ? HolyWorldHud.renderHpHud(guiGraphics, mc, hlHp) : null;
        this.coordsHudBounds = StorageClusterMod.coordsHudEnabled ? HolyWorldHud.renderCoordsHud(guiGraphics, mc, hlCoords) : null;
        this.targetHudBounds = FeatureControlClient.isActive("targethud", StorageClusterMod.targetHudEnabled) ? HolyWorldHud.renderTargetHud(guiGraphics, mc, true, hlTarget) : null;
        this.sessionHudBounds = StorageClusterMod.sessionHudEnabled ? HolyWorldHud.renderSessionHud(guiGraphics, mc, hlSession) : null;
        this.comboHudBounds = StorageClusterMod.comboHudEnabled ? HolyWorldHud.renderComboHud(guiGraphics, mc, true, hlCombo) : null;
        this.arrayListBounds = StorageClusterMod.arrayListHudEnabled ? HolyWorldHud.renderArrayListHud(guiGraphics, mc, true, hlArray) : null;
        this.keystrokesBounds = FeatureControlClient.isActive("keystrokes", StorageClusterMod.keystrokesEnabled) ? HolyWorldHud.renderKeystrokes(guiGraphics, mc, true, hlKeys) : null;
        this.scoreboardBounds = !StorageClusterMod.hideScoreboardEnabled && FeatureControlClient.isActive("scoreboard", StorageClusterMod.scoreboardCustomEnabled) ? HolyWorldHud.renderScoreboardPreview(guiGraphics, mc, hlBoard) : null;
        this.drawScaleBadge(guiGraphics, this.watermarkBounds, StorageClusterMod.watermarkScale, hlWatermark);
        this.drawScaleBadge(guiGraphics, this.cooldownsBounds, StorageClusterMod.cooldownsScale, hlCooldowns);
        this.drawScaleBadge(guiGraphics, this.buffsBounds, StorageClusterMod.buffsScale, hlBuffs);
        this.drawScaleBadge(guiGraphics, this.armorBounds, StorageClusterMod.armorScale, hlArmor);
        this.drawScaleBadge(guiGraphics, this.teammateArmorBounds, StorageClusterMod.teammateArmorScale, hlTeammate);
        this.drawScaleBadge(guiGraphics, this.eventsBounds, StorageClusterMod.eventsScale, hlEvents);
        this.drawScaleBadge(guiGraphics, this.pvpCounterBounds, StorageClusterMod.pvpCounterScale, hlCounter);
        this.drawScaleBadge(guiGraphics, this.hpHudBounds, StorageClusterMod.hpHudScale, hlHp);
        this.drawScaleBadge(guiGraphics, this.coordsHudBounds, StorageClusterMod.coordsHudScale, hlCoords);
        this.drawScaleBadge(guiGraphics, this.targetHudBounds, StorageClusterMod.targetHudScale, hlTarget);
        this.drawScaleBadge(guiGraphics, this.sessionHudBounds, StorageClusterMod.sessionHudScale, hlSession);
        this.drawScaleBadge(guiGraphics, this.comboHudBounds, StorageClusterMod.comboHudScale, hlCombo);
        this.drawScaleBadge(guiGraphics, this.arrayListBounds, StorageClusterMod.arrayListHudScale, hlArray);
        this.drawScaleBadge(guiGraphics, this.keystrokesBounds, StorageClusterMod.keystrokesScale, hlKeys);
        this.drawScaleBadge(guiGraphics, this.scoreboardBounds, StorageClusterMod.scoreboardScale, hlBoard);
        String selectedInfo = String.format("\u00a77\u0412\u044b\u0431\u0440\u0430\u043d: \u00a7b%s \u00a7f(%.2fx)", this.targetLabel(this.selectedTarget), Float.valueOf(this.getScale(this.selectedTarget)));
        guiGraphics.drawCenteredString(this.font, selectedInfo, this.width / 2, this.height - 42, -1);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    private boolean isHighlighted(DragTarget target, HolyWorldHud.WidgetBounds bounds, int mouseX, int mouseY) {
        return this.dragTarget == target || this.selectedTarget == target || bounds != null && bounds.contains(mouseX, mouseY);
    }

    private void drawScaleBadge(GuiGraphics g, HolyWorldHud.WidgetBounds bounds, float scale, boolean show) {
        if (!show || bounds == null) {
            return;
        }
        String txt = String.format("%.2fx", Float.valueOf(scale));
        int badgeW = this.font.width(txt) + 8;
        int bx = bounds.x() + bounds.width() - badgeW;
        int by = Math.max(2, bounds.y() - 13);
        GuiShapeUtils.fillRoundedRect(g, bx, by, badgeW, 11, 3, -871294937);
        GuiShapeUtils.drawRoundedBorder(g, bx, by, badgeW, 11, 3, ThemeManager.accentArgb());
        g.drawString(this.font, txt, bx + 4, by + 2, ThemeManager.accentArgb(), false);
    }

    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        double mouseX = event.x();
        double mouseY = event.y();
        DragTarget hit = this.hitTest(mouseX, mouseY);
        HolyWorldHud.WidgetBounds bounds = this.boundsFor(hit);
        if (hit != DragTarget.NONE && bounds != null) {
            this.beginDrag(hit, bounds, mouseX, mouseY);
            return true;
        }
        return false;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        DragTarget target = this.hitTest(mouseX, mouseY);
        if (target == DragTarget.NONE) {
            target = this.selectedTarget;
        } else {
            this.selectedTarget = target;
        }
        if (target != DragTarget.NONE && verticalAmount != 0.0) {
            float delta = verticalAmount > 0.0 ? 0.05f : -0.05f;
            this.adjustScale(target, delta);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.dragTarget != DragTarget.NONE) {
            this.dragTarget = DragTarget.NONE;
            StorageClusterMod.saveConfig();
        }
        return super.mouseReleased(event);
    }

    public void onClose() {
        StorageClusterMod.saveConfig();
        super.onClose();
    }

    public boolean isPauseScreen() {
        return false;
    }

    private void beginDrag(DragTarget target, HolyWorldHud.WidgetBounds bounds, double mouseX, double mouseY) {
        this.dragTarget = target;
        this.selectedTarget = target;
        this.dragOffsetX = (int)(mouseX - (double)bounds.x());
        this.dragOffsetY = (int)(mouseY - (double)bounds.y());
    }

    private HolyWorldHud.WidgetBounds boundsFor(DragTarget target) {
        return switch (target.ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> this.watermarkBounds;
            case 2 -> this.cooldownsBounds;
            case 3 -> this.buffsBounds;
            case 4 -> this.armorBounds;
            case 5 -> this.teammateArmorBounds;
            case 6 -> this.eventsBounds;
            case 7 -> this.pvpCounterBounds;
            case 8 -> this.hpHudBounds;
            case 9 -> this.coordsHudBounds;
            case 10 -> this.targetHudBounds;
            case 11 -> this.sessionHudBounds;
            case 12 -> this.comboHudBounds;
            case 13 -> this.arrayListBounds;
            case 14 -> this.keystrokesBounds;
            case 15 -> this.scoreboardBounds;
            case 0 -> null;
        };
    }

    private DragTarget hitTest(double mouseX, double mouseY) {
        if (this.scoreboardBounds != null && this.scoreboardBounds.contains(mouseX, mouseY)) {
            return DragTarget.SCOREBOARD;
        }
        if (this.keystrokesBounds != null && this.keystrokesBounds.contains(mouseX, mouseY)) {
            return DragTarget.KEYSTROKES;
        }
        if (this.arrayListBounds != null && this.arrayListBounds.contains(mouseX, mouseY)) {
            return DragTarget.ARRAY_LIST;
        }
        if (this.comboHudBounds != null && this.comboHudBounds.contains(mouseX, mouseY)) {
            return DragTarget.COMBO_HUD;
        }
        if (this.sessionHudBounds != null && this.sessionHudBounds.contains(mouseX, mouseY)) {
            return DragTarget.SESSION_HUD;
        }
        if (this.targetHudBounds != null && this.targetHudBounds.contains(mouseX, mouseY)) {
            return DragTarget.TARGET_HUD;
        }
        if (this.coordsHudBounds != null && this.coordsHudBounds.contains(mouseX, mouseY)) {
            return DragTarget.COORDS_HUD;
        }
        if (this.hpHudBounds != null && this.hpHudBounds.contains(mouseX, mouseY)) {
            return DragTarget.HP_HUD;
        }
        if (this.pvpCounterBounds != null && this.pvpCounterBounds.contains(mouseX, mouseY)) {
            return DragTarget.PVP_COUNTER;
        }
        if (this.eventsBounds != null && this.eventsBounds.contains(mouseX, mouseY)) {
            return DragTarget.EVENTS;
        }
        if (this.teammateArmorBounds != null && this.teammateArmorBounds.contains(mouseX, mouseY)) {
            return DragTarget.TEAMMATE_ARMOR;
        }
        if (this.armorBounds != null && this.armorBounds.contains(mouseX, mouseY)) {
            return DragTarget.ARMOR;
        }
        if (this.buffsBounds != null && this.buffsBounds.contains(mouseX, mouseY)) {
            return DragTarget.BUFFS;
        }
        if (this.cooldownsBounds != null && this.cooldownsBounds.contains(mouseX, mouseY)) {
            return DragTarget.COOLDOWNS;
        }
        if (this.watermarkBounds != null && this.watermarkBounds.contains(mouseX, mouseY)) {
            return DragTarget.WATERMARK;
        }
        return DragTarget.NONE;
    }

    private void adjustScale(DragTarget target, float delta) {
        float updated = Mth.clamp((float)((float)Math.round((this.getScale(target) + delta) * 20.0f) / 20.0f), (float)0.5f, (float)1.75f);
        switch (target.ordinal()) {
            case 1: {
                StorageClusterMod.watermarkScale = updated;
                break;
            }
            case 2: {
                StorageClusterMod.cooldownsScale = updated;
                break;
            }
            case 3: {
                StorageClusterMod.buffsScale = updated;
                break;
            }
            case 4: {
                StorageClusterMod.armorScale = updated;
                break;
            }
            case 5: {
                StorageClusterMod.teammateArmorScale = updated;
                break;
            }
            case 6: {
                StorageClusterMod.eventsScale = updated;
                break;
            }
            case 7: {
                StorageClusterMod.pvpCounterScale = updated;
                break;
            }
            case 8: {
                StorageClusterMod.hpHudScale = updated;
                break;
            }
            case 9: {
                StorageClusterMod.coordsHudScale = updated;
                break;
            }
            case 10: {
                StorageClusterMod.targetHudScale = updated;
                break;
            }
            case 11: {
                StorageClusterMod.sessionHudScale = updated;
                break;
            }
            case 12: {
                StorageClusterMod.comboHudScale = updated;
                break;
            }
            case 13: {
                StorageClusterMod.arrayListHudScale = updated;
                break;
            }
            case 14: {
                StorageClusterMod.keystrokesScale = updated;
                break;
            }
            case 15: {
                StorageClusterMod.scoreboardScale = updated;
                break;
            }
        }
        StorageClusterMod.saveConfig();
    }

    private float getScale(DragTarget target) {
        return switch (target.ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> StorageClusterMod.watermarkScale;
            case 2 -> StorageClusterMod.cooldownsScale;
            case 3 -> StorageClusterMod.buffsScale;
            case 4 -> StorageClusterMod.armorScale;
            case 5 -> StorageClusterMod.teammateArmorScale;
            case 6 -> StorageClusterMod.eventsScale;
            case 7 -> StorageClusterMod.pvpCounterScale;
            case 8 -> StorageClusterMod.hpHudScale;
            case 9 -> StorageClusterMod.coordsHudScale;
            case 10 -> StorageClusterMod.targetHudScale;
            case 11 -> StorageClusterMod.sessionHudScale;
            case 12 -> StorageClusterMod.comboHudScale;
            case 13 -> StorageClusterMod.arrayListHudScale;
            case 14 -> StorageClusterMod.keystrokesScale;
            case 15 -> StorageClusterMod.scoreboardScale;
            case 0 -> 1.0f;
        };
    }

    private String targetLabel(DragTarget target) {
        return switch (target.ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> "\u0421\u0442\u0430\u0442\u0443\u0441-\u0447\u0438\u043f";
            case 2 -> "Cooldowns";
            case 3 -> "\u0411\u0430\u0444\u044b";
            case 4 -> "\u0411\u0440\u043e\u043d\u044f";
            case 5 -> "\u0422\u0438\u043c\u0435\u0439\u0442";
            case 6 -> "\u0418\u0432\u0435\u043d\u0442\u044b / \u0428\u0430\u0445\u0442\u044b";
            case 7 -> "\u0420\u0435\u0441\u0443\u0440\u0441\u044b PvP";
            case 8 -> "\u041c\u043e\u0451 \u0425\u041f";
            case 9 -> "\u041a\u043e\u043e\u0440\u0434\u0438\u043d\u0430\u0442\u044b";
            case 10 -> "\u0426\u0435\u043b\u044c \u043d\u0430 \u043f\u0440\u0438\u0446\u0435\u043b\u0435";
            case 11 -> "\u0427\u0430\u0441\u044b \u0438 \u0421\u0435\u0441\u0441\u0438\u044f";
            case 12 -> "\u041a\u043e\u043c\u0431\u043e / \u0422\u043e\u0442\u0435\u043c\u044b";
            case 13 -> "\u0421\u043f\u0438\u0441\u043e\u043a \u043c\u043e\u0434\u0443\u043b\u0435\u0439";
            case 14 -> "\u041a\u043b\u0430\u0432\u0438\u0448\u0438";
            case 15 -> "\u0411\u043e\u0430\u0440\u0434 (Scoreboard)";
            case 0 -> "-";
        };
    }

    private static enum DragTarget {
        NONE,
        WATERMARK,
        COOLDOWNS,
        BUFFS,
        ARMOR,
        TEAMMATE_ARMOR,
        EVENTS,
        PVP_COUNTER,
        HP_HUD,
        COORDS_HUD,
        TARGET_HUD,
        SESSION_HUD,
        COMBO_HUD,
        ARRAY_LIST,
        KEYSTROKES,
        SCOREBOARD;

    }
}

