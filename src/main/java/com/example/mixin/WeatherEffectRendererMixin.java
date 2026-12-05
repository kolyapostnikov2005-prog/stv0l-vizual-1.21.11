/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Camera
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.WeatherEffectRenderer
 *  net.minecraft.client.renderer.state.WeatherRenderState
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ParticleStatus
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.biome.Biome$Precipitation
 *  net.minecraft.world.phys.Vec3
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.example.mixin;

import com.example.StorageClusterMod;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.state.WeatherRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={WeatherEffectRenderer.class})
public abstract class WeatherEffectRendererMixin {
    @Inject(method={"render"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$skipWeatherRender(MultiBufferSource bufferSource, Vec3 cameraPos, WeatherRenderState state, CallbackInfo ci) {
        if (StorageClusterMod.hideWeatherEnabled || StorageClusterMod.customWeatherMode == 1) {
            ci.cancel();
        }
    }

    @Inject(method={"tickRainParticles"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$skipRainParticles(ClientLevel level, Camera camera, int ticks, ParticleStatus status, int radius, CallbackInfo ci) {
        if (StorageClusterMod.hideWeatherEnabled || StorageClusterMod.customWeatherMode == 1 || StorageClusterMod.customWeatherMode == 4) {
            ci.cancel();
        }
    }

    @Inject(method={"getPrecipitationAt"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$customPrecipitation(Level level, BlockPos pos, CallbackInfoReturnable<Biome.Precipitation> cir) {
        if (StorageClusterMod.customWeatherMode == 4) {
            cir.setReturnValue(Biome.Precipitation.SNOW);
        } else if (StorageClusterMod.customWeatherMode == 2 || StorageClusterMod.customWeatherMode == 3) {
            cir.setReturnValue(Biome.Precipitation.RAIN);
        }
    }
}

