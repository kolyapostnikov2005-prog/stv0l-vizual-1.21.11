/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.example;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;

public final class KeystrokesTracker {
    private static final Deque<Long> leftClicks = new ArrayDeque<Long>();
    private static final Deque<Long> rightClicks = new ArrayDeque<Long>();
    private static boolean wasAttackDown = false;
    private static boolean wasUseDown = false;

    private KeystrokesTracker() {
    }

    public static void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        KeystrokesTracker.prune(leftClicks, now);
        KeystrokesTracker.prune(rightClicks, now);
        if (mc == null || mc.options == null || mc.screen != null || mc.player == null) {
            wasAttackDown = false;
            wasUseDown = false;
            return;
        }
        boolean attackDown = mc.options.keyAttack.isDown();
        if (attackDown && !wasAttackDown) {
            leftClicks.addLast(now);
        }
        wasAttackDown = attackDown;
        boolean useDown = mc.options.keyUse.isDown();
        if (useDown && !wasUseDown) {
            rightClicks.addLast(now);
        }
        wasUseDown = useDown;
    }

    public static int getLeftCps() {
        KeystrokesTracker.prune(leftClicks, System.currentTimeMillis());
        return leftClicks.size();
    }

    public static int getRightCps() {
        KeystrokesTracker.prune(rightClicks, System.currentTimeMillis());
        return rightClicks.size();
    }

    private static void prune(Deque<Long> deque, long now) {
        while (!deque.isEmpty() && now - deque.peekFirst() > 1000L) {
            deque.removeFirst();
        }
    }
}

