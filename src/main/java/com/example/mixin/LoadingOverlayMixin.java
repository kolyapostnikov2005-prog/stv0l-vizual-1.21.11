package com.example.mixin;

import com.example.StorageClusterMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {
    @Shadow
    private long fadeOutStart;

    @Inject(method = "isReadyToFadeOut", at = @At("HEAD"), cancellable = true)
    private void im_stv0l$skipSplashDelay(CallbackInfoReturnable<Boolean> cir) {
        if (StorageClusterMod.fastStartupEnabled) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void im_stv0l$fastSplashFade(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!StorageClusterMod.fastStartupEnabled) {
            return;
        }
        if (this.fadeOutStart > -1L) {
            long now = Util.getMillis();
            if (now - this.fadeOutStart < 2500L) {
                this.fadeOutStart = now - 2500L;
            }
        }
    }
}
