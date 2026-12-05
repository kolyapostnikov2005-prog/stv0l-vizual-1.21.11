/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.renderer.SubmitNodeCollector
 *  net.minecraft.client.renderer.blockentity.AbstractSignRenderer
 *  net.minecraft.client.renderer.blockentity.state.SignRenderState
 *  net.minecraft.client.renderer.state.CameraRenderState
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.example.mixin;

import com.example.StorageClusterMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={AbstractSignRenderer.class})
public abstract class AbstractSignRendererMixin {
    @Inject(method={"submit(Lnet/minecraft/client/renderer/blockentity/state/SignRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$cullDistantSigns(SignRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState, CallbackInfo ci) {
        double dz;
        double dy;
        if (!StorageClusterMod.hideDistantSignsEnabled || state == null || state.blockPos == null || cameraState == null || cameraState.pos == null) {
            return;
        }
        double dx = cameraState.pos.x - ((double)state.blockPos.getX() + 0.5);
        if (dx * dx + (dy = cameraState.pos.y - ((double)state.blockPos.getY() + 0.5)) * dy + (dz = cameraState.pos.z - ((double)state.blockPos.getZ() + 0.5)) * dz > 196.0) {
            ci.cancel();
        }
    }
}

