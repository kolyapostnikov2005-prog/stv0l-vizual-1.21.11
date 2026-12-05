package com.example;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;

/**
 * Renders a compact radial circular progress widget near the crosshair when using items
 * (eating golden apples/food, drawing bow/crossbow/trident, drinking potions, raising shield).
 */
public final class UseProgressRenderer {
    private static float smoothedProgress = 0.0f;

    private UseProgressRenderer() {
    }

    public static void render(GuiGraphics g, Minecraft mc) {
        if (!FeatureControlClient.isActive("useprogress", StorageClusterMod.useProgressEnabled) || mc.player == null || mc.options.hideGui) {
            smoothedProgress = 0.0f;
            return;
        }
        if (!mc.player.isUsingItem()) {
            smoothedProgress = 0.0f;
            return;
        }
        ItemStack stack = mc.player.getUseItem();
        if (stack.isEmpty()) {
            smoothedProgress = 0.0f;
            return;
        }

        int totalTicks = stack.getUseDuration(mc.player);
        int remaining = mc.player.getUseItemRemainingTicks();
        int usedTicks = Math.max(0, totalTicks - remaining);

        float targetProg;
        String label;
        int activeColor;

        if (stack.getItem() instanceof BowItem) {
            float power = BowItem.getPowerForTime(usedTicks);
            targetProg = Mth.clamp(power, 0.0f, 1.0f);
            label = targetProg >= 0.99f ? "MAX" : Math.round(targetProg * 100.0f) + "%";
            activeColor = targetProg >= 0.99f ? 0xFF33F26E : ThemeManager.accentArgb();
        } else if (stack.getItem() instanceof CrossbowItem) {
            int chargeTicks = Math.max(1, CrossbowItem.getChargeDuration(stack, mc.player));
            targetProg = Mth.clamp((float) usedTicks / (float) chargeTicks, 0.0f, 1.0f);
            label = targetProg >= 0.99f ? "ГОТ" : String.format("%.1fс", Math.max(0.0f, (chargeTicks - usedTicks) / 20.0f));
            activeColor = targetProg >= 0.99f ? 0xFF33F26E : ThemeManager.accentArgb();
        } else if (stack.getItem() instanceof TridentItem) {
            targetProg = Mth.clamp((float) usedTicks / 10.0f, 0.0f, 1.0f);
            label = targetProg >= 0.99f ? "ГОТ" : Math.round(targetProg * 100.0f) + "%";
            activeColor = targetProg >= 0.99f ? 0xFF33F26E : 0xFF38BDF8;
        } else if (stack.is(Items.SHIELD)) {
            targetProg = 1.0f;
            label = String.format("%.1fс", usedTicks / 20.0f);
            activeColor = ThemeManager.primaryArgb();
        } else if (totalTicks > 0 && totalTicks <= 160 && remaining >= 0) {
            targetProg = Mth.clamp(1.0f - (float) remaining / (float) totalTicks, 0.0f, 1.0f);
            float secLeft = Math.max(0.0f, remaining / 20.0f);
            label = String.format("%.1fс", secLeft);
            activeColor = stack.is(Items.ENCHANTED_GOLDEN_APPLE) ? 0xFFE879F9
                    : (stack.is(Items.GOLDEN_APPLE) ? 0xFFFACC15 : ThemeManager.accentArgb());
        } else {
            return;
        }

        smoothedProgress = smoothedProgress <= 0.001f
                ? targetProg
                : Mth.lerp(0.35f, smoothedProgress, targetProg);

        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2 + 28;
        int outerR = 13;

        // Soft dark backdrop disk
        drawFilledCircle(g, cx, cy, outerR + 1, 0xCC0A0F1A);
        // Subtle background ring track
        drawArcRing(g, cx, cy, outerR - 2.0f, outerR, 1.0f, 0x55475569);
        // Active radial progress arc
        if (smoothedProgress > 0.01f) {
            drawArcRing(g, cx, cy, outerR - 2.2f, outerR + 0.3f, smoothedProgress, activeColor);
        }

        // Scaled item centered inside the circle
        g.pose().pushMatrix();
        g.pose().translate((float) (cx - 5), (float) (cy - 5));
        g.pose().scale(0.625f);
        g.renderItem(stack, 0, 0);
        g.pose().popMatrix();

        // Compact pill label right below the circle
        int textW = FontHelper.width(mc.font, label);
        int pillW = textW + 8;
        int px = cx - pillW / 2;
        int py = cy + outerR + 3;
        GuiShapeUtils.fillRoundedRect(g, px, py, pillW, 11, 3, 0xCC0A0F1A);
        GuiShapeUtils.drawRoundedBorder(g, px, py, pillW, 11, 3, ThemeManager.withAlpha(activeColor, 175));
        FontHelper.draw(g, mc.font, label, cx - textW / 2, py + 2, 0xFFF8FAFC, false);
    }

    private static void drawFilledCircle(GuiGraphics g, int cx, int cy, int r, int argb) {
        int rSq = r * r;
        for (int dy = -r; dy <= r; dy++) {
            int dx = (int) Math.floor(Math.sqrt(Math.max(0, rSq - dy * dy)));
            if (dx > 0) {
                g.fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, argb);
            }
        }
    }

    private static void drawArcRing(GuiGraphics g, int cx, int cy, float innerR, float outerR, float progress, int argb) {
        int steps = Math.max(10, Math.round(44.0f * progress));
        float totalAngle = (float) (Math.PI * 2.0 * progress);
        float startAngle = (float) (-Math.PI / 2.0);
        float midR = (innerR + outerR) * 0.5f;
        int prevX = Integer.MIN_VALUE;
        int prevY = Integer.MIN_VALUE;
        for (int i = 0; i <= steps; i++) {
            float a = startAngle + totalAngle * ((float) i / (float) Math.max(1, steps));
            int px = Math.round(cx + (float) Math.cos(a) * midR);
            int py = Math.round(cy + (float) Math.sin(a) * midR);
            if (px == prevX && py == prevY) {
                continue;
            }
            g.fill(px - 1, py - 1, px + 1, py + 1, argb);
            prevX = px;
            prevY = py;
        }
    }
}
