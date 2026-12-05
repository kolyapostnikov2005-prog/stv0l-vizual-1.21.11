/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
 *  net.minecraft.world.inventory.Slot
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.example.mixin;

import com.example.AuctionHelper;
import com.example.EventTracker;
import com.example.StorageClusterMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={AbstractContainerScreen.class})
public abstract class AbstractContainerScreenMixin {
    @Shadow
    protected Slot hoveredSlot;

    @Inject(method={"renderContents"}, at={@At(value="HEAD")})
    private void im_stv0l$beforeContainerContents(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (StorageClusterMod.blurEnabled && mc.level != null && mc.options.getMenuBackgroundBlurriness() < 1) {
            try {
                guiGraphics.blurBeforeThisStratum();
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        AbstractContainerScreen screen = (AbstractContainerScreen<?>)(Object)this;
        AuctionHelper.analyzeScreen(screen);
        EventTracker.scanContainerScreen(screen);
    }

    @Inject(method={"renderSlot"}, at={@At(value="HEAD")})
    private void im_stv0l$highlightBestAuctionSlotBack(GuiGraphics guiGraphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        AuctionHelper.renderSlotBack(guiGraphics, slot);
    }

    @Inject(method={"renderSlot"}, at={@At(value="RETURN")})
    private void im_stv0l$highlightBestAuctionSlotFront(GuiGraphics guiGraphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        AuctionHelper.renderSlotFront(guiGraphics, slot);
    }

    @Inject(method={"renderContents"}, at={@At(value="RETURN")})
    private void im_stv0l$renderAuctionOverlay(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        AuctionHelper.renderInfoOverlay(guiGraphics, (AbstractContainerScreen<?>)(Object)this, this.hoveredSlot);
    }
}

