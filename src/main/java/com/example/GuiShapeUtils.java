/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 */
package com.example;

import com.example.StorageClusterMod;
import com.example.ThemeManager;
import net.minecraft.client.gui.GuiGraphics;

public final class GuiShapeUtils {
    private GuiShapeUtils() {
    }

    public static void drawSoftShadow(GuiGraphics g, int x, int y, int width, int height, int radius, int alpha) {
        if (!StorageClusterMod.smoothUiEnabled || alpha <= 4 || width <= 0 || height <= 0) {
            return;
        }
        GuiShapeUtils.fillRoundedRect(g, x - 3, y - 2, width + 6, height + 6, radius + 3, Math.max(2, alpha / 6) << 24);
        GuiShapeUtils.fillRoundedRect(g, x - 2, y - 1, width + 4, height + 4, radius + 2, Math.max(4, alpha / 3) << 24);
        GuiShapeUtils.fillRoundedRect(g, x - 1, y, width + 2, height + 2, radius + 1, Math.max(6, alpha / 2) << 24);
    }

    public static void drawStyledCard(GuiGraphics g, int x, int y, int width, int height, boolean highlighted) {
        int radius = StorageClusterMod.cardRadius;
        int style = StorageClusterMod.cardStyle;
        int primary = highlighted ? ThemeManager.accentArgb() : ThemeManager.primaryArgb();
        int accent = ThemeManager.accentArgb();
        if (StorageClusterMod.smoothUiEnabled) {
            GuiShapeUtils.drawSoftShadow(g, x, y, width, height, radius, highlighted ? 90 : 58);
        }
        if (style == 1) {
            int bg = ThemeManager.withAlpha(462364, Math.max(115, Math.round(StorageClusterMod.hudAlpha * 232.0f)));
            GuiShapeUtils.fillRoundedRect(g, x, y, width, height, radius, bg);
            if (StorageClusterMod.menuGlowEnabled || highlighted) {
                GuiShapeUtils.drawRoundedBorder(g, x - 1, y - 1, width + 2, height + 2, radius + 1, ThemeManager.withAlpha(accent, 55));
            }
            GuiShapeUtils.drawRoundedBorder(g, x, y, width, height, radius, highlighted ? accent : primary);
        } else if (style == 2) {
            int bg = ThemeManager.withAlpha(660000, Math.max(95, Math.round(StorageClusterMod.hudAlpha * 205.0f)));
            GuiShapeUtils.fillRoundedRect(g, x, y, width, height, Math.min(4, radius), bg);
            if (highlighted) {
                GuiShapeUtils.drawRoundedBorder(g, x, y, width, height, Math.min(4, radius), accent);
            } else {
                g.fill(x + 3, y, x + Math.min(width - 3, 18), y + 1, ThemeManager.withAlpha(accent, 210));
            }
        } else if (style == 3) {
            GuiShapeUtils.fillRoundedRect(g, x, y, width, height, radius, ThemeManager.panelBgArgb());
            GuiShapeUtils.drawRoundedBorder(g, x, y, width, height, radius, highlighted ? accent : ThemeManager.borderArgb());
            if (width > 6 && height > 6) {
                GuiShapeUtils.drawRoundedBorder(g, x + 2, y + 2, width - 4, height - 4, Math.max(0, radius - 2), ThemeManager.withAlpha(primary, 90));
            }
            GuiShapeUtils.fillRoundedTopAccent(g, x, y, width, radius, ThemeManager.withAlpha(accent, 200));
        } else {
            int baseBg = ThemeManager.panelBgArgb();
            GuiShapeUtils.fillRoundedRect(g, x, y, width, height, radius, baseBg);
            if (StorageClusterMod.smoothUiEnabled && height >= 8) {
                int topSheen = ThemeManager.withAlpha(primary, 24);
                g.fillGradient(x + 2, y + 1, x + width - 2, y + Math.max(4, height / 2), topSheen, 0);
            }
            int borderColor = highlighted ? accent : ThemeManager.withAlpha(ThemeManager.borderArgb(), 195);
            GuiShapeUtils.drawRoundedBorder(g, x, y, width, height, radius, borderColor);
            GuiShapeUtils.fillRoundedTopAccent(g, x, y, width, radius, ThemeManager.withAlpha(highlighted ? accent : primary, 215));
        }
    }

