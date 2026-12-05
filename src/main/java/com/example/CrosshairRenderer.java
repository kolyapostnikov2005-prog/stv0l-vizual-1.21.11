/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.ItemStack
 */
package com.example;

import com.example.GuiShapeUtils;
import com.example.PvpCombatTracker;
import com.example.StorageClusterMod;
import com.example.ThemeManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class CrosshairRenderer {
    private CrosshairRenderer() {
    }

    public static void draw(GuiGraphics g, int cx, int cy, float attackCharge, boolean moving, boolean preview) {
        Minecraft mc = Minecraft.getInstance();
        float hitAlpha;
        boolean critReady = FeatureControlClient.isActive("critindicator", StorageClusterMod.critIndicatorEnabled) && !preview && mc != null && mc.player != null
                && attackCharge >= 0.9f && mc.player.fallDistance > 0.05 && !mc.player.onGround() && !mc.player.isInWater();
        int mainColor = critReady ? 0xFFFACC15 : ThemeManager.accentArgb();
        int outline = -872018920;
        int style = StorageClusterMod.crosshairStyle;
        int size = StorageClusterMod.crosshairSize;
        int thick = StorageClusterMod.crosshairThickness;
        int dynamicExtra = 0;
        if (StorageClusterMod.crosshairDynamic && !preview) {
            if (attackCharge < 0.99f) {
                dynamicExtra += Math.round((1.0f - attackCharge) * 3.0f);
            }
            if (moving) {
                ++dynamicExtra;
            }
        }
        int gap = StorageClusterMod.crosshairGap + dynamicExtra;
        boolean doOutline = StorageClusterMod.crosshairOutline;
        int halfLow = thick / 2;
        int halfHigh = thick - halfLow;
        if (style == 0 || style == 4) {
            if (style == 0) {
                CrosshairRenderer.drawRect(g, cx - halfLow, cy - gap - size, cx + halfHigh, cy - gap, mainColor, outline, doOutline);
            }
            CrosshairRenderer.drawRect(g, cx - halfLow, cy + gap + 1, cx + halfHigh, cy + gap + 1 + size, mainColor, outline, doOutline);
            CrosshairRenderer.drawRect(g, cx - gap - size, cy - halfLow, cx - gap, cy + halfHigh, mainColor, outline, doOutline);
            CrosshairRenderer.drawRect(g, cx + gap + 1, cy - halfLow, cx + gap + 1 + size, cy + halfHigh, mainColor, outline, doOutline);
        } else if (style == 2) {
            int r = Math.max(3, gap + size);
            int pts = Math.max(16, r * 4);
            for (int i = 0; i < pts; ++i) {
                double a = Math.PI * 2 * (double)i / (double)pts;
                int px = cx + (int)Math.round(Math.cos(a) * (double)r);
                int py = cy + (int)Math.round(Math.sin(a) * (double)r);
                if (doOutline) {
                    g.fill(px - 1, py - 1, px + thick + 1, py + thick + 1, outline);
                }
                g.fill(px, py, px + thick, py + thick, mainColor);
            }
        } else if (style == 3) {
            int r = Math.max(3, gap + size);
            for (int step = 0; step <= r; ++step) {
                int ox = step;
                int oy = r - step;
                CrosshairRenderer.drawDot(g, cx + ox, cy - oy, thick, mainColor, outline, doOutline);
                CrosshairRenderer.drawDot(g, cx + ox, cy + oy, thick, mainColor, outline, doOutline);
                CrosshairRenderer.drawDot(g, cx - ox, cy - oy, thick, mainColor, outline, doOutline);
                CrosshairRenderer.drawDot(g, cx - ox, cy + oy, thick, mainColor, outline, doOutline);
            }
        }
        if (StorageClusterMod.crosshairDot || style == 1) {
            int dotHalf = Math.max(1, (thick + 1) / 2);
            if (doOutline) {
                g.fill(cx - dotHalf, cy - dotHalf, cx + dotHalf + 1, cy + dotHalf + 1, outline);
            }
            g.fill(cx - (thick - 1) / 2, cy - (thick - 1) / 2, cx + 1 + thick / 2, cy + 1 + thick / 2, -1);
        }
        if (FeatureControlClient.isActive("hitmarker", StorageClusterMod.hitmarkerEnabled) && !preview && (hitAlpha = PvpCombatTracker.getHitmarkerAlpha()) > 0.02f) {
            int hmCol = ThemeManager.withAlpha(-1, Math.round(hitAlpha * 245.0f));
            int hmOut = ThemeManager.withAlpha(ThemeManager.accentArgb(), Math.round(hitAlpha * 190.0f));
            int dStart = 3;
            int dEnd = 7;
            for (int d = dStart; d <= dEnd; ++d) {
                g.fill(cx - d - 1, cy - d - 1, cx - d + 2, cy - d + 2, hmOut);
                g.fill(cx + d - 1, cy - d - 1, cx + d + 2, cy - d + 2, hmOut);
                g.fill(cx - d - 1, cy + d - 1, cx - d + 2, cy + d + 2, hmOut);
                g.fill(cx + d - 1, cy + d - 1, cx + d + 2, cy + d + 2, hmOut);
                g.fill(cx - d, cy - d, cx - d + 1, cy - d + 1, hmCol);
                g.fill(cx + d, cy - d, cx + d + 1, cy - d + 1, hmCol);
                g.fill(cx - d, cy + d, cx - d + 1, cy + d + 1, hmCol);
                g.fill(cx + d, cy + d, cx + d + 1, cy + d + 1, hmCol);
            }
        }
        if (FeatureControlClient.isActive("critindicator", StorageClusterMod.critIndicatorEnabled) && !preview) {
            float critAlpha = PvpCombatTracker.getCritFlashAlpha();
            if (critAlpha > 0.02f) {
                int cCol = ThemeManager.withAlpha(0xFFFACC15, Math.round(critAlpha * 240.0f));
                int sp = 8;
                g.fill(cx - sp - 1, cy - 1, cx - sp + 2, cy + 1, cCol);
                g.fill(cx + sp - 1, cy - 1, cx + sp + 2, cy + 1, cCol);
                g.fill(cx - 1, cy - sp - 1, cx + 1, cy - sp + 2, cCol);
                g.fill(cx - 1, cy + sp - 1, cx + 1, cy + sp + 2, cCol);
            }
        }
        int barY = cy + gap + size + 5;
        if (StorageClusterMod.crosshairAttackBar && attackCharge < 0.99f) {
            int barW = 18;
            int bx = cx - barW / 2;
            g.fill(bx - 1, barY - 1, bx + barW + 1, barY + 3, -1442311906);
            int fillW = Math.max(1, Math.round((float)barW * attackCharge));
            g.fill(bx, barY, bx + fillW, barY + 2, attackCharge > 0.85f ? -11870592 : ThemeManager.primaryArgb());
        }
    }

    private static void drawRect(GuiGraphics g, int x1, int y1, int x2, int y2, int color, int outline, boolean doOutline) {
        if (doOutline) {
            g.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, outline);
        }
        g.fill(x1, y1, x2, y2, color);
    }

    private static void drawDot(GuiGraphics g, int x, int y, int thick, int color, int outline, boolean doOutline) {
        if (doOutline) {
            g.fill(x - 1, y - 1, x + thick + 1, y + thick + 1, outline);
        }
        g.fill(x, y, x + thick, y + thick, color);
    }
}

