/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.EntityHitResult
 *  net.minecraft.world.phys.HitResult
 */
package com.example;

import com.example.StorageClusterMod;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class TeammateTracker {
    private static final Set<Integer> visibleTeammateIds = new HashSet<Integer>();
    private static Player cachedNearestTeammate = null;

    private TeammateTracker() {
    }

    public static void update(Minecraft mc) {
        visibleTeammateIds.clear();
        cachedNearestTeammate = null;
        if (mc.level == null || mc.player == null) {
            return;
        }
        double bestDistSq = 1024.0;
        for (Player other : mc.level.players()) {
            if (other == mc.player || !TeammateTracker.isTeammate((Player)mc.player, other) || other.isInvisible() || other.isSpectator() || !mc.player.hasLineOfSight((Entity)other)) continue;
            visibleTeammateIds.add(other.getId());
            double distSq = mc.player.distanceToSqr((Entity)other);
            if (!(distSq <= bestDistSq)) continue;
            bestDistSq = distSq;
            cachedNearestTeammate = other;
        }
    }

    public static boolean isTeammateId(int entityId) {
        return visibleTeammateIds.contains(entityId);
    }

    public static Player getNearestVisibleTeammate() {
        return cachedNearestTeammate;
    }

    public static boolean isTeammate(Player self, Player other) {
        if (other == null || other == self) {
            return false;
        }
        String name = other.getScoreboardName().toLowerCase(Locale.ROOT);
        if (StorageClusterMod.teammateNames.contains(name)) {
            return true;
        }
        return self != null && self.isAlliedTo((Entity)other);
    }

    public static void toggleTargetedTeammate(Minecraft mc) {
        boolean added;
        Player target;
        if (mc.player == null || mc.level == null) {
            return;
        }
        HitResult hitResult = mc.hitResult;
        if (!(hitResult instanceof EntityHitResult)) {
            return;
        }
        EntityHitResult entityHit = (EntityHitResult)hitResult;
        Entity entity = entityHit.getEntity();
        if (!(entity instanceof Player) || (target = (Player)entity) == mc.player) {
            return;
        }
        if (target.isInvisible() || !mc.player.hasLineOfSight((Entity)target)) {
            return;
        }
        String rawName = target.getScoreboardName();
        String key = rawName.toLowerCase(Locale.ROOT);
        if (StorageClusterMod.teammateNames.contains(key)) {
            StorageClusterMod.teammateNames.remove(key);
            added = false;
        } else {
            StorageClusterMod.teammateNames.add(key);
            added = true;
        }
        StorageClusterMod.saveConfig();
        mc.player.displayClientMessage((Component)Component.literal((String)(added ? "\u00a7b[IM_STV0L] \u00a7f\u0422\u0438\u043c\u0435\u0439\u0442 \u00a7e" + rawName + " \u00a7a\u0434\u043e\u0431\u0430\u0432\u043b\u0435\u043d" : "\u00a7b[IM_STV0L] \u00a7f\u0422\u0438\u043c\u0435\u0439\u0442 \u00a7e" + rawName + " \u00a7c\u0443\u0434\u0430\u043b\u0451\u043d")), true);
    }
}

