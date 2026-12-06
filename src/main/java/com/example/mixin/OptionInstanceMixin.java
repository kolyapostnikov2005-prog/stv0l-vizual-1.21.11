/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.OptionInstance
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.example.mixin;

import com.example.FeatureControlClient;
import com.example.StorageClusterMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={OptionInstance.class})
public abstract class OptionInstanceMixin<T> {
    @Inject(method={"get"}, at={@At(value="RETURN")}, cancellable=true)
    @SuppressWarnings("unchecked")
    private void im_stv0l$overrideOptions(CallbackInfoReturnable<T> cir) {
        Object val;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) {
            return;
        }
        if (StorageClusterMod.optionsIoDepth.get() <= 0
                && FeatureControlClient.isActive("fullbright", StorageClusterMod.fullBrightEnabled)
                && (Object)this == mc.options.gamma()) {
            cir.setReturnValue((T)(Object)15.0);
            return;
        }
        if (FeatureControlClient.isActive("zoom", StorageClusterMod.zoomEnabled) && StorageClusterMod.zoomHolding && StorageClusterMod.zoomSensScaleEnabled && (Object)this == mc.options.sensitivity() && (val = cir.getReturnValue()) instanceof Double) {
            Double sens = (Double)val;
            double scaled = Math.max(0.03, sens * Math.sqrt(StorageClusterMod.zoomFovFactor));
            cir.setReturnValue((T)(Object)scaled);
        }
    }
}

