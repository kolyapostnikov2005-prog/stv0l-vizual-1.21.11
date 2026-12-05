/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.Identifier
 */
package com.example;

import java.util.List;
import net.minecraft.resources.Identifier;

public interface CooldownTracker {
    public List<ActiveCooldown> im_stv0l$getActiveCooldowns(float var1);

    public record ActiveCooldown(Identifier group, float remainingSeconds, float progress) {
    }
}

