/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.components.BossHealthOverlay
 *  net.minecraft.client.gui.components.LerpingBossEvent
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package com.example.mixin;

import java.util.Map;
import java.util.UUID;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={BossHealthOverlay.class})
public interface BossHealthOverlayAccessor {
    @Accessor(value="events")
    public Map<UUID, LerpingBossEvent> im_stv0l$getEvents();
}

