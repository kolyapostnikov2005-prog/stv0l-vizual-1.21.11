package com.example.mixin;

import com.example.StorageClusterMod;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin {
    @Inject(method = {"save", "load"}, at = @At("HEAD"))
    private void im_stv0l$beginOptionsIo(CallbackInfo ci) {
        StorageClusterMod.optionsIoDepth.set(StorageClusterMod.optionsIoDepth.get() + 1);
    }

    @Inject(method = {"save", "load"}, at = @At("RETURN"))
    private void im_stv0l$endOptionsIo(CallbackInfo ci) {
        int next = StorageClusterMod.optionsIoDepth.get() - 1;
        if (next <= 0) {
            StorageClusterMod.optionsIoDepth.remove();
        } else {
            StorageClusterMod.optionsIoDepth.set(next);
        }
    }
}
