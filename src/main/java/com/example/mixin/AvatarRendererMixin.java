/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.entity.player.AvatarRenderer
 *  net.minecraft.world.entity.Avatar
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.example.mixin;

import com.example.StorageClusterMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={AvatarRenderer.class})
public abstract class AvatarRendererMixin {
    @Inject(method={"shouldShowName(Lnet/minecraft/world/entity/Avatar;D)Z"}, at={@At(value="HEAD")}, cancellable=true)
    private void im_stv0l$showSelfNameTag(Avatar avatar, double distSq, CallbackInfoReturnable<Boolean> cir) {
        if (!StorageClusterMod.selfNameTagEnabled) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && avatar == mc.player && !avatar.isInvisible() && !avatar.isSpectator()) {
            cir.setReturnValue(Minecraft.renderNames());
        }
    }
}