    public static void fillRoundedRect(GuiGraphics g, int x, int y, int width, int height, int radius, int color) {
        if (width <= 0 || height <= 0) {
            return;
        }
        int alpha = color >>> 24 & 0xFF;
        if (alpha == 0) {
            return;
        }
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        if (r == 0) {
            g.fill(x, y, x + width, y + height, color);
            return;
        }
        g.fill(x, y + r, x + width, y + height - r, color);
        boolean aa = StorageClusterMod.smoothUiEnabled && r >= 2;
        int rgb = color & 0xFFFFFF;
        for (int i = 0; i < r; ++i) {
            double exact = GuiShapeUtils.exactCornerInset(r, i);
            int inset = Math.max(0, (int)Math.floor(exact));
            if (aa) {
                float cov = 1.0f - (float)(exact - (double)inset);
                int aaAlpha = Math.max(0, Math.min(255, Math.round((float)alpha * cov)));
                int solidStart = x + inset + 1;
                int solidEnd = x + width - inset - 1;
                if (solidStart < solidEnd) {
                    g.fill(solidStart, y + i, solidEnd, y + i + 1, color);
                    g.fill(solidStart, y + height - 1 - i, solidEnd, y + height - i, color);
                }
                if (aaAlpha <= 2 || x + inset >= x + width - inset) continue;
                int edgeCol = aaAlpha << 24 | rgb;
                g.fill(x + inset, y + i, x + inset + 1, y + i + 1, edgeCol);
                g.fill(x + width - inset - 1, y + i, x + width - inset, y + i + 1, edgeCol);
                g.fill(x + inset, y + height - 1 - i, x + inset + 1, y + height - i, edgeCol);
                g.fill(x + width - inset - 1, y + height - 1 - i, x + width - inset, y + height - i, edgeCol);
                continue;
            }
            int roundInset = (int)Math.round(exact);
            g.fill(x + roundInset, y + i, x + width - roundInset, y + i + 1, color);
            g.fill(x + roundInset, y + height - 1 - i, x + width - roundInset, y + height - i, color);
        }
    }

    public static void drawRoundedBorder(GuiGraphics g, int x, int y, int width, int height, int radius, int color) {
        if (width <= 2 || height <= 2) {
            return;
        }
        int alpha = color >>> 24 & 0xFF;
        if (alpha == 0) {
            return;
        }
        int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        if (r == 0) {
            g.fill(x, y, x + width, y + 1, color);
            g.fill(x, y + height - 1, x + width, y + height, color);
            g.fill(x, y, x + 1, y + height, color);
            g.fill(x + width - 1, y, x + width, y + height, color);
            return;
        }
        g.fill(x, y + r, x + 1, y + height - r, color);
        g.fill(x + width - 1, y + r, x + width, y + height - r, color);
        boolean aa = StorageClusterMod.smoothUiEnabled && r >= 2;
        int softColor = Math.max(8, alpha / 3) << 24 | color & 0xFFFFFF;
        for (int i = 0; i < r; ++i) {
            int inset = GuiShapeUtils.cornerInset(r, i);
            int nextInset = i + 1 < r ? GuiShapeUtils.cornerInset(r, i + 1) : 0;
            int span = Math.max(1, inset - nextInset);
            if (i == 0) {
                g.fill(x + inset, y, x + width - inset, y + 1, color);
                g.fill(x + inset, y + height - 1, x + width - inset, y + height, color);
                if (!aa || inset <= 0) continue;
                g.fill(x + inset - 1, y, x + inset, y + 1, softColor);
                g.fill(x + width - inset, y, x + width - inset + 1, y + 1, softColor);
                g.fill(x + inset - 1, y + height - 1, x + inset, y + height, softColor);
                g.fill(x + width - inset, y + height - 1, x + width - inset + 1, y + height, softColor);
                continue;
            }
            g.fill(x + inset, y + i, x + inset + span, y + i + 1, color);
            g.fill(x + width - inset - span, y + i, x + width - inset, y + i + 1, color);
            g.fill(x + inset, y + height - 1 - i, x + inset + span, y + height - i, color);
            g.fill(x + width - inset - span, y + height - 1 - i, x + width - inset, y + height - i, color);
            if (!aa || inset <= 0) continue;
            g.fill(x + inset - 1, y + i, x + inset, y + i + 1, softColor);
            g.fill(x + width - inset, y + i, x + width - inset + 1, y + i + 1, softColor);
            g.fill(x + inset - 1, y + height - 1 - i, x + inset, y + height - i, softColor);
            g.fill(x + width - inset, y + height - 1 - i, x + width - inset + 1, y + height - i, softColor);
        }
    }

    public static void fillRoundedTopAccent(GuiGraphics g, int x, int y, int width, int radius, int color) {
        int r = Math.max(0, Math.min(radius, width / 2));
        int inset = r > 0 ? GuiShapeUtils.cornerInset(r, 0) : 0;
        g.fill(x + inset, y, x + width - inset, y + 1, color);
        if (r > 1) {
            int inset1 = GuiShapeUtils.cornerInset(r, 1);
            g.fill(x + inset1, y + 1, x + width - inset1, y + 2, ThemeManager.scaleAlpha(color, 0.55f));
        }
    }

    private static double exactCornerInset(int radius, int rowFromEdge) {
        double dy = (double)(radius - rowFromEdge) - 0.5;
        double dx = Math.sqrt(Math.max(0.0, (double)(radius * radius) - dy * dy));
        return Math.max(0.0, (double)radius - dx);
    }

    private static int cornerInset(int radius, int rowFromEdge) {
        return Math.max(0, (int)Math.round(GuiShapeUtils.exactCornerInset(radius, rowFromEdge)));
    }
}

