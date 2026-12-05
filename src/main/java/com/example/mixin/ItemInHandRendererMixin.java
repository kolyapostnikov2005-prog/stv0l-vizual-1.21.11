/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.player.AbstractClientPlayer
 *  net.minecraft.client.renderer.ItemInHandRenderer
 *  net.minecraft.client.renderer.SubmitNodeCollector
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.HumanoidArm
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  org.joml.Quaternionfc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.example.mixin;

import com.example.FeatureControlClient;
import com.example.StorageClusterMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ItemInHandRenderer.class})
public abstract class ItemInHandRendererMixin {
    @ModifyVariable(method={"renderArmWithItem"}, at={@At(value="HEAD")}, ordinal=3, argsOnly=true)
    private float im_stv0l$disableEquipDip(float equipProgress) {
        return StorageClusterMod.noEquipAnimEnabled ? 0.0f : equipProgress;
    }

    @Inject(method={"renderArmWithItem"}, at={@At(value="INVOKE", target="Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift=At.Shift.AFTER)})
    private void im_stv0l$applyViewModel(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float swingProgress, ItemStack stack, float equipProgress, PoseStack poseStack, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        float side;
        if (FeatureControlClient.isActive("lowfire", StorageClusterMod.lowShieldEnabled) && hand == InteractionHand.OFF_HAND && stack.is(Items.SHIELD) && !player.isUsingItem()) {
            poseStack.translate(0.0f, StorageClusterMod.lowShieldOffset, 0.0f);
        }
        if (!FeatureControlClient.isActive("viewmodel", StorageClusterMod.viewModelEnabled)) {
            return;
        }
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float f = side = arm == HumanoidArm.RIGHT ? 1.0f : -1.0f;
        if (hand == InteractionHand.MAIN_HAND) {
            float scale;
            poseStack.translate(StorageClusterMod.handX * side, StorageClusterMod.handY, StorageClusterMod.handZ);
            if (StorageClusterMod.handRotX != 0.0f) {
                poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(StorageClusterMod.handRotX));
            }
            if (StorageClusterMod.handRotY != 0.0f) {
                poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(StorageClusterMod.handRotY * side));
            }
            if (StorageClusterMod.handRotZ != 0.0f) {
                poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(StorageClusterMod.handRotZ * side));
            }
            if ((scale = StorageClusterMod.handScale) != 1.0f) {
                poseStack.scale(scale, scale, scale);
            }
        } else {
            poseStack.translate(StorageClusterMod.offHandX * side, StorageClusterMod.offHandY, StorageClusterMod.offHandZ);
            float scale = StorageClusterMod.offHandScale;
            if (scale != 1.0f) {
                poseStack.scale(scale, scale, scale);
            }
        }
    }

    @Inject(method={"applyItemArmAttackTransform"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$customSwingAnimation(PoseStack poseStack, HumanoidArm arm, float swingProgress, CallbackInfo ci) {
        int style = StorageClusterMod.swingStyle;
        if (style == 0 && Math.abs(StorageClusterMod.swingSpeed - 1.0f) < 0.02f) {
            return;
        }
        float p = Mth.clamp((float)(swingProgress * StorageClusterMod.swingSpeed), (float)0.0f, (float)1.0f);
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        float sin1 = Mth.sin((double)(p * p * (float)Math.PI));
        float sin2 = Mth.sin((double)(Mth.sqrt((float)p) * (float)Math.PI));
        if (style == 0) {
            poseStack.translate((float)side * -0.4f * sin2, 0.2f * Mth.sin((double)(Mth.sqrt((float)p) * ((float)Math.PI * 2))), -0.2f * Mth.sin((double)(p * (float)Math.PI)));
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)side * (45.0f + sin1 * -20.0f)));
            poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees((float)side * sin2 * -20.0f));
            poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(sin2 * -80.0f));
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)side * -45.0f));
            ci.cancel();
        } else if (style == 1) {
            poseStack.translate((float)side * 0.04f * sin2, -0.06f * sin2, -0.1f * sin2);
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)side * (45.0f + sin1 * -18.0f)));
            poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees((float)side * sin2 * -14.0f));
            poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(sin2 * -65.0f));
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)side * -45.0f));
            ci.cancel();
        } else if (style == 2) {
            poseStack.translate((float)side * -0.05f * sin2, -0.1f * sin2, -0.16f * sin2);
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)side * (55.0f + sin2 * -25.0f)));
            poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees((float)side * sin2 * -35.0f));
            poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(sin2 * -95.0f));
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)side * -35.0f));
            ci.cancel();
        } else if (style == 3) {
            poseStack.translate(0.0f, 0.04f * sin2, -0.08f * sin2);
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)side * (35.0f + p * 360.0f)));
            poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(-25.0f * sin2));
            ci.cancel();
        } else if (style == 4) {
            poseStack.translate((float)side * -0.08f * sin2, 0.02f * sin2, -0.12f * sin2);
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)side * (72.0f * sin2)));
            poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees((float)side * -55.0f * sin2));
            poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(-45.0f * sin2));
            ci.cancel();
        } else if (style == 5) {
            poseStack.translate(0.0f, 0.06f * sin2, -0.14f * sin2);
            poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(-360.0f * p));
            poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees((float)side * -18.0f * sin2));
            ci.cancel();
        } else if (style == 6) {
            poseStack.translate((float)side * 0.02f * sin2, -0.03f * sin2, -0.1f * sin2);
            poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees((float)side * (p * 360.0f)));
            poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(-55.0f * sin2));
            ci.cancel();
        }
    }
}

