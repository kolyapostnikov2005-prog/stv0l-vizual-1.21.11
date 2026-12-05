/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.FramerateLimitTracker
 *  net.minecraft.client.Minecraft
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.example.mixin;

import com.example.StorageClusterMod;
import com.mojang.blaze3d.platform.FramerateLimitTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={FramerateLimitTracker.class})
public abstract class FramerateLimitTrackerMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method={"getFramerateLimit"}, at={@At(value="RETURN")}, cancellable=true)
    private void im_stv0l$limitUnfocusedFps(CallbackInfoReturnable<Integer> cir) {
        if (!StorageClusterMod.unfocusedFpsLimitEnabled || this.minecraft == null) {
            return;
        }
        if (!this.minecraft.isWindowActive() && (Integer)cir.getReturnValue() > 15) {
            cir.setReturnValue(15);
        }
    }
}

