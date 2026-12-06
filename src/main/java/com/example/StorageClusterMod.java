/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 */
package com.example;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

public final class StorageClusterMod {
    public static final String MOD_ID = "storage-cluster-finder";
    public static boolean cooldownsEnabled = true;
    public static boolean onlyActiveCooldowns = false;
    public static boolean buffsEnabled = true;
    public static boolean armorHudEnabled = true;
    public static boolean teammateArmorEnabled = false;
    public static boolean eventsHudEnabled = true;
    public static boolean pvpCounterEnabled = false;
    public static boolean watermarkEnabled = true;
    public static boolean hpHudEnabled = false;
    public static boolean keystrokesEnabled = true;
    public static boolean coordsHudEnabled = false;
    public static boolean coordsShowBiome = true;
    public static boolean targetHudEnabled = true;
    public static boolean targetHudShowFace = true;
    public static boolean sessionHudEnabled = false;
    public static boolean comboHudEnabled = false;
    public static boolean offhandHudEnabled = false;
    public static boolean arrayListHudEnabled = false;
    public static boolean tpsInSessionEnabled = false;
    public static boolean bindsEnabled = true;
    public static boolean smoothUiEnabled = true;
    public static boolean speedLinesEnabled = false;
    public static boolean toggleSprintEnabled = false;
    public static boolean zoomSensScaleEnabled = true;
    public static boolean pvpCounterFullEnabled = false;
    public static int watermarkStyle = 0;
    public static boolean notificationsEnabled = true;
    public static boolean totemAlertEnabled = true;
    public static boolean cooldownReadyToastEnabled = true;
    public static boolean hitmarkerEnabled = true;
    public static boolean hitSoundEnabled = true;
    public static boolean eatProgressEnabled = true;
    public static boolean damageVignetteEnabled = true;
    public static boolean lowHpPulseEnabled = true;
    public static boolean menuSoundsEnabled = true;
    public static boolean lowArmorAlertEnabled = true;
    public static boolean auctionHelperEnabled = true;
    public static boolean hideVanillaEffectsEnabled = false;
    public static boolean hideScoreboardEnabled = false;
    public static boolean transparentChatBgEnabled = false;
    public static float hudAlpha = 0.8f;
    public static int cooldownsX = 10;
    public static int cooldownsY = 34;
    public static int buffsX = 10;
    public static int buffsY = 134;
    public static int armorX = 10;
    public static int armorY = 212;
    public static int teammateArmorX = 10;
    public static int teammateArmorY = 264;
    public static int eventsX = 180;
    public static int eventsY = 10;
    public static int pvpCounterX = 180;
    public static int pvpCounterY = 92;
    public static int watermarkX = 10;
    public static int watermarkY = 10;
    public static int hpHudX = 180;
    public static int hpHudY = 148;
    public static int keystrokesX = 10;
    public static int keystrokesY = 316;
    public static int coordsHudX = 180;
    public static int coordsHudY = 170;
    public static int targetHudX = 340;
    public static int targetHudY = 148;
    public static int sessionHudX = 180;
    public static int sessionHudY = 192;
    public static int comboHudX = 340;
    public static int comboHudY = 190;
    public static int arrayListHudX = -1;
    public static int arrayListHudY = 10;
    public static float cooldownsScale = 1.0f;
    public static float buffsScale = 1.0f;
    public static float armorScale = 1.0f;
    public static float teammateArmorScale = 1.0f;
    public static float eventsScale = 1.0f;
    public static float pvpCounterScale = 1.0f;
    public static float watermarkScale = 1.0f;
    public static float hpHudScale = 1.0f;
    public static float keystrokesScale = 1.0f;
    public static float coordsHudScale = 1.0f;
    public static float targetHudScale = 1.0f;
    public static float sessionHudScale = 1.0f;
    public static float comboHudScale = 1.0f;
    public static float arrayListHudScale = 1.0f;
    public static int themeMode = 0;
    public static float customHue = 205.0f;
    public static float customSat = 0.85f;
    public static float customBri = 0.98f;
    public static int cardStyle = 0;
    public static int cardRadius = 5;
    public static boolean menuGlowEnabled = true;
    public static boolean menuAnimEnabled = true;
    public static boolean chinaHatEnabled = true;
    public static float chinaHatHeight = 0.32f;
    public static float chinaHatRadius = 0.62f;
    public static float chinaHatAlpha = 0.82f;
    public static boolean chinaHatRotate = true;
    public static boolean chinaHatTeammates = true;
    public static boolean jumpCirclesEnabled = true;
    public static int jumpCircleStyle = 0;
    public static float jumpCircleRadius = 1.25f;
    public static float jumpCircleSpeed = 1.15f;
    public static float jumpCircleThickness = 0.12f;
    public static boolean trailsEnabled = false;
    public static boolean trailsOnlyThirdPerson = true;
    public static int trailsLength = 34;
    public static float trailsHeight = 0.65f;
    public static float trailsAlpha = 0.72f;
    public static boolean orbitCrystalsEnabled = false;
    public static int orbitCrystalsCount = 4;
    public static float orbitCrystalsRadius = 0.82f;
    public static float orbitCrystalsSpeed = 1.25f;
    public static boolean haloEnabled = false;
    public static float haloRadius = 0.44f;
    public static float haloHeight = 0.24f;
    public static float haloSpeed = 1.25f;
    public static boolean feetAuraEnabled = false;
    public static int feetAuraStyle = 0;
    public static float feetAuraRadius = 0.85f;
    public static float feetAuraSpeed = 1.0f;
    public static boolean hitParticlesEnabled = true;
    public static int hitParticlesStyle = 0;
    public static int hitParticlesCount = 14;
    public static float hitParticlesSpeed = 1.05f;
    public static float hitParticlesSize = 1.0f;
    public static boolean customHitColorEnabled = false;
    public static float hitColorIntensity = 0.75f;
    public static boolean blurEnabled = false;
    public static boolean menuWhaleBgEnabled = false;
    public static boolean lowFireEnabled = true;
    public static float lowFireHeight = -0.32f;
    public static boolean noHurtCamEnabled = true;
    public static boolean fullBrightEnabled = false;
    public static boolean zoomEnabled = true;
    public static boolean zoomHolding = false;
    public static float zoomFovFactor = 0.28f;
    public static float zoomSmoothness = 0.22f;
    public static boolean numericEnchantsEnabled = true;
    public static boolean freelookEnabled = true;
    public static boolean selfNameTagEnabled = false;
    public static boolean aspectRatioEnabled = false;
    public static float aspectRatioValue = 1.2f;
    public static boolean viewBobbingEnabled = true;
    public static boolean customCrosshairEnabled = true;
    public static int crosshairStyle = 0;
    public static int crosshairSize = 4;
    public static int crosshairGap = 2;
    public static int crosshairThickness = 1;
    public static boolean crosshairDot = true;
    public static boolean crosshairOutline = true;
    public static boolean crosshairDynamic = true;
    public static boolean crosshairAttackBar = true;
    public static boolean customHotbarEnabled = false;
    public static int hotbarStyle = 0;
    public static boolean smoothHotbarEnabled = false;
    public static boolean holyAssistantEnabled = true;
    public static int holyAssistantX = -1;
    public static int holyAssistantY = -1;
    public static boolean viewModelEnabled = false;
    public static boolean lowShieldEnabled = true;
    public static float lowShieldOffset = -0.14f;
    public static boolean noEquipAnimEnabled = false;
    public static float handX = 0.0f;
    public static float handY = 0.0f;
    public static float handZ = 0.0f;
    public static float handRotX = 0.0f;
    public static float handRotY = 0.0f;
    public static float handRotZ = 0.0f;
    public static float handScale = 1.0f;
    public static float offHandX = 0.0f;
    public static float offHandY = 0.0f;
    public static float offHandZ = 0.0f;
    public static float offHandScale = 1.0f;
    public static int swingStyle = 0;
    public static float swingSpeed = 1.0f;
    public static boolean optimizeParticlesEnabled = true;
    public static boolean noEntityShadowsEnabled = false;
    public static boolean hideWeatherEnabled = false;
    public static boolean hideCloudsEnabled = false;
    public static boolean noGlintEnabled = false;
    public static boolean unfocusedFpsLimitEnabled = true;
    public static boolean noBlockBreakParticlesEnabled = true;
    public static boolean noExplosionParticlesEnabled = true;
    public static boolean noFogEnabled = false;
    public static int customFogMode = 0;
    public static float fogDistanceScale = 1.0f;
    public static boolean noBeaconBeamsEnabled = false;
    public static boolean hideDistantSignsEnabled = false;
    public static int customWeatherMode = 0;
    public static int customTimeMode = 0;
    public static int customTimeTicks = 6000;
    public static boolean customSkyEnabled = false;
    public static int customSkyMode = 0;
    public static boolean brightStarsEnabled = true;
    public static boolean worldParticlesEnabled = false;
    public static int worldParticlesStyle = 0;
    public static int worldParticlesCount = 65;
    public static float worldParticlesSpeed = 0.85f;
    public static float worldParticlesSize = 1.0f;
    public static boolean blockOverlayEnabled = true;
    public static boolean blockOverlayFill = true;
    public static float blockOverlayFillAlpha = 0.16f;
    public static boolean blockOverlayPulse = true;
    public static boolean customFontEnabled = true;
    public static boolean useProgressEnabled = true;
    public static boolean customArmorEnchantEnabled = true;
    public static int customArmorEnchantStyle = 1;
    public static boolean armorDurabilityBlinkEnabled = true;
    public static boolean armorDurabilityBlinkSelfOnly = true;
    public static float armorDurabilityBlinkSpeed = 1.0f;
    public static boolean holyWorldLegitMode = true;
    public static boolean fastStartupEnabled = true;
    public static boolean fpsStabilizerEnabled = true;
    public static int maxParticlesPerSec = 180;
    public static int entityCullDistance = 32;
    public static boolean cullDistantBlockEntitiesEnabled = true;
    public static int blockEntityCullDistance = 28;
    public static boolean hideFirstPersonPotionParticles = true;
    public static boolean critIndicatorEnabled = true;
    public static boolean lowTotemHudEnabled = true;
    public static boolean combatTimerEnabled = true;
    public static boolean scoreboardCustomEnabled = true;
    public static int scoreboardX = -1;
    public static int scoreboardY = -1;
    public static float scoreboardScale = 1.0f;
    public static int menuX = -1;
    public static int menuY = -1;
    public static int menuW = 544;
    public static int menuH = 332;
    public static boolean replayEnabled = true;
    public static int replayIntervalMinutes = 10;
    public static int replayDurationSeconds = 30;
    public static int replayFps = 12;
    public static int replayDownscale = 2;
    public static int replayMaxClips = 6;
    public static String activeProfileName = "default";
    public static final Set<String> teammateNames = new LinkedHashSet<String>();
    public static int currentTab = 0;
    public static final ThreadLocal<Integer> optionsIoDepth = ThreadLocal.withInitial(() -> 0);
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("stv0l_vizual.properties");

