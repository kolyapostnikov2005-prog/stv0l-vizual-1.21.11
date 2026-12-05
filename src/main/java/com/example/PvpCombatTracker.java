/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.resources.Identifier
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemCooldowns
 *  net.minecraft.world.item.Items
 */
package com.example;

import com.example.CooldownTracker;
import com.example.NotificationManager;
import com.example.StorageClusterMod;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.Items;

public final class PvpCombatTracker {
    private static final Map<Identifier, String> READY_NAMES = Map.ofEntries(Map.entry(BuiltInRegistries.ITEM.getKey(Items.NETHERITE_SCRAP), "\u0422\u0440\u0430\u043f\u043a\u0430"), Map.entry(BuiltInRegistries.ITEM.getKey(Items.PRISMARINE_SHARD), "\u0412\u0437\u0440\u044b\u0432\u043d\u0430\u044f \u0442\u0440\u0430\u043f\u043a\u0430"), Map.entry(BuiltInRegistries.ITEM.getKey(Items.SNOWBALL), "\u041a\u043e\u043c \u0441\u043d\u0435\u0433\u0430"), Map.entry(BuiltInRegistries.ITEM.getKey(Items.ENDER_PEARL), "\u042d\u043d\u0434\u0435\u0440 \u0436\u0435\u043c\u0447\u0443\u0433"), Map.entry(BuiltInRegistries.ITEM.getKey(Items.DRIED_KELP), "\u041f\u043b\u0430\u0441\u0442"), Map.entry(BuiltInRegistries.ITEM.getKey(Items.NETHER_STAR), "\u0421\u0442\u0430\u043d"), Map.entry(BuiltInRegistries.ITEM.getKey(Items.ENDER_EYE), "\u0414\u0435\u0437\u043e\u0440\u0438\u0435\u043d\u0442\u0430\u0446\u0438\u044f"), Map.entry(BuiltInRegistries.ITEM.getKey(Items.SUGAR), "\u042f\u0432\u043d\u0430\u044f \u043f\u044b\u043b\u044c"), Map.entry(BuiltInRegistries.ITEM.getKey(Items.PHANTOM_MEMBRANE), "\u0411\u043e\u0436\u044c\u044f \u0430\u0443\u0440\u0430"), Map.entry(BuiltInRegistries.ITEM.getKey(Items.CHORUS_FRUIT), "\u0425\u043e\u0440\u0443\u0441"));
    private static final Map<Identifier, CooldownTracker.ActiveCooldown> prevCooldowns = new LinkedHashMap<Identifier, CooldownTracker.ActiveCooldown>();
    private static final Map<String, Integer> popCounts = new HashMap<String, Integer>();
    private static long lastHitVisualMs = 0L;
    private static long lastHitTrackMs = 0L;
    private static long lastHurtFlashMs = 0L;
    private static long lastCritHitMs = 0L;
    private static long lastCombatTagMs = 0L;
    private static int prevHurtTime = 0;
    private static int comboCount = 0;
    private static int maxCombo = 0;
    private static int sessionHits = 0;
    private static int totalPoppedVisible = 0;

    private PvpCombatTracker() {
    }

