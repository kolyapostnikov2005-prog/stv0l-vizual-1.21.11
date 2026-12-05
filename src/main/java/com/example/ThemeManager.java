/*
 * Decompiled with CFR 0.152.
 */
package com.example;

import com.example.StorageClusterMod;
import java.awt.Color;

public final class ThemeManager {
    public static final int THEME_COUNT = 7;

    private ThemeManager() {
    }

    public static String themeLabel() {
        return switch (StorageClusterMod.themeMode) {
            case 1 -> "\u041b\u0435\u0434\u044f\u043d\u043e\u0439 \u043e\u043a\u0435\u0430\u043d";
            case 2 -> "\u041d\u0435\u043e\u043d\u043e\u0432\u044b\u0439 \u043a\u0438\u0442";
            case 3 -> "\u0418\u0437\u0443\u043c\u0440\u0443\u0434";
            case 4 -> "\u0424\u0438\u043e\u043b\u0435\u0442\u043e\u0432\u044b\u0439 \u043a\u0438\u0442";
            case 5 -> "\u0413\u043b\u0443\u0431\u043e\u043a\u0438\u0439 \u043a\u043e\u0441\u043c\u043e\u0441";
            case 6 -> "\u0421\u0432\u043e\u0439 \u0446\u0432\u0435\u0442 (RGB)";
            default -> "\u0421\u0438\u043d\u0438\u0439 \u043a\u0438\u0442";
        };
    }

    public static String cardStyleLabel() {
        return switch (StorageClusterMod.cardStyle) {
            case 1 -> "\u041d\u0435\u043e\u043d-\u043a\u043e\u043d\u0442\u0443\u0440";
            case 2 -> "\u041c\u0438\u043d\u0438\u043c\u0430\u043b";
            case 3 -> "\u0414\u0432\u043e\u0439\u043d\u0430\u044f \u0440\u0430\u043c\u043a\u0430";
            default -> "\u0421\u0442\u0435\u043a\u043b\u043e \u041a\u0438\u0442";
        };
    }

    public static void cycleTheme() {
        StorageClusterMod.themeMode = (StorageClusterMod.themeMode + 1) % 7;
        StorageClusterMod.saveConfig();
    }

    public static void cycleCardStyle() {
        StorageClusterMod.cardStyle = (StorageClusterMod.cardStyle + 1) % 4;
        StorageClusterMod.saveConfig();
    }

    public static int primaryArgb() {
        return switch (StorageClusterMod.themeMode) {
            case 1 -> -16612153;
            case 2 -> ThemeManager.oceanPulseArgb(0.0f);
            case 3 -> -15681151;
            case 4 -> -7643914;
            case 5 -> -12877066;
            case 6 -> ThemeManager.customPrimaryArgb();
            default -> -14845188;
        };
    }

    public static int accentArgb() {
        return switch (StorageClusterMod.themeMode) {
            case 1 -> -9967367;
            case 2 -> ThemeManager.oceanPulseArgb(0.25f);
            case 3 -> -13315175;
            case 4 -> -1292135;
            case 5 -> -5745161;
            case 6 -> ThemeManager.customAccentArgb();
            default -> -13058568;
        };
    }

    public static int borderArgb() {
        return switch (StorageClusterMod.themeMode) {
            case 1 -> -15315357;
            case 2 -> ThemeManager.withAlpha(ThemeManager.oceanPulseArgb(0.12f), 200);
            case 3 -> -14789053;
            case 4 -> -11785350;
            case 5 -> -13554047;
            case 6 -> ThemeManager.withAlpha(ThemeManager.primaryArgb(), 175);
            default -> -14796193;
        };
    }

    public static int panelBgArgb() {
        int alpha = Math.max(85, Math.min(245, Math.round(StorageClusterMod.hudAlpha * 255.0f)));
        int baseRgb = switch (StorageClusterMod.themeMode) {
            case 5 -> 460823;
            default -> 594206;
        };
        return alpha << 24 | baseRgb;
    }

    public static int animatedGradientArgb(float offset) {
        float phase = ((float)(System.currentTimeMillis() % 3600L) / 3600.0f + offset) % 1.0f;
        float t = 0.5f + 0.5f * (float)Math.sin((double)phase * Math.PI * 2.0);
        return ThemeManager.lerpArgb(ThemeManager.primaryArgb(), ThemeManager.accentArgb(), t);
    }

    public static int lerpArgb(int c1, int c2, float t) {
        float clamped = Math.max(0.0f, Math.min(1.0f, t));
        int a = Math.round((float)(c1 >>> 24 & 0xFF) + (float)((c2 >>> 24 & 0xFF) - (c1 >>> 24 & 0xFF)) * clamped);
        int r = Math.round((float)ThemeManager.red(c1) + (float)(ThemeManager.red(c2) - ThemeManager.red(c1)) * clamped);
        int g = Math.round((float)ThemeManager.green(c1) + (float)(ThemeManager.green(c2) - ThemeManager.green(c1)) * clamped);
        int b = Math.round((float)ThemeManager.blue(c1) + (float)(ThemeManager.blue(c2) - ThemeManager.blue(c1)) * clamped);
        return a << 24 | r << 16 | g << 8 | b;
    }

    public static int withAlpha(int argb, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) & 0xFF) << 24 | argb & 0xFFFFFF;
    }

    public static int scaleAlpha(int argb, float factor) {
        int a = argb >>> 24 & 0xFF;
        int scaled = Math.max(0, Math.min(255, Math.round((float)a * factor)));
        return scaled << 24 | argb & 0xFFFFFF;
    }

    public static int red(int argb) {
        return argb >> 16 & 0xFF;
    }

    public static int green(int argb) {
        return argb >> 8 & 0xFF;
    }

    public static int blue(int argb) {
        return argb & 0xFF;
    }

    private static int customPrimaryArgb() {
        float hue = StorageClusterMod.customHue % 360.0f / 360.0f;
        int rgb = Color.HSBtoRGB(hue, StorageClusterMod.customSat, StorageClusterMod.customBri * 0.9f);
        return 0xFF000000 | rgb & 0xFFFFFF;
    }

    private static int customAccentArgb() {
        float hue = (StorageClusterMod.customHue + 18.0f) % 360.0f / 360.0f;
        float sat = Math.max(0.15f, StorageClusterMod.customSat * 0.8f);
        float bri = Math.min(1.0f, StorageClusterMod.customBri + 0.1f);
        int rgb = Color.HSBtoRGB(hue, sat, bri);
        return 0xFF000000 | rgb & 0xFFFFFF;
    }

    private static int oceanPulseArgb(float offset) {
        float phase = ((float)(System.currentTimeMillis() % 4200L) / 4200.0f + offset) % 1.0f;
        float wave = 0.5f + 0.5f * (float)Math.sin((double)phase * Math.PI * 2.0);
        int r = Math.round(37.0f + 19.0f * wave);
        int g = Math.round(99.0f + 111.0f * wave);
        int b = Math.round(235.0f + 17.0f * wave);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }
}

