/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.DeltaTracker
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Gui
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.util.Mth
 *  net.minecraft.world.scores.Objective
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.example.mixin;

import com.example.CrosshairRenderer;
import com.example.FeatureControlClient;
import com.example.GuiShapeUtils;
import com.example.HolyWorldHud;
import com.example.StorageClusterMod;
import com.example.ThemeManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Gui.class})
public abstract class GuiMixin {
    @Shadow
    @Final
    private Minecraft minecraft;
    @Unique
    private float im_stv0l$smoothSlotX = -1.0f;
    @Unique
    private boolean im_stv0l$scoreboardTransformed = false;

    @Inject(method={"renderEffects"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$hideVanillaEffects(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (StorageClusterMod.hideVanillaEffectsEnabled) {
            ci.cancel();
        }
    }

    @Inject(method={"displayScoreboardSidebar"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$transformScoreboardHead(GuiGraphics guiGraphics, Objective objective, CallbackInfo ci) {
        if (StorageClusterMod.hideScoreboardEnabled) {
            ci.cancel();
            return;
        }
        this.im_stv0l$scoreboardTransformed = false;
        if (FeatureControlClient.isActive("scoreboard", StorageClusterMod.scoreboardCustomEnabled)
                && (StorageClusterMod.scoreboardX >= 0 || StorageClusterMod.scoreboardY >= 0 || Math.abs(StorageClusterMod.scoreboardScale - 1.0f) > 0.005f)) {
            HolyWorldHud.WidgetBounds vanilla = HolyWorldHud.computeScoreboardVanillaBounds(this.minecraft, guiGraphics, objective);
            HolyWorldHud.WidgetBounds target = HolyWorldHud.resolveScoreboardBounds(guiGraphics, vanilla);
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate((float)target.x(), (float)target.y());
            guiGraphics.pose().scale(StorageClusterMod.scoreboardScale);
            guiGraphics.pose().translate((float)(-vanilla.x()), (float)(-vanilla.y()));
            this.im_stv0l$scoreboardTransformed = true;
        }
    }

    @Inject(method={"displayScoreboardSidebar"}, at={@At(value="RETURN")})
    private void im_stv0l$transformScoreboardReturn(GuiGraphics guiGraphics, Objective objective, CallbackInfo ci) {
        if (this.im_stv0l$scoreboardTransformed) {
            guiGraphics.pose().popMatrix();
            this.im_stv0l$scoreboardTransformed = false;
        }
    }

    @Inject(method={"renderCrosshair"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$renderCustomCrosshair(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (!FeatureControlClient.isActive("customcrosshair", StorageClusterMod.customCrosshairEnabled) || this.minecraft == null || this.minecraft.player == null) {
            return;
        }
        if (this.minecraft.options.hideGui || !this.minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }
        if (this.minecraft.player.isSpectator()) {
            return;
        }
        int cx = guiGraphics.guiWidth() / 2;
        int cy = guiGraphics.guiHeight() / 2;
        float charge = this.minecraft.player.getAttackStrengthScale(0.0f);
        boolean moving = this.minecraft.player.getDeltaMovement().horizontalDistanceSqr() > 0.002;
        CrosshairRenderer.draw(guiGraphics, cx, cy, charge, moving, false);
        ci.cancel();
    }

    @Inject(method={"renderItemHotbar"}, at={@At(value="RETURN")})
    private void im_stv0l$renderHotbarGlow(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (!StorageClusterMod.customHotbarEnabled || this.minecraft == null || this.minecraft.player == null) {
            return;
        }
        if (this.minecraft.options.hideGui) {
            return;
        }
        int cx = guiGraphics.guiWidth() / 2;
        int left = cx - 91;
        int top = guiGraphics.guiHeight() - 22;
        int width = 182;
        int height = 22;
        int style = StorageClusterMod.hotbarStyle;
        if (style == 1) {
            GuiShapeUtils.drawRoundedBorder(guiGraphics, left - 1, top - 1, width + 2, height + 2, 4, ThemeManager.withAlpha(ThemeManager.accentArgb(), 95));
            GuiShapeUtils.drawRoundedBorder(guiGraphics, left, top, width, height, 3, ThemeManager.accentArgb());
        } else if (style == 2) {
            guiGraphics.fill(left, top, left + width, top + 1, ThemeManager.accentArgb());
        } else {
            GuiShapeUtils.drawRoundedBorder(guiGraphics, left, top, width, height, 3, ThemeManager.withAlpha(ThemeManager.primaryArgb(), 170));
            GuiShapeUtils.fillRoundedTopAccent(guiGraphics, left, top, width, 3, ThemeManager.accentArgb());
        }
        int selected = this.minecraft.player.getInventory().getSelectedSlot();
        if (selected >= 0 && selected < 9) {
            float targetX = (float)(left + 1) + (float)selected * 20.0f;
            this.im_stv0l$smoothSlotX = !StorageClusterMod.smoothHotbarEnabled || this.im_stv0l$smoothSlotX < 0.0f || Math.abs(targetX - this.im_stv0l$smoothSlotX) > 190.0f ? targetX : Mth.lerp((float)0.28f, (float)this.im_stv0l$smoothSlotX, (float)targetX);
            int sx = Math.round(this.im_stv0l$smoothSlotX);
            GuiShapeUtils.drawRoundedBorder(guiGraphics, sx, top, 20, height, 2, ThemeManager.accentArgb());
            guiGraphics.fill(sx + 3, top + height - 2, sx + 17, top + height - 1, ThemeManager.accentArgb());
        }
    }
}

