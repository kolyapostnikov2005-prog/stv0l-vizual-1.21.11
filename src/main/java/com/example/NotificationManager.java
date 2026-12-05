/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.util.Mth
 */
package com.example;

import com.example.GuiShapeUtils;
import com.example.StorageClusterMod;
import com.example.ThemeManager;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public final class NotificationManager {
    private static final List<Toast> TOASTS = new ArrayList<Toast>();

    private NotificationManager() {
    }

    public static synchronized void push(String title, String message, boolean important) {
        if (!StorageClusterMod.notificationsEnabled) {
            return;
        }
        long dur = important ? 3000L : 2200L;
        TOASTS.add(new Toast(title, message, important, dur));
        while (TOASTS.size() > 4) {
            TOASTS.remove(0);
        }
    }

    public static synchronized void render(GuiGraphics g, Minecraft mc) {
        if (!StorageClusterMod.notificationsEnabled || TOASTS.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        Iterator<Toast> it = TOASTS.iterator();
        while (it.hasNext()) {
            Toast t = it.next();
            if (now - t.createdMs < t.durationMs) continue;
            it.remove();
        }
        if (TOASTS.isEmpty()) {
            return;
        }
        int sw = g.guiWidth();
        int sh = g.guiHeight();
        int baseY = sh - 34;
        for (int i = TOASTS.size() - 1; i >= 0; --i) {
            Toast t = TOASTS.get(i);
            float elapsed = now - t.createdMs;
            float slideIn = Mth.clamp((float)(elapsed / 180.0f), (float)0.0f, (float)1.0f);
            float slideOut = Mth.clamp((float)(((float)t.durationMs - elapsed) / 220.0f), (float)0.0f, (float)1.0f);
            float anim = Math.min(1.0f - (1.0f - slideIn) * (1.0f - slideIn), slideOut);
            float progress = Mth.clamp((float)(elapsed / (float)t.durationMs), (float)0.0f, (float)1.0f);
            int textW = Math.max(mc.font.width(t.title), mc.font.width(t.message));
            int w = Math.max(122, textW + 20);
            int h = 26;
            int targetX = sw - w - 10;
            int drawX = Math.round((float)targetX + (1.0f - anim) * (float)(w + 18));
            int drawY = baseY - h;
            int accent = t.important ? -680437 : ThemeManager.accentArgb();
            int bg = ThemeManager.withAlpha(594206, Math.round(225.0f * anim));
            int border = ThemeManager.withAlpha(accent, Math.round(205.0f * anim));
            GuiShapeUtils.fillRoundedRect(g, drawX, drawY, w, h, 5, bg);
            GuiShapeUtils.drawRoundedBorder(g, drawX, drawY, w, h, 5, border);
            g.fill(drawX + 3, drawY + 4, drawX + 5, drawY + h - 5, ThemeManager.withAlpha(accent, Math.round(255.0f * anim)));
            g.drawString(mc.font, t.title, drawX + 9, drawY + 4, ThemeManager.withAlpha(accent, Math.round(255.0f * anim)), false);
            g.drawString(mc.font, t.message, drawX + 9, drawY + 14, ThemeManager.withAlpha(-920071, Math.round(240.0f * anim)), false);
            int barW = Math.max(2, Math.round((float)(w - 10) * (1.0f - progress)));
            g.fill(drawX + 5, drawY + h - 2, drawX + 5 + barW, drawY + h - 1, ThemeManager.withAlpha(accent, Math.round(220.0f * anim)));
            baseY = drawY - 5;
        }
    }

    private static final class Toast {
        final String title;
        final String message;
        final boolean important;
        final long createdMs;
        final long durationMs;

        Toast(String title, String message, boolean important, long durationMs) {
            this.title = title;
            this.message = message;
            this.important = important;
            this.createdMs = System.currentTimeMillis();
            this.durationMs = durationMs;
        }
    }
}