    public static void onPlayerAttack(LivingEntity target) {
        Minecraft mc;
        long now = System.currentTimeMillis();
        if (now - lastHitTrackMs > 40L) {
            comboCount = now - lastHitTrackMs <= 3800L ? ++comboCount : 1;
            if (comboCount > maxCombo) {
                maxCombo = comboCount;
            }
            ++sessionHits;
            lastHitTrackMs = now;
        }
        lastHitVisualMs = now;
        lastCombatTagMs = now;
        mc = Minecraft.getInstance();
        if (mc != null && mc.player != null && mc.player.fallDistance > 0.05 && !mc.player.onGround() && !mc.player.isInWater()) {
            lastCritHitMs = now;
        }
        if (FeatureControlClient.isActive("hitmarker", StorageClusterMod.hitSoundEnabled) && mc != null && mc.getSoundManager() != null) {
            mc.getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((SoundEvent)SoundEvents.ARROW_HIT_PLAYER, (float)1.25f, (float)0.28f));
        }
    }

    public static void onTotemPop(Entity entity) {
        Player player;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || entity == null) {
            return;
        }
        if (entity == mc.player) {
            ++totalPoppedVisible;
            if (FeatureControlClient.isActive("totemalert", StorageClusterMod.totemAlertEnabled)) {
                NotificationManager.push("\u26a0 \u0422\u0412\u041e\u0419 \u0422\u041e\u0422\u0415\u041c!", "\u0422\u043e\u0442\u0435\u043c \u0441\u0440\u0430\u0431\u043e\u0442\u0430\u043b \u2014 \u0431\u0443\u0434\u044c \u043e\u0441\u0442\u043e\u0440\u043e\u0436\u0435\u043d", true);
            }
            return;
        }
        if (entity instanceof Player && !(player = (Player)entity).isInvisibleTo((Player)mc.player)) {
            String name = player.getScoreboardName();
            int cnt = popCounts.merge(name, 1, Integer::sum);
            ++totalPoppedVisible;
            if (FeatureControlClient.isActive("totemalert", StorageClusterMod.totemAlertEnabled)) {
                NotificationManager.push("\u26a1 \u0422\u043e\u0442\u0435\u043c \u0441\u0431\u0438\u0442!", name + " (\u0412\u0441\u0435\u0433\u043e: " + cnt + ")", true);
            }
        }
    }

    public static void tick(Minecraft mc) {
        ItemCooldowns itemCooldowns;
        if (mc.player == null || mc.level == null) {
            prevCooldowns.clear();
            prevHurtTime = 0;
            comboCount = 0;
            return;
        }
        long now = System.currentTimeMillis();
        int hurtTime = mc.player.hurtTime;
        if (hurtTime > prevHurtTime && hurtTime >= 8) {
            lastHurtFlashMs = now;
            lastCombatTagMs = now;
            comboCount = 0;
        }
        prevHurtTime = hurtTime;
        if (comboCount > 0 && now - lastHitTrackMs > 3800L) {
            comboCount = 0;
        }
        if ((itemCooldowns = mc.player.getCooldowns()) instanceof CooldownTracker) {
            CooldownTracker tracker = (CooldownTracker)itemCooldowns;
            float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
            LinkedHashMap<Identifier, CooldownTracker.ActiveCooldown> current = new LinkedHashMap<Identifier, CooldownTracker.ActiveCooldown>();
            for (CooldownTracker.ActiveCooldown cd : tracker.im_stv0l$getActiveCooldowns(pt)) {
                current.put(cd.group(), cd);
            }
            if (StorageClusterMod.cooldownReadyToastEnabled) {
                for (Identifier prevGroup : prevCooldowns.keySet()) {
                    if (current.containsKey(prevGroup)) continue;
                    String label = READY_NAMES.getOrDefault(prevGroup, prevGroup.getPath());
                    NotificationManager.push("\u2713 \u041a\u0414 \u0433\u043e\u0442\u043e\u0432\u043e", label + " \u043f\u0435\u0440\u0435\u0437\u0430\u0440\u044f\u0434\u0438\u043b\u0441\u044f!", false);
                }
            }
            prevCooldowns.clear();
            prevCooldowns.putAll(current);
        }
    }

    public static float getHitmarkerAlpha() {
        long elapsed = System.currentTimeMillis() - lastHitVisualMs;
        if (elapsed < 0L || elapsed > 170L) {
            return 0.0f;
        }
        return 1.0f - (float)elapsed / 170.0f;
    }

    public static float getDamageFlashAlpha() {
        long elapsed = System.currentTimeMillis() - lastHurtFlashMs;
        if (elapsed < 0L || elapsed > 360L) {
            return 0.0f;
        }
        return 1.0f - (float)elapsed / 360.0f;
    }

    public static float getCritFlashAlpha() {
        long elapsed = System.currentTimeMillis() - lastCritHitMs;
        if (elapsed < 0L || elapsed > 260L) {
            return 0.0f;
        }
        return 1.0f - (float)elapsed / 260.0f;
    }

    public static float getCombatSecondsRemaining() {
        if (lastCombatTagMs <= 0L) {
            return 0.0f;
        }
        long elapsed = System.currentTimeMillis() - lastCombatTagMs;
        if (elapsed < 0L || elapsed >= 15000L) {
            return 0.0f;
        }
        return (float)(15000L - elapsed) / 1000.0f;
    }

    public static int getComboCount() {
        return comboCount;
    }

    public static int getMaxCombo() {
        return maxCombo;
    }

    public static int getSessionHits() {
        return sessionHits;
    }

    public static int getTotalPoppedVisible() {
        return totalPoppedVisible;
    }

    public static int getPopCountFor(String name) {
        return popCounts.getOrDefault(name, 0);
    }
}

