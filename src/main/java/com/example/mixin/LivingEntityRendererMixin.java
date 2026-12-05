/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.EntityModel
 *  net.minecraft.client.model.HumanoidModel
 *  net.minecraft.client.renderer.SubmitNodeCollector
 *  net.minecraft.client.renderer.entity.LivingEntityRenderer
 *  net.minecraft.client.renderer.entity.player.AvatarRenderer
 *  net.minecraft.client.renderer.entity.state.AvatarRenderState
 *  net.minecraft.client.renderer.entity.state.LivingEntityRenderState
 *  net.minecraft.client.renderer.rendertype.RenderTypes
 *  net.minecraft.client.renderer.state.CameraRenderState
 *  net.minecraft.util.ARGB
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionfc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.example.mixin;

import com.example.FeatureControlClient;
import com.example.StorageClusterMod;
import com.example.TeammateTracker;
import com.example.ThemeManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.util.ARGB;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={LivingEntityRenderer.class})
public abstract class LivingEntityRendererMixin<S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
    @Shadow
    protected M model;

    @Inject(method={"getModelTint"}, at={@At(value="RETURN")}, cancellable=true)
    private void im_stv0l$customHitTint(S state, CallbackInfoReturnable<Integer> cir) {
        if (!StorageClusterMod.customHitColorEnabled || state == null) {
            return;
        }
        if (((LivingEntityRenderState)state).hasRedOverlay && !((LivingEntityRenderState)state).isInvisibleToPlayer) {
            int base = (Integer)cir.getReturnValue();
            int hitTint = ThemeManager.lerpArgb(base, ThemeManager.accentArgb(), StorageClusterMod.hitColorIntensity);
            cir.setReturnValue(ARGB.multiply((int)base, (int)hitTint));
        }
    }

    @Inject(method={"submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V"}, at={@At(value="INVOKE", target="Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V")})
    private void im_stv0l$renderChinaHat(S state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState, CallbackInfo ci) {
        boolean isTeammate;
        if (!FeatureControlClient.isActive("chinahat", StorageClusterMod.chinaHatEnabled)) {
            return;
        }
        if (!((Object)this instanceof AvatarRenderer) || !(state instanceof AvatarRenderState)) {
            return;
        }
        AvatarRenderState avatarState = (AvatarRenderState)state;
        if (avatarState.isInvisibleToPlayer || avatarState.isSpectator) {
            return;
        }
        M m = this.model;
        if (!(m instanceof HumanoidModel)) {
            return;
        }
        HumanoidModel humanoidModel = (HumanoidModel)m;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        boolean isSelf = avatarState.id == mc.player.getId();
        boolean bl = isTeammate = StorageClusterMod.chinaHatTeammates && TeammateTracker.isTeammateId(avatarState.id);
        if (!isSelf && !isTeammate) {
            return;
        }
        poseStack.pushPose();
        humanoidModel.head.translateAndRotate(poseStack);
        if (StorageClusterMod.chinaHatRotate) {
            float spin = (float)(System.currentTimeMillis() % 6000L) / 6000.0f * 360.0f;
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(spin));
        }
        float radius = StorageClusterMod.chinaHatRadius;
        float baseY = -0.55f;
        float tipY = -0.55f - StorageClusterMod.chinaHatHeight;
        int segments = 32;
        int tipColor = ThemeManager.accentArgb();
        int rimColor = ThemeManager.primaryArgb();
        int rTip = ThemeManager.red(tipColor);
        int gTip = ThemeManager.green(tipColor);
        int bTip = ThemeManager.blue(tipColor);
        int rRim = ThemeManager.red(rimColor);
        int gRim = ThemeManager.green(rimColor);
        int bRim = ThemeManager.blue(rimColor);
        int aTip = Math.round(235.0f * StorageClusterMod.chinaHatAlpha);
        int aRim = Math.round(175.0f * StorageClusterMod.chinaHatAlpha);
        collector.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (int i = 0; i < 32; ++i) {
                double a1 = Math.PI * 2 * (double)i / 32.0;
                double a2 = Math.PI * 2 * (double)(i + 1) / 32.0;
                float x1 = (float)(Math.cos(a1) * (double)radius);
                float z1 = (float)(Math.sin(a1) * (double)radius);
                float x2 = (float)(Math.cos(a2) * (double)radius);
                float z2 = (float)(Math.sin(a2) * (double)radius);
                vc.addVertex((Matrix4fc)mat, 0.0f, tipY, 0.0f).setColor(rTip, gTip, bTip, aTip);
                vc.addVertex((Matrix4fc)mat, 0.0f, tipY, 0.0f).setColor(rTip, gTip, bTip, aTip);
                vc.addVertex((Matrix4fc)mat, x2, -0.55f, z2).setColor(rRim, gRim, bRim, aRim);
                vc.addVertex((Matrix4fc)mat, x1, -0.55f, z1).setColor(rRim, gRim, bRim, aRim);
            }
        });
        poseStack.popPose();
    }
}

