/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Camera
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.SkyRenderer
 *  net.minecraft.client.renderer.state.SkyRenderState
 *  net.minecraft.world.level.dimension.DimensionType$Skybox
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.example.mixin;

import com.example.StorageClusterMod;
import com.example.ThemeManager;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.SkyRenderState;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={SkyRenderer.class})
public abstract class SkyRendererMixin {
    @Inject(method={"extractRenderState"}, at={@At(value="RETURN")})
    private void im_stv0l$customizeSky(ClientLevel level, float partialTick, Camera camera, SkyRenderState state, CallbackInfo ci) {
        if (state == null || state.skybox != DimensionType.Skybox.OVERWORLD) {
            return;
        }
        if (StorageClusterMod.brightStarsEnabled) {
            state.starBrightness = Math.max(state.starBrightness, StorageClusterMod.customSkyEnabled ? 0.9f : 0.7f);
        }
        if (!StorageClusterMod.customSkyEnabled) {
            return;
        }
        switch (StorageClusterMod.customSkyMode) {
            case 1: {
                state.skyColor = -15069123;
                state.sunriseAndSunsetColor = ThemeManager.withAlpha(-1292135, 190);
                break;
            }
            case 2: {
                state.skyColor = -15975586;
                state.sunriseAndSunsetColor = ThemeManager.withAlpha(-9967367, 150);
                break;
            }
            default: {
                state.skyColor = -16180422;
                state.sunriseAndSunsetColor = ThemeManager.withAlpha(ThemeManager.accentArgb(), 145);
            }
        }
    }
}

