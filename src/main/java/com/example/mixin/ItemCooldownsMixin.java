/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.Identifier
 *  net.minecraft.util.Mth
 *  net.minecraft.world.item.ItemCooldowns
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.example.mixin;

import com.example.CooldownTracker;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemCooldowns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ItemCooldowns.class})
public abstract class ItemCooldownsMixin
implements CooldownTracker {
    @Shadow
    private int tickCount;
    @Unique
    private final Map<Identifier, CooldownSpan> im_stv0l$activeSpans = new LinkedHashMap<Identifier, CooldownSpan>();

    @Inject(method={"onCooldownStarted"}, at={@At(value="HEAD")})
    private void im_stv0l$onCooldownStarted(Identifier group, int durationTicks, CallbackInfo ci) {
        if (durationTicks > 0) {
            this.im_stv0l$activeSpans.put(group, new CooldownSpan(this.tickCount, this.tickCount + durationTicks));
        } else {
            this.im_stv0l$activeSpans.remove(group);
        }
    }

    @Inject(method={"onCooldownEnded"}, at={@At(value="HEAD")})
    private void im_stv0l$onCooldownEnded(Identifier group, CallbackInfo ci) {
        this.im_stv0l$activeSpans.remove(group);
    }

    @Override
    public List<CooldownTracker.ActiveCooldown> im_stv0l$getActiveCooldowns(float partialTick) {
        if (this.im_stv0l$activeSpans.isEmpty()) {
            return List.of();
        }
        ArrayList<CooldownTracker.ActiveCooldown> result = new ArrayList<CooldownTracker.ActiveCooldown>(this.im_stv0l$activeSpans.size());
        float currentTick = (float)this.tickCount + partialTick;
        Iterator<Map.Entry<Identifier, CooldownSpan>> iterator = this.im_stv0l$activeSpans.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Identifier, CooldownSpan> entry = iterator.next();
            CooldownSpan span = entry.getValue();
            float remainingTicks = (float)span.endTick() - currentTick;
            if (remainingTicks <= 0.0f) {
                if (this.tickCount < span.endTick()) continue;
                iterator.remove();
                continue;
            }
            float totalTicks = Math.max(1.0f, (float)(span.endTick() - span.startTick()));
            float progress = Mth.clamp((float)(remainingTicks / totalTicks), (float)0.0f, (float)1.0f);
            result.add(new CooldownTracker.ActiveCooldown(entry.getKey(), remainingTicks / 20.0f, progress));
        }
        return result;
    }

    @Unique
    private record CooldownSpan(int startTick, int endTick) {
    }
}