    private StorageClusterMod() {
    }

    public static void resetHudPositions() {
        cooldownsX = 10;
        cooldownsY = 34;
        buffsX = 10;
        buffsY = 134;
        armorX = 10;
        armorY = 212;
        teammateArmorX = 10;
        teammateArmorY = 264;
        eventsX = 180;
        eventsY = 10;
        pvpCounterX = 180;
        pvpCounterY = 92;
        watermarkX = 10;
        watermarkY = 10;
        hpHudX = 180;
        hpHudY = 148;
        keystrokesX = 10;
        keystrokesY = 316;
        coordsHudX = 180;
        coordsHudY = 170;
        targetHudX = 340;
        targetHudY = 148;
        sessionHudX = 180;
        sessionHudY = 192;
        comboHudX = 340;
        comboHudY = 190;
        arrayListHudX = -1;
        arrayListHudY = 10;
        scoreboardX = -1;
        scoreboardY = -1;
        cooldownsScale = 1.0f;
        buffsScale = 1.0f;
        armorScale = 1.0f;
        teammateArmorScale = 1.0f;
        eventsScale = 1.0f;
        pvpCounterScale = 1.0f;
        watermarkScale = 1.0f;
        hpHudScale = 1.0f;
        keystrokesScale = 1.0f;
        coordsHudScale = 1.0f;
        targetHudScale = 1.0f;
        sessionHudScale = 1.0f;
        comboHudScale = 1.0f;
        arrayListHudScale = 1.0f;
        scoreboardScale = 1.0f;
        StorageClusterMod.saveConfig();
    }

    public static void enforceHolyWorldCompliance() {
        holyWorldLegitMode = true;
        armorDurabilityBlinkSelfOnly = true;
    }

    public static boolean shouldCullBlockEntity(net.minecraft.core.BlockPos pos, net.minecraft.world.phys.Vec3 camPos) {
        if (!FeatureControlClient.isActive("blockentitycull", cullDistantBlockEntitiesEnabled) || pos == null || camPos == null) {
            return false;
        }
        double max = blockEntityCullDistance;
        double dx = (double)pos.getX() + 0.5 - camPos.x;
        double dy = (double)pos.getY() + 0.5 - camPos.y;
        double dz = (double)pos.getZ() + 0.5 - camPos.z;
        return dx * dx + dy * dy + dz * dz > max * max;
    }

    public static void resetMenuGeometry() {
        menuX = -1;
        menuY = -1;
        menuW = 544;
        menuH = 332;
        StorageClusterMod.saveConfig();
    }

    public static void applyMaxFpsPreset() {
        fastStartupEnabled = true;
        fpsStabilizerEnabled = true;
        maxParticlesPerSec = 80;
        entityCullDistance = 20;
        cullDistantBlockEntitiesEnabled = true;
        blockEntityCullDistance = 20;
        hideFirstPersonPotionParticles = true;
        optimizeParticlesEnabled = true;
        noEntityShadowsEnabled = true;
        hideWeatherEnabled = true;
        hideCloudsEnabled = true;
        noGlintEnabled = true;
        unfocusedFpsLimitEnabled = true;
        noBlockBreakParticlesEnabled = true;
        noExplosionParticlesEnabled = true;
        noFogEnabled = true;
        customFogMode = 1;
        noBeaconBeamsEnabled = true;
        hideDistantSignsEnabled = true;
        worldParticlesEnabled = false;
        trailsEnabled = false;
        orbitCrystalsEnabled = false;
        haloEnabled = false;
        feetAuraEnabled = false;
        blurEnabled = false;
        StorageClusterMod.saveConfig();
    }

    public static void applyWhalePvpPreset() {
        themeMode = 0;
        cardStyle = 0;
        cardRadius = 5;
        cooldownsEnabled = true;
        buffsEnabled = true;
        armorHudEnabled = true;
        teammateArmorEnabled = true;
        eventsHudEnabled = true;
        pvpCounterEnabled = true;
        targetHudEnabled = true;
        lowArmorAlertEnabled = true;
        lowFireEnabled = true;
        lowFireHeight = -0.36f;
        lowShieldEnabled = true;
        lowShieldOffset = -0.18f;
        noHurtCamEnabled = true;
        customCrosshairEnabled = true;
        crosshairStyle = 0;
        crosshairDynamic = true;
        jumpCirclesEnabled = true;
        jumpCircleStyle = 0;
        hitParticlesEnabled = true;
        hitParticlesStyle = 1;
        blockOverlayEnabled = true;
        swingStyle = 1;
        swingSpeed = 1.25f;
        optimizeParticlesEnabled = true;
        noExplosionParticlesEnabled = true;
        hitmarkerEnabled = true;
        hitSoundEnabled = true;
        eatProgressEnabled = true;
        totemAlertEnabled = true;
        cooldownReadyToastEnabled = true;
        comboHudEnabled = true;
        offhandHudEnabled = true;
        StorageClusterMod.saveConfig();
    }

    public static void applyWhaleAestheticPreset() {
        themeMode = 2;
        cardStyle = 1;
        cardRadius = 6;
        menuGlowEnabled = true;
        chinaHatEnabled = true;
        chinaHatRotate = true;
        jumpCirclesEnabled = true;
        jumpCircleStyle = 1;
        trailsEnabled = true;
        orbitCrystalsEnabled = true;
        hitParticlesEnabled = true;
        worldParticlesEnabled = true;
        worldParticlesStyle = 0;
        worldParticlesCount = 85;
        customSkyEnabled = true;
        customSkyMode = 0;
        brightStarsEnabled = true;
        customFogMode = 2;
        noFogEnabled = false;
        blockOverlayEnabled = true;
        blockOverlayFill = true;
        customHotbarEnabled = true;
        smoothHotbarEnabled = true;
        swingStyle = 1;
        StorageClusterMod.saveConfig();
    }

    public static void applyMinimalPreset() {
        themeMode = 1;
        cardStyle = 2;
        cardRadius = 3;
        trailsEnabled = false;
        orbitCrystalsEnabled = false;
        worldParticlesEnabled = false;
        chinaHatEnabled = false;
        jumpCirclesEnabled = false;
        customSkyEnabled = false;
        customFogMode = 0;
        noFogEnabled = false;
        targetHudEnabled = false;
        sessionHudEnabled = false;
        keystrokesEnabled = false;
        StorageClusterMod.saveConfig();
    }

    public static void resetViewModel() {
        handX = 0.0f;
        handY = 0.0f;
        handZ = 0.0f;
        handRotX = 0.0f;
        handRotY = 0.0f;
        handRotZ = 0.0f;
        handScale = 1.0f;
        offHandX = 0.0f;
        offHandY = 0.0f;
        offHandZ = 0.0f;
        offHandScale = 1.0f;
        swingStyle = 0;
        swingSpeed = 1.0f;
        lowShieldOffset = -0.14f;
        noEquipAnimEnabled = false;
        StorageClusterMod.saveConfig();
    }

    public static String weatherLabel() {
        return switch (customWeatherMode) {
            case 1 -> "\u042f\u0441\u043d\u043e";
            case 2 -> "\u0414\u043e\u0436\u0434\u044c";
            case 3 -> "\u0413\u0440\u043e\u0437\u0430";
            case 4 -> "\u0421\u043d\u0435\u0433";
            default -> "\u0412\u0430\u043d\u0438\u043b\u044c";
        };
    }

