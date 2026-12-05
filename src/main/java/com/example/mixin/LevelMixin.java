/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.level.Level
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.example.mixin;

import com.example.StorageClusterMod;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Level.class})
public abstract class LevelMixin {
    @Shadow
    public abstract boolean isClientSide();

    @Inject(method={"getRainLevel"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$customRainLevel(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (!this.isClientSide() || StorageClusterMod.customWeatherMode == 0) {
            return;
        }
        cir.setReturnValue(Float.valueOf(StorageClusterMod.customWeatherMode == 1 ? 0.0f : 1.0f));
    }

    @Inject(method={"getThunderLevel"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$customThunderLevel(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (!this.isClientSide() || StorageClusterMod.customWeatherMode == 0) {
            return;
        }
        cir.setReturnValue(Float.valueOf(StorageClusterMod.customWeatherMode == 3 ? 1.0f : 0.0f));
    }

    @Inject(method={"getDayTime"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$customDayTime(CallbackInfoReturnable<Long> cir) {
        if (!this.isClientSide() || StorageClusterMod.customTimeMode == 0) {
            return;
        }
        long time = switch (StorageClusterMod.customTimeMode) {
            case 1 -> 6000L;
            case 2 -> 12800L;
            case 3 -> 18000L;
            case 4 -> 23200L;
            case 5 -> StorageClusterMod.customTimeTicks;
            default -> 0L;
        };
        cir.setReturnValue(time);
    }
}

