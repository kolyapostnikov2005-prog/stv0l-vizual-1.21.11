/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  net.minecraft.client.Camera
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.fog.FogRenderer
 *  net.minecraft.client.renderer.fog.FogRenderer$FogMode
 *  net.minecraft.world.effect.MobEffects
 *  org.joml.Vector4f
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.example.mixin;

import com.example.StorageClusterMod;
import com.example.ThemeManager;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.effect.MobEffects;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={FogRenderer.class})
public abstract class FogRendererMixin {
    @Shadow
    @Final
    public static int FOG_UBO_SIZE;
    @Shadow
    @Final
    private GpuBuffer emptyBuffer;

    @Unique
    private static boolean im_stv0l$hasBlindnessEffect() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && (mc.player.hasEffect(MobEffects.BLINDNESS) || mc.player.hasEffect(MobEffects.DARKNESS));
    }

    @Inject(method={"getBuffer"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$disableWorldFog(FogRenderer.FogMode mode, CallbackInfoReturnable<GpuBufferSlice> cir) {
        if (StorageClusterMod.customFogMode != 1 && !StorageClusterMod.noFogEnabled || this.emptyBuffer == null) {
            return;
        }
        if (FogRendererMixin.im_stv0l$hasBlindnessEffect()) {
            return;
        }
        cir.setReturnValue(this.emptyBuffer.slice(0L, (long)FOG_UBO_SIZE));
    }

    @Inject(method={"computeFogColor"}, at={@At(value="RETURN")}, cancellable=true)
    private void im_stv0l$tintThemeFog(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenAmount, CallbackInfoReturnable<Vector4f> cir) {
        if (StorageClusterMod.customFogMode < 2 || FogRendererMixin.im_stv0l$hasBlindnessEffect()) {
            return;
        }
        Vector4f orig = (Vector4f)cir.getReturnValue();
        int c = StorageClusterMod.customFogMode == 3 ? ThemeManager.primaryArgb() : ThemeManager.accentArgb();
        float r = (float)ThemeManager.red(c) / 255.0f;
        float g = (float)ThemeManager.green(c) / 255.0f;
        float b = (float)ThemeManager.blue(c) / 255.0f;
        float blend = StorageClusterMod.customFogMode == 2 ? 0.52f : 0.35f;
        cir.setReturnValue(new Vector4f(orig.x + (r - orig.x) * blend, orig.y + (g - orig.y) * blend, orig.z + (b - orig.z) * blend, orig.w));
    }

    @ModifyVariable(method={"updateBuffer"}, at={@At(value="HEAD")}, ordinal=1, argsOnly=true)
    private float im_stv0l$scaleEnvEnd(float envEnd) {
        if (StorageClusterMod.customFogMode < 2 || FogRendererMixin.im_stv0l$hasBlindnessEffect()) {
            return envEnd;
        }
        float mul = StorageClusterMod.customFogMode == 3 ? StorageClusterMod.fogDistanceScale * 1.45f : StorageClusterMod.fogDistanceScale;
        return envEnd * mul;
    }

    @ModifyVariable(method={"updateBuffer"}, at={@At(value="HEAD")}, ordinal=3, argsOnly=true)
    private float im_stv0l$scaleRdEnd(float rdEnd) {
        if (StorageClusterMod.customFogMode < 2 || FogRendererMixin.im_stv0l$hasBlindnessEffect()) {
            return rdEnd;
        }
        float mul = StorageClusterMod.customFogMode == 3 ? StorageClusterMod.fogDistanceScale * 1.45f : StorageClusterMod.fogDistanceScale;
        return rdEnd * mul;
    }
}

