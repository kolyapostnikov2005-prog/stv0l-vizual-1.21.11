/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.Camera
 *  net.minecraft.client.renderer.GameRenderer
 *  net.minecraft.util.Mth
 *  org.joml.Matrix4f
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.example.mixin;

import com.example.FeatureControlClient;
import com.example.StorageClusterMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={GameRenderer.class})
public abstract class GameRendererMixin {
    @Unique
    private float im_stv0l$zoomFactor = 1.0f;

    @Inject(method={"bobHurt"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$cancelHurtCam(PoseStack poseStack, float partialTick, CallbackInfo ci) {
        if (FeatureControlClient.isActive("nohurtcam", StorageClusterMod.noHurtCamEnabled)) {
            ci.cancel();
        }
    }

    @Inject(method={"bobView"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$cancelViewBobbing(PoseStack poseStack, float partialTick, CallbackInfo ci) {
        if (!StorageClusterMod.viewBobbingEnabled) {
            ci.cancel();
        }
    }

    @Inject(method={"getFov"}, at={@At(value="RETURN")}, cancellable=true)
    private void im_stv0l$applySmoothZoom(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
        if (!useFovSetting) {
            return;
        }
        float target = FeatureControlClient.isActive("zoom", StorageClusterMod.zoomEnabled) && StorageClusterMod.zoomHolding ? StorageClusterMod.zoomFovFactor : 1.0f;
        this.im_stv0l$zoomFactor = Mth.lerp((float)StorageClusterMod.zoomSmoothness, (float)this.im_stv0l$zoomFactor, (float)target);
        if (Math.abs(this.im_stv0l$zoomFactor - 1.0f) > 0.002f) {
            cir.setReturnValue(Float.valueOf(((Float)cir.getReturnValue()).floatValue() * this.im_stv0l$zoomFactor));
        } else {
            this.im_stv0l$zoomFactor = 1.0f;
        }
    }

    @Inject(method={"getProjectionMatrix"}, at={@At(value="RETURN")})
    private void im_stv0l$applyAspectRatio(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (!FeatureControlClient.isActive("aspectratio", StorageClusterMod.aspectRatioEnabled)) {
            return;
        }
        Matrix4f mat = (Matrix4f)cir.getReturnValue();
        if (mat != null) {
            mat.m00(mat.m00() / Math.max(0.55f, StorageClusterMod.aspectRatioValue));
        }
    }

    @Inject(method={"getProjectionMatrixForCulling"}, at={@At(value="RETURN")})
    private void im_stv0l$widenCullingForAspectRatio(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (!FeatureControlClient.isActive("aspectratio", StorageClusterMod.aspectRatioEnabled) || StorageClusterMod.aspectRatioValue <= 1.0f) {
            return;
        }
        Matrix4f mat = (Matrix4f)cir.getReturnValue();
        if (mat != null) {
            mat.m00(mat.m00() / StorageClusterMod.aspectRatioValue);
        }
    }
}