    public static String timeLabel() {
        return switch (customTimeMode) {
            case 1 -> "\u0414\u0435\u043d\u044c";
            case 2 -> "\u0417\u0430\u043a\u0430\u0442";
            case 3 -> "\u041d\u043e\u0447\u044c";
            case 4 -> "\u0420\u0430\u0441\u0441\u0432\u0435\u0442";
            case 5 -> "\u0421\u0432\u043e\u0451 (" + customTimeTicks + ")";
            default -> "\u0412\u0430\u043d\u0438\u043b\u044c";
        };
    }

    public static String fogModeLabel() {
        return switch (customFogMode) {
            case 1 -> "\u0423\u0431\u0440\u0430\u0442\u044c (FPS)";
            case 2 -> "\u0426\u0432\u0435\u0442 \u0442\u0435\u043c\u044b";
            case 3 -> "\u0414\u0430\u043b\u044c\u043d\u0438\u0439 \u043e\u043a\u0435\u0430\u043d";
            default -> "\u0412\u0430\u043d\u0438\u043b\u044c";
        };
    }

    public static String skyModeLabel() {
        return switch (customSkyMode) {
            case 1 -> "\u041d\u0435\u043e\u043d-\u0437\u0430\u043a\u0430\u0442";
            case 2 -> "\u0410\u0440\u043a\u0442\u0438\u043a\u0430";
            default -> "\u0413\u043b\u0443\u0431\u043e\u043a\u0438\u0439 \u043a\u0438\u0442";
        };
    }

    public static String swingStyleLabel() {
        return switch (swingStyle) {
            case 1 -> "\u041f\u043b\u0430\u0432\u043d\u044b\u0439";
            case 2 -> "\u041c\u043e\u0449\u043d\u044b\u0439";
            case 3 -> "\u041a\u0440\u0443\u0433\u043e\u0432\u043e\u0439";
            case 4 -> "\u0411\u043e\u043a\u043e\u0432\u043e\u0439 Slap";
            case 5 -> "Flip-\u0443\u0434\u0430\u0440";
            case 6 -> "\u041a\u043e\u043c\u043f\u0430\u043a\u0442 360";
            default -> "\u0412\u0430\u043d\u0438\u043b\u044c";
        };
    }

    public static String jumpCircleStyleLabel() {
        return switch (jumpCircleStyle) {
            case 1 -> "\u0414\u0432\u043e\u0439\u043d\u043e\u0435 \u043a\u043e\u043b\u044c\u0446\u043e";
            case 2 -> "\u0428\u0435\u0441\u0442\u0438\u0443\u0433\u043e\u043b\u044c\u043d\u0438\u043a";
            case 3 -> "\u041f\u0443\u043b\u044c\u0441-\u0433\u0440\u0430\u0434\u0438\u0435\u043d\u0442";
            default -> "\u0412\u043e\u043b\u043d\u0430 \u043a\u0438\u0442\u0430";
        };
    }

    public static String hitParticlesStyleLabel() {
        return switch (hitParticlesStyle) {
            case 1 -> "\u0420\u043e\u043c\u0431\u044b-\u0437\u0432\u0451\u0437\u0434\u044b";
            case 2 -> "\u041f\u0443\u0437\u044b\u0440\u044c\u043a\u0438";
            case 3 -> "\u041d\u0435\u043e\u043d-\u0432\u0441\u043f\u044b\u0448\u043a\u0430";
            default -> "\u0418\u0441\u043a\u0440\u044b \u043a\u0438\u0442\u0430";
        };
    }

    public static String worldParticlesStyleLabel() {
        return switch (worldParticlesStyle) {
            case 1 -> "\u0421\u043d\u0435\u0436\u0438\u043d\u043a\u0438";
            case 2 -> "\u0418\u0441\u043a\u0440\u044b";
            case 3 -> "\u041f\u044b\u043b\u044c \u0441\u0432\u0435\u0442\u0430";
            default -> "\u041f\u0443\u0437\u044b\u0440\u044c\u043a\u0438 \u043a\u0438\u0442\u0430";
        };
    }

    public static String crosshairStyleLabel() {
        return switch (crosshairStyle) {
            case 1 -> "\u0422\u043e\u0447\u043a\u0430";
            case 2 -> "\u041a\u043e\u043b\u044c\u0446\u043e";
            case 3 -> "\u041a\u0438\u0442-\u0440\u043e\u043c\u0431";
            case 4 -> "T-\u043f\u0440\u0438\u0446\u0435\u043b";
            default -> "\u041a\u0440\u0435\u0441\u0442";
        };
    }

    public static String hotbarStyleLabel() {
        return switch (hotbarStyle) {
            case 1 -> "\u041d\u0435\u043e\u043d-\u0440\u0430\u043c\u043a\u0430";
            case 2 -> "\u041c\u0438\u043d\u0438\u043c\u0430\u043b";
            default -> "\u0421\u0442\u0435\u043a\u043b\u043e \u041a\u0438\u0442";
        };
    }

    public static String watermarkStyleLabel() {
        return switch (watermarkStyle) {
            case 1 -> "\u0413\u0440\u0430\u0434\u0438\u0435\u043d\u0442 \u041a\u0438\u0442";
            case 2 -> "\u041c\u0438\u043d\u0438\u043c\u0430\u043b";
            default -> "\u041a\u043b\u0430\u0441\u0441\u0438\u043a \u041a\u0438\u0442";
        };
    }

    public static String feetAuraStyleLabel() {
        return switch (feetAuraStyle) {
            case 1 -> "\u0417\u0432\u0435\u0437\u0434\u0430";
            case 2 -> "\u0414\u0432\u043e\u0439\u043d\u043e\u0439 \u043a\u043e\u043d\u0442\u0443\u0440";
            default -> "\u041a\u0438\u0442-\u043c\u0430\u043d\u0434\u0430\u043b\u0430";
        };
    }

    public static void cycleWeather() {
        customWeatherMode = (customWeatherMode + 1) % 5;
        StorageClusterMod.saveConfig();
    }

    public static void cycleTime() {
        customTimeMode = (customTimeMode + 1) % 6;
        StorageClusterMod.saveConfig();
    }

    public static void cycleFogMode() {
        noFogEnabled = (customFogMode = (customFogMode + 1) % 4) == 1;
        StorageClusterMod.saveConfig();
    }

    public static void cycleSkyMode() {
        customSkyMode = (customSkyMode + 1) % 3;
        StorageClusterMod.saveConfig();
    }

    public static void cycleSwingStyle() {
        swingStyle = (swingStyle + 1) % 7;
        StorageClusterMod.saveConfig();
    }

    public static void cycleJumpCircleStyle() {
        jumpCircleStyle = (jumpCircleStyle + 1) % 4;
        StorageClusterMod.saveConfig();
    }

    public static void cycleHitParticlesStyle() {
        hitParticlesStyle = (hitParticlesStyle + 1) % 4;
        StorageClusterMod.saveConfig();
    }

    public static void cycleWorldParticlesStyle() {
        worldParticlesStyle = (worldParticlesStyle + 1) % 4;
        StorageClusterMod.saveConfig();
    }

    public static void cycleCrosshairStyle() {
        crosshairStyle = (crosshairStyle + 1) % 5;
        StorageClusterMod.saveConfig();
    }

    public static void cycleHotbarStyle() {
        hotbarStyle = (hotbarStyle + 1) % 3;
        StorageClusterMod.saveConfig();
    }

    public static void cycleWatermarkStyle() {
        watermarkStyle = (watermarkStyle + 1) % 3;
        StorageClusterMod.saveConfig();
    }

    public static void cycleFeetAuraStyle() {
        feetAuraStyle = (feetAuraStyle + 1) % 3;
        StorageClusterMod.saveConfig();
    }

