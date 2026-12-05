/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.CameraType
 *  net.minecraft.client.Minecraft
 *  net.minecraft.util.Mth
 */
package com.example;

import com.example.StorageClusterMod;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class FreelookState {
    public static boolean active = false;
    public static float cameraYaw = 0.0f;
    public static float cameraPitch = 0.0f;
    private static CameraType savedCameraType = null;

    private FreelookState() {
    }

    public static void update(Minecraft mc, boolean keyHeld) {
        if (!StorageClusterMod.freelookEnabled || mc.player == null || mc.level == null || mc.screen != null) {
            FreelookState.deactivate(mc);
            return;
        }
        if (keyHeld) {
            if (!active) {
                active = true;
                savedCameraType = mc.options.getCameraType();
                cameraYaw = mc.player.getYRot();
                cameraPitch = mc.player.getXRot();
                if (savedCameraType != CameraType.THIRD_PERSON_BACK) {
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                }
            }
        } else {
            FreelookState.deactivate(mc);
        }
    }

    public static void addDelta(float deltaYaw, float deltaPitch) {
        cameraYaw += deltaYaw;
        cameraPitch = Mth.clamp((float)(cameraPitch + deltaPitch), (float)-90.0f, (float)90.0f);
    }

    public static void deactivate(Minecraft mc) {
        if (!active) {
            return;
        }
        active = false;
        if (mc != null && mc.options != null && savedCameraType != null) {
            mc.options.setCameraType(savedCameraType);
        }
        savedCameraType = null;
    }
}

