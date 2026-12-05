/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.MouseHandler
 *  net.minecraft.client.player.LocalPlayer
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.example.mixin;

import com.example.FreelookState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={MouseHandler.class})
public abstract class MouseHandlerMixin {
    @Shadow
    @Final
    private Minecraft minecraft;
    @Unique
    private boolean im_stv0l$captured;
    @Unique
    private float im_stv0l$savedYRot;
    @Unique
    private float im_stv0l$savedXRot;
    @Unique
    private float im_stv0l$savedYRotO;
    @Unique
    private float im_stv0l$savedXRotO;
    @Unique
    private float im_stv0l$savedHeadYRot;
    @Unique
    private float im_stv0l$savedBodyYRot;

    @Inject(method={"turnPlayer"}, at={@At(value="HEAD")})
    private void im_stv0l$capturePlayerAngles(double elapsed, CallbackInfo ci) {
        this.im_stv0l$captured = false;
        if (FreelookState.active && this.minecraft != null && this.minecraft.player != null) {
            LocalPlayer p = this.minecraft.player;
            this.im_stv0l$savedYRot = p.getYRot();
            this.im_stv0l$savedXRot = p.getXRot();
            this.im_stv0l$savedYRotO = p.yRotO;
            this.im_stv0l$savedXRotO = p.xRotO;
            this.im_stv0l$savedHeadYRot = p.yHeadRot;
            this.im_stv0l$savedBodyYRot = p.yBodyRot;
            this.im_stv0l$captured = true;
        }
    }

    @Inject(method={"turnPlayer"}, at={@At(value="RETURN")})
    private void im_stv0l$redirectTurnToFreelook(double elapsed, CallbackInfo ci) {
        if (!this.im_stv0l$captured || this.minecraft == null || this.minecraft.player == null) {
            return;
        }
        LocalPlayer p = this.minecraft.player;
        float deltaYaw = p.getYRot() - this.im_stv0l$savedYRot;
        float deltaPitch = p.getXRot() - this.im_stv0l$savedXRot;
        FreelookState.addDelta(deltaYaw, deltaPitch);
        p.setYRot(this.im_stv0l$savedYRot);
        p.setXRot(this.im_stv0l$savedXRot);
        p.yRotO = this.im_stv0l$savedYRotO;
        p.xRotO = this.im_stv0l$savedXRotO;
        p.yHeadRot = this.im_stv0l$savedHeadYRot;
        p.yBodyRot = this.im_stv0l$savedBodyYRot;
        this.im_stv0l$captured = false;
    }
}