    public static void loadConfig() {
        if (!Files.exists(CONFIG_PATH, new LinkOption[0])) {
            StorageClusterMod.saveConfig();
            return;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(CONFIG_PATH, new OpenOption[0]);){
            props.load(in);
            StorageClusterMod.applyProperties(props);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public static void applyProperties(Properties props) {
            cooldownsEnabled = StorageClusterMod.parseBool(props, "cooldownsEnabled", true);
            onlyActiveCooldowns = StorageClusterMod.parseBool(props, "onlyActiveCooldowns", false);
            buffsEnabled = StorageClusterMod.parseBool(props, "buffsEnabled", true);
            armorHudEnabled = StorageClusterMod.parseBool(props, "armorHudEnabled", true);
            teammateArmorEnabled = StorageClusterMod.parseBool(props, "teammateArmorEnabled", true);
            eventsHudEnabled = StorageClusterMod.parseBool(props, "eventsHudEnabled", true);
            pvpCounterEnabled = StorageClusterMod.parseBool(props, "pvpCounterEnabled", true);
            watermarkEnabled = StorageClusterMod.parseBool(props, "watermarkEnabled", true);
            hpHudEnabled = StorageClusterMod.parseBool(props, "hpHudEnabled", true);
            keystrokesEnabled = StorageClusterMod.parseBool(props, "keystrokesEnabled", true);
            coordsHudEnabled = StorageClusterMod.parseBool(props, "coordsHudEnabled", true);
            coordsShowBiome = StorageClusterMod.parseBool(props, "coordsShowBiome", true);
            targetHudEnabled = StorageClusterMod.parseBool(props, "targetHudEnabled", true);
            targetHudShowFace = StorageClusterMod.parseBool(props, "targetHudShowFace", true);
            sessionHudEnabled = StorageClusterMod.parseBool(props, "sessionHudEnabled", true);
            comboHudEnabled = StorageClusterMod.parseBool(props, "comboHudEnabled", true);
            offhandHudEnabled = StorageClusterMod.parseBool(props, "offhandHudEnabled", true);
            arrayListHudEnabled = StorageClusterMod.parseBool(props, "arrayListHudEnabled", true);
            tpsInSessionEnabled = StorageClusterMod.parseBool(props, "tpsInSessionEnabled", true);
            bindsEnabled = StorageClusterMod.parseBool(props, "bindsEnabled", true);
            smoothUiEnabled = StorageClusterMod.parseBool(props, "smoothUiEnabled", true);
            speedLinesEnabled = StorageClusterMod.parseBool(props, "speedLinesEnabled", false);
            toggleSprintEnabled = StorageClusterMod.parseBool(props, "toggleSprintEnabled", false);
            zoomSensScaleEnabled = StorageClusterMod.parseBool(props, "zoomSensScaleEnabled", true);
            pvpCounterFullEnabled = StorageClusterMod.parseBool(props, "pvpCounterFullEnabled", false);
            watermarkStyle = Math.max(0, Math.min(2, StorageClusterMod.parseInt(props, "watermarkStyle", 0)));
            notificationsEnabled = StorageClusterMod.parseBool(props, "notificationsEnabled", true);
            totemAlertEnabled = StorageClusterMod.parseBool(props, "totemAlertEnabled", true);
            cooldownReadyToastEnabled = StorageClusterMod.parseBool(props, "cooldownReadyToastEnabled", true);
            hitmarkerEnabled = StorageClusterMod.parseBool(props, "hitmarkerEnabled", true);
            hitSoundEnabled = StorageClusterMod.parseBool(props, "hitSoundEnabled", true);
            eatProgressEnabled = StorageClusterMod.parseBool(props, "eatProgressEnabled", true);
            damageVignetteEnabled = StorageClusterMod.parseBool(props, "damageVignetteEnabled", true);
            lowHpPulseEnabled = StorageClusterMod.parseBool(props, "lowHpPulseEnabled", true);
            menuSoundsEnabled = StorageClusterMod.parseBool(props, "menuSoundsEnabled", true);
            lowArmorAlertEnabled = StorageClusterMod.parseBool(props, "lowArmorAlertEnabled", true);
            auctionHelperEnabled = StorageClusterMod.parseBool(props, "auctionHelperEnabled", true);
            hideVanillaEffectsEnabled = StorageClusterMod.parseBool(props, "hideVanillaEffectsEnabled", false);
            hideScoreboardEnabled = StorageClusterMod.parseBool(props, "hideScoreboardEnabled", false);
            transparentChatBgEnabled = StorageClusterMod.parseBool(props, "transparentChatBgEnabled", false);
            hudAlpha = StorageClusterMod.parseFloat(props, "hudAlpha", 0.8f, 0.35f, 0.95f);
            cooldownsX = StorageClusterMod.parseInt(props, "cooldownsX", 10);
            cooldownsY = StorageClusterMod.parseInt(props, "cooldownsY", 34);
            buffsX = StorageClusterMod.parseInt(props, "buffsX", 10);
            buffsY = StorageClusterMod.parseInt(props, "buffsY", 134);
            armorX = StorageClusterMod.parseInt(props, "armorX", 10);
            armorY = StorageClusterMod.parseInt(props, "armorY", 212);
            teammateArmorX = StorageClusterMod.parseInt(props, "teammateArmorX", 10);
            teammateArmorY = StorageClusterMod.parseInt(props, "teammateArmorY", 264);
            eventsX = StorageClusterMod.parseInt(props, "eventsX", 180);
            eventsY = StorageClusterMod.parseInt(props, "eventsY", 10);
            pvpCounterX = StorageClusterMod.parseInt(props, "pvpCounterX", 180);
            pvpCounterY = StorageClusterMod.parseInt(props, "pvpCounterY", 92);
            watermarkX = StorageClusterMod.parseInt(props, "watermarkX", 10);
            watermarkY = StorageClusterMod.parseInt(props, "watermarkY", 10);
            hpHudX = StorageClusterMod.parseInt(props, "hpHudX", 180);
            hpHudY = StorageClusterMod.parseInt(props, "hpHudY", 148);
            keystrokesX = StorageClusterMod.parseInt(props, "keystrokesX", 10);
            keystrokesY = StorageClusterMod.parseInt(props, "keystrokesY", 316);
            coordsHudX = StorageClusterMod.parseInt(props, "coordsHudX", 180);
            coordsHudY = StorageClusterMod.parseInt(props, "coordsHudY", 170);
            targetHudX = StorageClusterMod.parseInt(props, "targetHudX", 340);
            targetHudY = StorageClusterMod.parseInt(props, "targetHudY", 148);
            sessionHudX = StorageClusterMod.parseInt(props, "sessionHudX", 180);
            sessionHudY = StorageClusterMod.parseInt(props, "sessionHudY", 192);
            comboHudX = StorageClusterMod.parseInt(props, "comboHudX", 340);
            comboHudY = StorageClusterMod.parseInt(props, "comboHudY", 190);
            arrayListHudX = StorageClusterMod.parseInt(props, "arrayListHudX", -1);
            arrayListHudY = StorageClusterMod.parseInt(props, "arrayListHudY", 10);
            cooldownsScale = StorageClusterMod.parseFloat(props, "cooldownsScale", 1.0f, 0.5f, 1.75f);
            buffsScale = StorageClusterMod.parseFloat(props, "buffsScale", 1.0f, 0.5f, 1.75f);
            armorScale = StorageClusterMod.parseFloat(props, "armorScale", 1.0f, 0.5f, 1.75f);
            teammateArmorScale = StorageClusterMod.parseFloat(props, "teammateArmorScale", 1.0f, 0.5f, 1.75f);
            eventsScale = StorageClusterMod.parseFloat(props, "eventsScale", 1.0f, 0.5f, 1.75f);
            pvpCounterScale = StorageClusterMod.parseFloat(props, "pvpCounterScale", 1.0f, 0.5f, 1.75f);
            watermarkScale = StorageClusterMod.parseFloat(props, "watermarkScale", 1.0f, 0.5f, 1.75f);
            hpHudScale = StorageClusterMod.parseFloat(props, "hpHudScale", 1.0f, 0.5f, 1.75f);
            keystrokesScale = StorageClusterMod.parseFloat(props, "keystrokesScale", 1.0f, 0.5f, 1.75f);
            coordsHudScale = StorageClusterMod.parseFloat(props, "coordsHudScale", 1.0f, 0.5f, 1.75f);
            targetHudScale = StorageClusterMod.parseFloat(props, "targetHudScale", 1.0f, 0.5f, 1.75f);
            sessionHudScale = StorageClusterMod.parseFloat(props, "sessionHudScale", 1.0f, 0.5f, 1.75f);
            comboHudScale = StorageClusterMod.parseFloat(props, "comboHudScale", 1.0f, 0.5f, 1.75f);
            arrayListHudScale = StorageClusterMod.parseFloat(props, "arrayListHudScale", 1.0f, 0.5f, 1.75f);
            themeMode = Math.max(0, Math.min(6, StorageClusterMod.parseInt(props, "themeMode", 0)));
            customHue = StorageClusterMod.parseFloat(props, "customHue", 205.0f, 0.0f, 360.0f);
            customSat = StorageClusterMod.parseFloat(props, "customSat", 0.85f, 0.2f, 1.0f);
            customBri = StorageClusterMod.parseFloat(props, "customBri", 0.98f, 0.4f, 1.0f);
            cardStyle = Math.max(0, Math.min(3, StorageClusterMod.parseInt(props, "cardStyle", 0)));
            cardRadius = Math.max(0, Math.min(8, StorageClusterMod.parseInt(props, "cardRadius", 5)));
            menuGlowEnabled = StorageClusterMod.parseBool(props, "menuGlowEnabled", true);
            menuAnimEnabled = StorageClusterMod.parseBool(props, "menuAnimEnabled", true);
            chinaHatEnabled = StorageClusterMod.parseBool(props, "chinaHatEnabled", true);
            chinaHatHeight = StorageClusterMod.parseFloat(props, "chinaHatHeight", 0.32f, 0.15f, 0.6f);
            chinaHatRadius = StorageClusterMod.parseFloat(props, "chinaHatRadius", 0.62f, 0.4f, 0.95f);
            chinaHatAlpha = StorageClusterMod.parseFloat(props, "chinaHatAlpha", 0.82f, 0.3f, 1.0f);
            chinaHatRotate = StorageClusterMod.parseBool(props, "chinaHatRotate", true);
            chinaHatTeammates = StorageClusterMod.parseBool(props, "chinaHatTeammates", true);
            jumpCirclesEnabled = StorageClusterMod.parseBool(props, "jumpCirclesEnabled", true);
            jumpCircleStyle = Math.max(0, Math.min(3, StorageClusterMod.parseInt(props, "jumpCircleStyle", 0)));
            jumpCircleRadius = StorageClusterMod.parseFloat(props, "jumpCircleRadius", 1.25f, 0.6f, 2.4f);
            jumpCircleSpeed = StorageClusterMod.parseFloat(props, "jumpCircleSpeed", 1.15f, 0.5f, 2.5f);
            jumpCircleThickness = StorageClusterMod.parseFloat(props, "jumpCircleThickness", 0.12f, 0.04f, 0.28f);
            trailsEnabled = StorageClusterMod.parseBool(props, "trailsEnabled", false);
            trailsOnlyThirdPerson = StorageClusterMod.parseBool(props, "trailsOnlyThirdPerson", true);
            trailsLength = Math.max(10, Math.min(80, StorageClusterMod.parseInt(props, "trailsLength", 34)));
            trailsHeight = StorageClusterMod.parseFloat(props, "trailsHeight", 0.65f, 0.15f, 1.7f);
            trailsAlpha = StorageClusterMod.parseFloat(props, "trailsAlpha", 0.72f, 0.25f, 1.0f);
            orbitCrystalsEnabled = StorageClusterMod.parseBool(props, "orbitCrystalsEnabled", false);
            orbitCrystalsCount = Math.max(2, Math.min(8, StorageClusterMod.parseInt(props, "orbitCrystalsCount", 4)));
            orbitCrystalsRadius = StorageClusterMod.parseFloat(props, "orbitCrystalsRadius", 0.82f, 0.5f, 1.35f);
            orbitCrystalsSpeed = StorageClusterMod.parseFloat(props, "orbitCrystalsSpeed", 1.25f, 0.4f, 3.0f);
            haloEnabled = StorageClusterMod.parseBool(props, "haloEnabled", false);
            haloRadius = StorageClusterMod.parseFloat(props, "haloRadius", 0.44f, 0.25f, 0.8f);
            haloHeight = StorageClusterMod.parseFloat(props, "haloHeight", 0.24f, 0.1f, 0.55f);
            haloSpeed = StorageClusterMod.parseFloat(props, "haloSpeed", 1.25f, 0.3f, 3.0f);
            feetAuraEnabled = StorageClusterMod.parseBool(props, "feetAuraEnabled", false);
            feetAuraStyle = Math.max(0, Math.min(2, StorageClusterMod.parseInt(props, "feetAuraStyle", 0)));
            feetAuraRadius = StorageClusterMod.parseFloat(props, "feetAuraRadius", 0.85f, 0.45f, 1.6f);
            feetAuraSpeed = StorageClusterMod.parseFloat(props, "feetAuraSpeed", 1.0f, 0.3f, 3.0f);
            hitParticlesEnabled = StorageClusterMod.parseBool(props, "hitParticlesEnabled", true);
            hitParticlesStyle = Math.max(0, Math.min(3, StorageClusterMod.parseInt(props, "hitParticlesStyle", 0)));
            hitParticlesCount = Math.max(4, Math.min(30, StorageClusterMod.parseInt(props, "hitParticlesCount", 14)));
            hitParticlesSpeed = StorageClusterMod.parseFloat(props, "hitParticlesSpeed", 1.05f, 0.4f, 2.2f);
            hitParticlesSize = StorageClusterMod.parseFloat(props, "hitParticlesSize", 1.0f, 0.4f, 2.0f);
            customHitColorEnabled = StorageClusterMod.parseBool(props, "customHitColorEnabled", false);
            hitColorIntensity = StorageClusterMod.parseFloat(props, "hitColorIntensity", 0.75f, 0.25f, 1.0f);
            blurEnabled = StorageClusterMod.parseBool(props, "blurEnabled", false);
            menuWhaleBgEnabled = StorageClusterMod.parseBool(props, "menuWhaleBgEnabled", true);
            lowFireEnabled = StorageClusterMod.parseBool(props, "lowFireEnabled", true);
            lowFireHeight = StorageClusterMod.parseFloat(props, "lowFireHeight", -0.32f, -0.55f, 0.0f);
            noHurtCamEnabled = StorageClusterMod.parseBool(props, "noHurtCamEnabled", true);
            fullBrightEnabled = StorageClusterMod.parseBool(props, "fullBrightEnabled", false);
            zoomEnabled = StorageClusterMod.parseBool(props, "zoomEnabled", true);
            zoomFovFactor = StorageClusterMod.parseFloat(props, "zoomFovFactor", 0.28f, 0.12f, 0.55f);
            zoomSmoothness = StorageClusterMod.parseFloat(props, "zoomSmoothness", 0.22f, 0.08f, 0.55f);
            numericEnchantsEnabled = StorageClusterMod.parseBool(props, "numericEnchantsEnabled", true);
            freelookEnabled = StorageClusterMod.parseBool(props, "freelookEnabled", true);
            selfNameTagEnabled = StorageClusterMod.parseBool(props, "selfNameTagEnabled", true);
            aspectRatioEnabled = StorageClusterMod.parseBool(props, "aspectRatioEnabled", false);
            aspectRatioValue = StorageClusterMod.parseFloat(props, "aspectRatioValue", 1.2f, 0.65f, 1.65f);
            viewBobbingEnabled = StorageClusterMod.parseBool(props, "viewBobbingEnabled", true);
            customCrosshairEnabled = StorageClusterMod.parseBool(props, "customCrosshairEnabled", true);
            crosshairStyle = Math.max(0, Math.min(4, StorageClusterMod.parseInt(props, "crosshairStyle", 0)));
            crosshairSize = Math.max(2, Math.min(10, StorageClusterMod.parseInt(props, "crosshairSize", 4)));
            crosshairGap = Math.max(0, Math.min(6, StorageClusterMod.parseInt(props, "crosshairGap", 2)));
            crosshairThickness = Math.max(1, Math.min(3, StorageClusterMod.parseInt(props, "crosshairThickness", 1)));
            crosshairDot = StorageClusterMod.parseBool(props, "crosshairDot", true);
            crosshairOutline = StorageClusterMod.parseBool(props, "crosshairOutline", true);
            crosshairDynamic = StorageClusterMod.parseBool(props, "crosshairDynamic", true);
            crosshairAttackBar = StorageClusterMod.parseBool(props, "crosshairAttackBar", true);
            customHotbarEnabled = StorageClusterMod.parseBool(props, "customHotbarEnabled", true);
            hotbarStyle = Math.max(0, Math.min(2, StorageClusterMod.parseInt(props, "hotbarStyle", 0)));
            smoothHotbarEnabled = StorageClusterMod.parseBool(props, "smoothHotbarEnabled", true);
            holyAssistantEnabled = StorageClusterMod.parseBool(props, "holyAssistantEnabled", false);
            holyAssistantX = StorageClusterMod.parseInt(props, "holyAssistantX", -1);
            holyAssistantY = StorageClusterMod.parseInt(props, "holyAssistantY", -1);
            viewModelEnabled = StorageClusterMod.parseBool(props, "viewModelEnabled", false);
            lowShieldEnabled = StorageClusterMod.parseBool(props, "lowShieldEnabled", true);
            lowShieldOffset = StorageClusterMod.parseFloat(props, "lowShieldOffset", -0.14f, -0.3f, 0.0f);
            noEquipAnimEnabled = StorageClusterMod.parseBool(props, "noEquipAnimEnabled", false);
            handX = StorageClusterMod.parseFloat(props, "handX", 0.0f, -0.8f, 0.8f);
            handY = StorageClusterMod.parseFloat(props, "handY", 0.0f, -0.8f, 0.8f);
            handZ = StorageClusterMod.parseFloat(props, "handZ", 0.0f, -0.8f, 0.8f);
            handRotX = StorageClusterMod.parseFloat(props, "handRotX", 0.0f, -90.0f, 90.0f);
            handRotY = StorageClusterMod.parseFloat(props, "handRotY", 0.0f, -90.0f, 90.0f);
            handRotZ = StorageClusterMod.parseFloat(props, "handRotZ", 0.0f, -90.0f, 90.0f);
            handScale = StorageClusterMod.parseFloat(props, "handScale", 1.0f, 0.35f, 1.4f);
            offHandX = StorageClusterMod.parseFloat(props, "offHandX", 0.0f, -0.8f, 0.8f);
            offHandY = StorageClusterMod.parseFloat(props, "offHandY", 0.0f, -0.8f, 0.8f);
            offHandZ = StorageClusterMod.parseFloat(props, "offHandZ", 0.0f, -0.8f, 0.8f);
            offHandScale = StorageClusterMod.parseFloat(props, "offHandScale", 1.0f, 0.35f, 1.4f);
            swingStyle = Math.max(0, Math.min(6, StorageClusterMod.parseInt(props, "swingStyle", 0)));
            swingSpeed = StorageClusterMod.parseFloat(props, "swingSpeed", 1.0f, 0.45f, 2.0f);
            optimizeParticlesEnabled = StorageClusterMod.parseBool(props, "optimizeParticlesEnabled", true);
            noEntityShadowsEnabled = StorageClusterMod.parseBool(props, "noEntityShadowsEnabled", false);
            hideWeatherEnabled = StorageClusterMod.parseBool(props, "hideWeatherEnabled", false);
            hideCloudsEnabled = StorageClusterMod.parseBool(props, "hideCloudsEnabled", false);
            noGlintEnabled = StorageClusterMod.parseBool(props, "noGlintEnabled", false);
            unfocusedFpsLimitEnabled = StorageClusterMod.parseBool(props, "unfocusedFpsLimitEnabled", true);
            noBlockBreakParticlesEnabled = StorageClusterMod.parseBool(props, "noBlockBreakParticlesEnabled", true);
            noExplosionParticlesEnabled = StorageClusterMod.parseBool(props, "noExplosionParticlesEnabled", true);
            noFogEnabled = StorageClusterMod.parseBool(props, "noFogEnabled", false);
            customFogMode = Math.max(0, Math.min(3, StorageClusterMod.parseInt(props, "customFogMode", noFogEnabled ? 1 : 0)));
            if (noFogEnabled && customFogMode == 0) {
                customFogMode = 1;
            }
            fogDistanceScale = StorageClusterMod.parseFloat(props, "fogDistanceScale", 1.0f, 0.35f, 2.5f);
            noBeaconBeamsEnabled = StorageClusterMod.parseBool(props, "noBeaconBeamsEnabled", false);
            hideDistantSignsEnabled = StorageClusterMod.parseBool(props, "hideDistantSignsEnabled", false);
            customWeatherMode = Math.max(0, Math.min(4, StorageClusterMod.parseInt(props, "customWeatherMode", 0)));
            customTimeMode = Math.max(0, Math.min(5, StorageClusterMod.parseInt(props, "customTimeMode", 0)));
            customTimeTicks = Math.max(0, Math.min(24000, StorageClusterMod.parseInt(props, "customTimeTicks", 6000)));
            customSkyEnabled = StorageClusterMod.parseBool(props, "customSkyEnabled", false);
            customSkyMode = Math.max(0, Math.min(2, StorageClusterMod.parseInt(props, "customSkyMode", 0)));
            brightStarsEnabled = StorageClusterMod.parseBool(props, "brightStarsEnabled", true);
            worldParticlesEnabled = StorageClusterMod.parseBool(props, "worldParticlesEnabled", false);
            worldParticlesStyle = Math.max(0, Math.min(3, StorageClusterMod.parseInt(props, "worldParticlesStyle", 0)));
            worldParticlesCount = Math.max(15, Math.min(180, StorageClusterMod.parseInt(props, "worldParticlesCount", 65)));
            worldParticlesSpeed = StorageClusterMod.parseFloat(props, "worldParticlesSpeed", 0.85f, 0.3f, 2.2f);
            worldParticlesSize = StorageClusterMod.parseFloat(props, "worldParticlesSize", 1.0f, 0.4f, 2.0f);
            blockOverlayEnabled = StorageClusterMod.parseBool(props, "blockOverlayEnabled", true);
            blockOverlayFill = StorageClusterMod.parseBool(props, "blockOverlayFill", true);
            blockOverlayFillAlpha = StorageClusterMod.parseFloat(props, "blockOverlayFillAlpha", 0.16f, 0.04f, 0.45f);
            blockOverlayPulse = StorageClusterMod.parseBool(props, "blockOverlayPulse", true);
            customFontEnabled = StorageClusterMod.parseBool(props, "customFontEnabled", true);
            useProgressEnabled = StorageClusterMod.parseBool(props, "useProgressEnabled", true);
            customArmorEnchantEnabled = StorageClusterMod.parseBool(props, "customArmorEnchantEnabled", true);
            customArmorEnchantStyle = Math.max(0, Math.min(6, StorageClusterMod.parseInt(props, "customArmorEnchantStyle", 1)));
            armorDurabilityBlinkEnabled = StorageClusterMod.parseBool(props, "armorDurabilityBlinkEnabled", true);
            armorDurabilityBlinkSelfOnly = StorageClusterMod.parseBool(props, "armorDurabilityBlinkSelfOnly", true);
            armorDurabilityBlinkSpeed = StorageClusterMod.parseFloat(props, "armorDurabilityBlinkSpeed", 1.0f, 0.5f, 2.5f);
            holyWorldLegitMode = StorageClusterMod.parseBool(props, "holyWorldLegitMode", true);
            fastStartupEnabled = StorageClusterMod.parseBool(props, "fastStartupEnabled", true);
            fpsStabilizerEnabled = StorageClusterMod.parseBool(props, "fpsStabilizerEnabled", true);
            maxParticlesPerSec = Math.max(40, Math.min(600, StorageClusterMod.parseInt(props, "maxParticlesPerSec", 180)));
            entityCullDistance = Math.max(12, Math.min(64, StorageClusterMod.parseInt(props, "entityCullDistance", 32)));
            cullDistantBlockEntitiesEnabled = StorageClusterMod.parseBool(props, "cullDistantBlockEntitiesEnabled", true);
            blockEntityCullDistance = Math.max(10, Math.min(64, StorageClusterMod.parseInt(props, "blockEntityCullDistance", 28)));
            hideFirstPersonPotionParticles = StorageClusterMod.parseBool(props, "hideFirstPersonPotionParticles", true);
            critIndicatorEnabled = StorageClusterMod.parseBool(props, "critIndicatorEnabled", true);
            lowTotemHudEnabled = StorageClusterMod.parseBool(props, "lowTotemHudEnabled", true);
            combatTimerEnabled = StorageClusterMod.parseBool(props, "combatTimerEnabled", true);
            scoreboardCustomEnabled = StorageClusterMod.parseBool(props, "scoreboardCustomEnabled", true);
            scoreboardX = StorageClusterMod.parseInt(props, "scoreboardX", -1);
            scoreboardY = StorageClusterMod.parseInt(props, "scoreboardY", -1);
            scoreboardScale = StorageClusterMod.parseFloat(props, "scoreboardScale", 1.0f, 0.5f, 1.75f);
            menuX = StorageClusterMod.parseInt(props, "menuX", -1);
            menuY = StorageClusterMod.parseInt(props, "menuY", -1);
            menuW = Math.max(410, Math.min(720, StorageClusterMod.parseInt(props, "menuW", 544)));
            menuH = Math.max(245, Math.min(440, StorageClusterMod.parseInt(props, "menuH", 332)));
            replayEnabled = StorageClusterMod.parseBool(props, "replayEnabled", true);
            replayIntervalMinutes = Math.max(1, Math.min(30, StorageClusterMod.parseInt(props, "replayIntervalMinutes", 10)));
            replayDurationSeconds = Math.max(10, Math.min(60, StorageClusterMod.parseInt(props, "replayDurationSeconds", 30)));
            replayFps = Math.max(8, Math.min(20, StorageClusterMod.parseInt(props, "replayFps", 12)));
            replayDownscale = Math.max(2, Math.min(4, StorageClusterMod.parseInt(props, "replayDownscale", 2)));
            replayMaxClips = Math.max(2, Math.min(20, StorageClusterMod.parseInt(props, "replayMaxClips", 6)));
            String prof = props.getProperty("activeProfileName");
            if (prof != null && !prof.isBlank()) {
                activeProfileName = prof.trim();
            }
            teammateNames.clear();
            String rawTeam = props.getProperty("teammates", "");
            for (String part : rawTeam.split(",")) {
                String trimmed = part.trim().toLowerCase(Locale.ROOT);
                if (trimmed.isEmpty()) continue;
                teammateNames.add(trimmed);
            }
            StorageClusterMod.enforceHolyWorldCompliance();
    }

    public static void saveConfig() {
        StorageClusterMod.enforceHolyWorldCompliance();
        Properties props = StorageClusterMod.snapshotProperties();
        try {
            Files.createDirectories(CONFIG_PATH.getParent(), new FileAttribute[0]);
            try (OutputStream out = Files.newOutputStream(CONFIG_PATH, new OpenOption[0]);){
                props.store(out, "STV0l VIZUAL Configuration");
            }
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public static Properties snapshotProperties() {
        Properties props = new Properties();
        props.setProperty("cooldownsEnabled", Boolean.toString(cooldownsEnabled));
        props.setProperty("onlyActiveCooldowns", Boolean.toString(onlyActiveCooldowns));
        props.setProperty("buffsEnabled", Boolean.toString(buffsEnabled));
        props.setProperty("armorHudEnabled", Boolean.toString(armorHudEnabled));
        props.setProperty("teammateArmorEnabled", Boolean.toString(teammateArmorEnabled));
        props.setProperty("eventsHudEnabled", Boolean.toString(eventsHudEnabled));
        props.setProperty("pvpCounterEnabled", Boolean.toString(pvpCounterEnabled));
        props.setProperty("watermarkEnabled", Boolean.toString(watermarkEnabled));
        props.setProperty("hpHudEnabled", Boolean.toString(hpHudEnabled));
        props.setProperty("keystrokesEnabled", Boolean.toString(keystrokesEnabled));
        props.setProperty("coordsHudEnabled", Boolean.toString(coordsHudEnabled));
        props.setProperty("coordsShowBiome", Boolean.toString(coordsShowBiome));
        props.setProperty("targetHudEnabled", Boolean.toString(targetHudEnabled));
        props.setProperty("targetHudShowFace", Boolean.toString(targetHudShowFace));
        props.setProperty("sessionHudEnabled", Boolean.toString(sessionHudEnabled));
        props.setProperty("comboHudEnabled", Boolean.toString(comboHudEnabled));
        props.setProperty("offhandHudEnabled", Boolean.toString(offhandHudEnabled));
        props.setProperty("arrayListHudEnabled", Boolean.toString(arrayListHudEnabled));
        props.setProperty("tpsInSessionEnabled", Boolean.toString(tpsInSessionEnabled));
        props.setProperty("bindsEnabled", Boolean.toString(bindsEnabled));
        props.setProperty("smoothUiEnabled", Boolean.toString(smoothUiEnabled));
        props.setProperty("speedLinesEnabled", Boolean.toString(speedLinesEnabled));
        props.setProperty("toggleSprintEnabled", Boolean.toString(toggleSprintEnabled));
        props.setProperty("zoomSensScaleEnabled", Boolean.toString(zoomSensScaleEnabled));
        props.setProperty("pvpCounterFullEnabled", Boolean.toString(pvpCounterFullEnabled));
        props.setProperty("watermarkStyle", Integer.toString(watermarkStyle));
        props.setProperty("notificationsEnabled", Boolean.toString(notificationsEnabled));
        props.setProperty("totemAlertEnabled", Boolean.toString(totemAlertEnabled));
        props.setProperty("cooldownReadyToastEnabled", Boolean.toString(cooldownReadyToastEnabled));
        props.setProperty("hitmarkerEnabled", Boolean.toString(hitmarkerEnabled));
        props.setProperty("hitSoundEnabled", Boolean.toString(hitSoundEnabled));
        props.setProperty("eatProgressEnabled", Boolean.toString(eatProgressEnabled));
        props.setProperty("damageVignetteEnabled", Boolean.toString(damageVignetteEnabled));
        props.setProperty("lowHpPulseEnabled", Boolean.toString(lowHpPulseEnabled));
        props.setProperty("menuSoundsEnabled", Boolean.toString(menuSoundsEnabled));
        props.setProperty("lowArmorAlertEnabled", Boolean.toString(lowArmorAlertEnabled));
        props.setProperty("auctionHelperEnabled", Boolean.toString(auctionHelperEnabled));
        props.setProperty("hideVanillaEffectsEnabled", Boolean.toString(hideVanillaEffectsEnabled));
        props.setProperty("hideScoreboardEnabled", Boolean.toString(hideScoreboardEnabled));
        props.setProperty("transparentChatBgEnabled", Boolean.toString(transparentChatBgEnabled));
        props.setProperty("hudAlpha", Float.toString(hudAlpha));
        props.setProperty("cooldownsX", Integer.toString(cooldownsX));
        props.setProperty("cooldownsY", Integer.toString(cooldownsY));
        props.setProperty("buffsX", Integer.toString(buffsX));
        props.setProperty("buffsY", Integer.toString(buffsY));
        props.setProperty("armorX", Integer.toString(armorX));
        props.setProperty("armorY", Integer.toString(armorY));
        props.setProperty("teammateArmorX", Integer.toString(teammateArmorX));
        props.setProperty("teammateArmorY", Integer.toString(teammateArmorY));
        props.setProperty("eventsX", Integer.toString(eventsX));
        props.setProperty("eventsY", Integer.toString(eventsY));
        props.setProperty("pvpCounterX", Integer.toString(pvpCounterX));
        props.setProperty("pvpCounterY", Integer.toString(pvpCounterY));
        props.setProperty("watermarkX", Integer.toString(watermarkX));
        props.setProperty("watermarkY", Integer.toString(watermarkY));
        props.setProperty("hpHudX", Integer.toString(hpHudX));
        props.setProperty("hpHudY", Integer.toString(hpHudY));
        props.setProperty("keystrokesX", Integer.toString(keystrokesX));
        props.setProperty("keystrokesY", Integer.toString(keystrokesY));
        props.setProperty("coordsHudX", Integer.toString(coordsHudX));
        props.setProperty("coordsHudY", Integer.toString(coordsHudY));
        props.setProperty("targetHudX", Integer.toString(targetHudX));
        props.setProperty("targetHudY", Integer.toString(targetHudY));
        props.setProperty("sessionHudX", Integer.toString(sessionHudX));
        props.setProperty("sessionHudY", Integer.toString(sessionHudY));
        props.setProperty("comboHudX", Integer.toString(comboHudX));
        props.setProperty("comboHudY", Integer.toString(comboHudY));
        props.setProperty("arrayListHudX", Integer.toString(arrayListHudX));
        props.setProperty("arrayListHudY", Integer.toString(arrayListHudY));
        props.setProperty("cooldownsScale", Float.toString(cooldownsScale));
        props.setProperty("buffsScale", Float.toString(buffsScale));
        props.setProperty("armorScale", Float.toString(armorScale));
        props.setProperty("teammateArmorScale", Float.toString(teammateArmorScale));
        props.setProperty("eventsScale", Float.toString(eventsScale));
        props.setProperty("pvpCounterScale", Float.toString(pvpCounterScale));
        props.setProperty("watermarkScale", Float.toString(watermarkScale));
        props.setProperty("hpHudScale", Float.toString(hpHudScale));
        props.setProperty("keystrokesScale", Float.toString(keystrokesScale));
        props.setProperty("coordsHudScale", Float.toString(coordsHudScale));
        props.setProperty("targetHudScale", Float.toString(targetHudScale));
        props.setProperty("sessionHudScale", Float.toString(sessionHudScale));
        props.setProperty("comboHudScale", Float.toString(comboHudScale));
        props.setProperty("arrayListHudScale", Float.toString(arrayListHudScale));
        props.setProperty("themeMode", Integer.toString(themeMode));
        props.setProperty("customHue", Float.toString(customHue));
        props.setProperty("customSat", Float.toString(customSat));
        props.setProperty("customBri", Float.toString(customBri));
        props.setProperty("cardStyle", Integer.toString(cardStyle));
        props.setProperty("cardRadius", Integer.toString(cardRadius));
        props.setProperty("menuGlowEnabled", Boolean.toString(menuGlowEnabled));
        props.setProperty("menuAnimEnabled", Boolean.toString(menuAnimEnabled));
        props.setProperty("chinaHatEnabled", Boolean.toString(chinaHatEnabled));
        props.setProperty("chinaHatHeight", Float.toString(chinaHatHeight));
        props.setProperty("chinaHatRadius", Float.toString(chinaHatRadius));
        props.setProperty("chinaHatAlpha", Float.toString(chinaHatAlpha));
        props.setProperty("chinaHatRotate", Boolean.toString(chinaHatRotate));
        props.setProperty("chinaHatTeammates", Boolean.toString(chinaHatTeammates));
        props.setProperty("jumpCirclesEnabled", Boolean.toString(jumpCirclesEnabled));
        props.setProperty("jumpCircleStyle", Integer.toString(jumpCircleStyle));
        props.setProperty("jumpCircleRadius", Float.toString(jumpCircleRadius));
        props.setProperty("jumpCircleSpeed", Float.toString(jumpCircleSpeed));
        props.setProperty("jumpCircleThickness", Float.toString(jumpCircleThickness));
        props.setProperty("trailsEnabled", Boolean.toString(trailsEnabled));
        props.setProperty("trailsOnlyThirdPerson", Boolean.toString(trailsOnlyThirdPerson));
        props.setProperty("trailsLength", Integer.toString(trailsLength));
        props.setProperty("trailsHeight", Float.toString(trailsHeight));
        props.setProperty("trailsAlpha", Float.toString(trailsAlpha));
        props.setProperty("orbitCrystalsEnabled", Boolean.toString(orbitCrystalsEnabled));
        props.setProperty("orbitCrystalsCount", Integer.toString(orbitCrystalsCount));
        props.setProperty("orbitCrystalsRadius", Float.toString(orbitCrystalsRadius));
        props.setProperty("orbitCrystalsSpeed", Float.toString(orbitCrystalsSpeed));
        props.setProperty("haloEnabled", Boolean.toString(haloEnabled));
        props.setProperty("haloRadius", Float.toString(haloRadius));
        props.setProperty("haloHeight", Float.toString(haloHeight));
        props.setProperty("haloSpeed", Float.toString(haloSpeed));
        props.setProperty("feetAuraEnabled", Boolean.toString(feetAuraEnabled));
        props.setProperty("feetAuraStyle", Integer.toString(feetAuraStyle));
        props.setProperty("feetAuraRadius", Float.toString(feetAuraRadius));
        props.setProperty("feetAuraSpeed", Float.toString(feetAuraSpeed));
        props.setProperty("hitParticlesEnabled", Boolean.toString(hitParticlesEnabled));
        props.setProperty("hitParticlesStyle", Integer.toString(hitParticlesStyle));
        props.setProperty("hitParticlesCount", Integer.toString(hitParticlesCount));
        props.setProperty("hitParticlesSpeed", Float.toString(hitParticlesSpeed));
        props.setProperty("hitParticlesSize", Float.toString(hitParticlesSize));
        props.setProperty("customHitColorEnabled", Boolean.toString(customHitColorEnabled));
        props.setProperty("hitColorIntensity", Float.toString(hitColorIntensity));
        props.setProperty("blurEnabled", Boolean.toString(blurEnabled));
        props.setProperty("menuWhaleBgEnabled", Boolean.toString(menuWhaleBgEnabled));
        props.setProperty("lowFireEnabled", Boolean.toString(lowFireEnabled));
        props.setProperty("lowFireHeight", Float.toString(lowFireHeight));
        props.setProperty("noHurtCamEnabled", Boolean.toString(noHurtCamEnabled));
        props.setProperty("fullBrightEnabled", Boolean.toString(fullBrightEnabled));
        props.setProperty("zoomEnabled", Boolean.toString(zoomEnabled));
        props.setProperty("zoomFovFactor", Float.toString(zoomFovFactor));
        props.setProperty("zoomSmoothness", Float.toString(zoomSmoothness));
        props.setProperty("numericEnchantsEnabled", Boolean.toString(numericEnchantsEnabled));
        props.setProperty("freelookEnabled", Boolean.toString(freelookEnabled));
        props.setProperty("selfNameTagEnabled", Boolean.toString(selfNameTagEnabled));
        props.setProperty("aspectRatioEnabled", Boolean.toString(aspectRatioEnabled));
        props.setProperty("aspectRatioValue", Float.toString(aspectRatioValue));
        props.setProperty("viewBobbingEnabled", Boolean.toString(viewBobbingEnabled));
        props.setProperty("customCrosshairEnabled", Boolean.toString(customCrosshairEnabled));
        props.setProperty("crosshairStyle", Integer.toString(crosshairStyle));
        props.setProperty("crosshairSize", Integer.toString(crosshairSize));
        props.setProperty("crosshairGap", Integer.toString(crosshairGap));
        props.setProperty("crosshairThickness", Integer.toString(crosshairThickness));
        props.setProperty("crosshairDot", Boolean.toString(crosshairDot));
        props.setProperty("crosshairOutline", Boolean.toString(crosshairOutline));
        props.setProperty("crosshairDynamic", Boolean.toString(crosshairDynamic));
        props.setProperty("crosshairAttackBar", Boolean.toString(crosshairAttackBar));
        props.setProperty("customHotbarEnabled", Boolean.toString(customHotbarEnabled));
        props.setProperty("hotbarStyle", Integer.toString(hotbarStyle));
        props.setProperty("smoothHotbarEnabled", Boolean.toString(smoothHotbarEnabled));
        props.setProperty("holyAssistantEnabled", Boolean.toString(holyAssistantEnabled));
        props.setProperty("holyAssistantX", Integer.toString(holyAssistantX));
        props.setProperty("holyAssistantY", Integer.toString(holyAssistantY));
        props.setProperty("viewModelEnabled", Boolean.toString(viewModelEnabled));
        props.setProperty("lowShieldEnabled", Boolean.toString(lowShieldEnabled));
        props.setProperty("lowShieldOffset", Float.toString(lowShieldOffset));
        props.setProperty("noEquipAnimEnabled", Boolean.toString(noEquipAnimEnabled));
        props.setProperty("handX", Float.toString(handX));
        props.setProperty("handY", Float.toString(handY));
        props.setProperty("handZ", Float.toString(handZ));
        props.setProperty("handRotX", Float.toString(handRotX));
        props.setProperty("handRotY", Float.toString(handRotY));
        props.setProperty("handRotZ", Float.toString(handRotZ));
        props.setProperty("handScale", Float.toString(handScale));
        props.setProperty("offHandX", Float.toString(offHandX));
        props.setProperty("offHandY", Float.toString(offHandY));
        props.setProperty("offHandZ", Float.toString(offHandZ));
        props.setProperty("offHandScale", Float.toString(offHandScale));
        props.setProperty("swingStyle", Integer.toString(swingStyle));
        props.setProperty("swingSpeed", Float.toString(swingSpeed));
        props.setProperty("optimizeParticlesEnabled", Boolean.toString(optimizeParticlesEnabled));
        props.setProperty("noEntityShadowsEnabled", Boolean.toString(noEntityShadowsEnabled));
        props.setProperty("hideWeatherEnabled", Boolean.toString(hideWeatherEnabled));
        props.setProperty("hideCloudsEnabled", Boolean.toString(hideCloudsEnabled));
        props.setProperty("noGlintEnabled", Boolean.toString(noGlintEnabled));
        props.setProperty("unfocusedFpsLimitEnabled", Boolean.toString(unfocusedFpsLimitEnabled));
        props.setProperty("noBlockBreakParticlesEnabled", Boolean.toString(noBlockBreakParticlesEnabled));
        props.setProperty("noExplosionParticlesEnabled", Boolean.toString(noExplosionParticlesEnabled));
        props.setProperty("noFogEnabled", Boolean.toString(customFogMode == 1));
        props.setProperty("customFogMode", Integer.toString(customFogMode));
        props.setProperty("fogDistanceScale", Float.toString(fogDistanceScale));
        props.setProperty("noBeaconBeamsEnabled", Boolean.toString(noBeaconBeamsEnabled));
        props.setProperty("hideDistantSignsEnabled", Boolean.toString(hideDistantSignsEnabled));
        props.setProperty("customWeatherMode", Integer.toString(customWeatherMode));
        props.setProperty("customTimeMode", Integer.toString(customTimeMode));
        props.setProperty("customTimeTicks", Integer.toString(customTimeTicks));
        props.setProperty("customSkyEnabled", Boolean.toString(customSkyEnabled));
        props.setProperty("customSkyMode", Integer.toString(customSkyMode));
        props.setProperty("brightStarsEnabled", Boolean.toString(brightStarsEnabled));
        props.setProperty("worldParticlesEnabled", Boolean.toString(worldParticlesEnabled));
        props.setProperty("worldParticlesStyle", Integer.toString(worldParticlesStyle));
        props.setProperty("worldParticlesCount", Integer.toString(worldParticlesCount));
        props.setProperty("worldParticlesSpeed", Float.toString(worldParticlesSpeed));
        props.setProperty("worldParticlesSize", Float.toString(worldParticlesSize));
        props.setProperty("blockOverlayEnabled", Boolean.toString(blockOverlayEnabled));
        props.setProperty("blockOverlayFill", Boolean.toString(blockOverlayFill));
        props.setProperty("blockOverlayFillAlpha", Float.toString(blockOverlayFillAlpha));
        props.setProperty("blockOverlayPulse", Boolean.toString(blockOverlayPulse));
        props.setProperty("customFontEnabled", Boolean.toString(customFontEnabled));
        props.setProperty("useProgressEnabled", Boolean.toString(useProgressEnabled));
        props.setProperty("customArmorEnchantEnabled", Boolean.toString(customArmorEnchantEnabled));
        props.setProperty("customArmorEnchantStyle", Integer.toString(customArmorEnchantStyle));
        props.setProperty("armorDurabilityBlinkEnabled", Boolean.toString(armorDurabilityBlinkEnabled));
        props.setProperty("armorDurabilityBlinkSelfOnly", Boolean.toString(armorDurabilityBlinkSelfOnly));
        props.setProperty("armorDurabilityBlinkSpeed", Float.toString(armorDurabilityBlinkSpeed));
        props.setProperty("holyWorldLegitMode", Boolean.toString(holyWorldLegitMode));
        props.setProperty("fastStartupEnabled", Boolean.toString(fastStartupEnabled));
        props.setProperty("fpsStabilizerEnabled", Boolean.toString(fpsStabilizerEnabled));
        props.setProperty("maxParticlesPerSec", Integer.toString(maxParticlesPerSec));
        props.setProperty("entityCullDistance", Integer.toString(entityCullDistance));
        props.setProperty("cullDistantBlockEntitiesEnabled", Boolean.toString(cullDistantBlockEntitiesEnabled));
        props.setProperty("blockEntityCullDistance", Integer.toString(blockEntityCullDistance));
        props.setProperty("hideFirstPersonPotionParticles", Boolean.toString(hideFirstPersonPotionParticles));
        props.setProperty("critIndicatorEnabled", Boolean.toString(critIndicatorEnabled));
        props.setProperty("lowTotemHudEnabled", Boolean.toString(lowTotemHudEnabled));
        props.setProperty("combatTimerEnabled", Boolean.toString(combatTimerEnabled));
        props.setProperty("scoreboardCustomEnabled", Boolean.toString(scoreboardCustomEnabled));
        props.setProperty("scoreboardX", Integer.toString(scoreboardX));
        props.setProperty("scoreboardY", Integer.toString(scoreboardY));
        props.setProperty("scoreboardScale", Float.toString(scoreboardScale));
        props.setProperty("menuX", Integer.toString(menuX));
        props.setProperty("menuY", Integer.toString(menuY));
        props.setProperty("menuW", Integer.toString(menuW));
        props.setProperty("menuH", Integer.toString(menuH));
        props.setProperty("replayEnabled", Boolean.toString(replayEnabled));
        props.setProperty("replayIntervalMinutes", Integer.toString(replayIntervalMinutes));
        props.setProperty("replayDurationSeconds", Integer.toString(replayDurationSeconds));
        props.setProperty("replayFps", Integer.toString(replayFps));
        props.setProperty("replayDownscale", Integer.toString(replayDownscale));
        props.setProperty("replayMaxClips", Integer.toString(replayMaxClips));
        props.setProperty("activeProfileName", activeProfileName);
        props.setProperty("teammates", String.join((CharSequence)",", teammateNames));
        return props;
    }

    private static boolean parseBool(Properties props, String key, boolean def) {
        String val = props.getProperty(key);
        return val != null ? Boolean.parseBoolean(val) : def;
    }

    private static int parseInt(Properties props, String key, int def) {
        String val = props.getProperty(key);
        if (val == null) {
            return def;
        }
        try {
            return Integer.parseInt(val.trim());
        }
        catch (NumberFormatException e) {
            return def;
        }
    }

    private static float parseFloat(Properties props, String key, float def, float min, float max) {
        String val = props.getProperty(key);
        if (val == null) {
            return def;
        }
        try {
            float parsed = Float.parseFloat(val.trim());
            return Math.max(min, Math.min(max, parsed));
        }
        catch (NumberFormatException e) {
            return def;
        }
    }
}

