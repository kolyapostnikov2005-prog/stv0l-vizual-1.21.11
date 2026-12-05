/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.components.LerpingBossEvent
 *  net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
 *  net.minecraft.core.NonNullList
 *  net.minecraft.core.component.DataComponents
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.inventory.Slot
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.component.ItemLore
 *  net.minecraft.world.scores.DisplaySlot
 *  net.minecraft.world.scores.Objective
 *  net.minecraft.world.scores.PlayerScoreEntry
 *  net.minecraft.world.scores.PlayerTeam
 *  net.minecraft.world.scores.Scoreboard
 *  net.minecraft.world.scores.Team
 */
package com.example;

import com.example.mixin.BossHealthOverlayAccessor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;

public final class EventTracker {
    private static final Pattern STRIP_COLOR = Pattern.compile("(?i)\u00a7x(?:\u00a7[0-9a-f]){6}|\u00a7[0-9a-fk-orx]");
    private static final Pattern TIME_HH_MM_SS = Pattern.compile("(\\d{1,2})\\s*:\\s*(\\d{2})\\s*:\\s*(\\d{2})");
    private static final Pattern TIME_MM_SS = Pattern.compile("(\\d{1,2})\\s*:\\s*(\\d{2})");
    private static final Pattern TIME_HMS_RU = Pattern.compile("(?:(\\d+)\\s*(?:\u0447\\.?|\u0447\u0430\u0441(?:\u0430|\u043e\u0432)?)\\s*)?(?:(\\d+)\\s*(?:\u043c\\.?|\u043c\u0438\u043d\\.?|\u043c\u0438\u043d\u0443\u0442[\u0430\u044b]?)\\s*)?(?:(\\d+)\\s*(?:\u0441\\.?|\u0441\u0435\u043a\\.?|\u0441\u0435\u043a\u0443\u043d\u0434[\u0430\u044b]?))?");
    private static final Pattern COORDS_PATTERN = Pattern.compile("(?:x[:\\s]*)?(-?\\d{1,6})\\s*[,;\\s]+(?:y[:\\s]*)?(-?\\d{1,4})\\s*[,;\\s]+(?:z[:\\s]*)?(-?\\d{1,6})", 2);
    private static final Object TRACKED_LOCK = new Object();
    private static final Map<String, TrackedEntry> tracked = new LinkedHashMap<String, TrackedEntry>();
    private static int scanTickCounter = 0;

    private EventTracker() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void clear() {
        Object object = TRACKED_LOCK;
        synchronized (object) {
            tracked.clear();
        }
    }

    public static void onChatMessage(Component component) {
        if (component == null) {
            return;
        }
        String clean = EventTracker.cleanText(component.getString());
        if (clean.isEmpty()) {
            return;
        }
        EventTracker.parseTextBlock(clean, null, true);
    }

    public static void scanContainerScreen(AbstractContainerScreen<?> screen) {
        boolean isEventMenu;
        if (screen == null) {
            return;
        }
        String title = EventTracker.cleanText(screen.getTitle().getString()).toLowerCase(Locale.ROOT);
        boolean bl = isEventMenu = title.contains("\u0438\u0432\u0435\u043d\u0442") || title.contains("\u0441\u043e\u0431\u044b\u0442") || title.contains("event") || title.contains("\u0448\u0430\u0445\u0442") || title.contains("\u0440\u0430\u0441\u043f\u0438\u0441\u0430\u043d");
        if (!isEventMenu) {
            return;
        }
        NonNullList slots = screen.getMenu().slots;
        int limit = Math.max(0, slots.size() - 36);
        for (int i = 0; i < limit; ++i) {
            ItemStack stack = ((Slot)slots.get(i)).getItem();
            if (stack.isEmpty()) continue;
            String itemName = EventTracker.cleanText(stack.getHoverName().getString());
            ItemLore lore = (ItemLore)stack.get(DataComponents.LORE);
            if (lore == null || lore.lines().isEmpty()) {
                EventTracker.parseTextBlock(itemName, null, true);
                continue;
            }
            StringBuilder combined = new StringBuilder(itemName);
            for (Component line : lore.lines()) {
                String plain = EventTracker.cleanText(line.getString());
                if (plain.isEmpty()) continue;
                combined.append(" | ").append(plain);
            }
            EventTracker.parseTextBlock(combined.toString(), itemName, true);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void tick(Minecraft mc) {
        Scoreboard scoreboard;
        Objective sidebar;
        Object object;
        long now = System.currentTimeMillis();
        Object object2 = TRACKED_LOCK;
        synchronized (object2) {
            tracked.entrySet().removeIf(e -> {
                TrackedEntry entry = (TrackedEntry)e.getValue();
                if (entry.endTimeMs() > 0L && now - entry.endTimeMs() > 180000L) {
                    return true;
                }
                return entry.endTimeMs() <= 0L && now - entry.updatedAtMs() > 360000L;
            });
        }
        if (++scanTickCounter < 10) {
            return;
        }
        scanTickCounter = 0;
        if (mc.gui != null && (object = mc.gui.getBossOverlay()) instanceof BossHealthOverlayAccessor) {
            BossHealthOverlayAccessor bossAccessor = (BossHealthOverlayAccessor)object;
            for (LerpingBossEvent boss : bossAccessor.im_stv0l$getEvents().values()) {
                String line = EventTracker.cleanText(boss.getName().getString());
                if (line.isEmpty()) continue;
                EventTracker.parseTextBlock(line, null, false);
            }
        }
        if (mc.level != null && (sidebar = (scoreboard = mc.level.getScoreboard()).getDisplayObjective(DisplaySlot.SIDEBAR)) != null) {
            String objTitle = EventTracker.cleanText(sidebar.getDisplayName().getString());
            StringBuilder boardContext = new StringBuilder(objTitle);
            Collection<PlayerScoreEntry> scores = scoreboard.listPlayerScores(sidebar);
            for (PlayerScoreEntry score : scores) {
                String line;
                if (score.isHidden()) continue;
                Component comp = score.display();
                if (comp == null) {
                    PlayerTeam team = scoreboard.getPlayersTeam(score.owner());
                    comp = PlayerTeam.formatNameForTeam((Team)team, (Component)score.ownerName());
                }
                if ((line = EventTracker.cleanText(comp.getString())).isEmpty()) continue;
                EventTracker.parseTextBlock(line, null, false);
                boardContext.append(" | ").append(line);
            }
            if (boardContext.length() > objTitle.length()) {
                EventTracker.parseTextBlock(boardContext.toString(), null, false);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static List<TrackedEntry> getEntries(EntryKind filter) {
        long now = System.currentTimeMillis();
        ArrayList<TrackedEntry> out = new ArrayList<TrackedEntry>();
        Object object = TRACKED_LOCK;
        synchronized (object) {
            for (TrackedEntry entry : tracked.values()) {
                if (filter != null && entry.kind() != filter) continue;
                out.add(entry);
            }
        }
        out.sort(Comparator.comparing((TrackedEntry e) -> e.endTimeMs() <= 0L).thenComparingLong(e -> e.remainingSeconds(now)));
        return out;
    }

    public static String formatRemaining(TrackedEntry entry, long nowMs) {
        long sec = entry.remainingSeconds(nowMs);
        if (sec < 0L) {
            return entry.statusNote() != null && !entry.statusNote().isEmpty() ? entry.statusNote() : "\u0410\u043a\u0442\u0438\u0432\u0435\u043d";
        }
        if (sec == 0L) {
            return "\u0421\u0435\u0439\u0447\u0430\u0441!";
        }
        long hours = sec / 3600L;
        long mins = sec % 3600L / 60L;
        long rem = sec % 60L;
        if (hours > 0L) {
            return String.format("%d:%02d:%02d", hours, mins, rem);
        }
        return String.format("%02d:%02d", mins, rem);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void parseTextBlock(String text, String itemTitleHint, boolean allowNoTimer) {
        String lower = text.toLowerCase(Locale.ROOT);
        DetectedInfo detected = EventTracker.detectHolyWorldTarget(lower, itemTitleHint);
        if (detected == null) {
            return;
        }
        long now = System.currentTimeMillis();
        long durationSec = EventTracker.parseDurationSeconds(lower);
        long endTimeMs = durationSec > 0L ? now + durationSec * 1000L : -1L;
        String coords = EventTracker.extractCoords(text);
        String status = "";
        if (endTimeMs <= 0L) {
            if (lower.contains("\u043f\u043e\u044f\u0432\u0438\u043b") || lower.contains("\u0437\u0430\u0441\u043f\u0430\u0432\u043d") || lower.contains("\u0430\u043a\u0442\u0438\u0432") || lower.contains("\u043e\u0442\u043a\u0440\u044b\u0442") || lower.contains("\u043d\u0430\u0447\u0430\u043b") || lower.contains("\u0438\u0434\u0435\u0442") || lower.contains("\u0438\u0434\u0451\u0442")) {
                status = "\u0410\u043a\u0442\u0438\u0432\u0435\u043d";
            } else if (lower.contains("\u043e\u0431\u043d\u043e\u0432")) {
                status = "\u041e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0430";
            } else if (lower.contains("\u0437\u0430\u043a\u0440\u044b") || lower.contains("\u0437\u0430\u043a\u043e\u043d\u0447")) {
                status = "\u0417\u0430\u0432\u0435\u0440\u0448\u0451\u043d";
            } else if (!allowNoTimer) {
                return;
            }
        }
        Object object = TRACKED_LOCK;
        synchronized (object) {
            TrackedEntry existing = tracked.get(detected.key());
            if (existing != null) {
                if (endTimeMs <= 0L && existing.endTimeMs() > now) {
                    endTimeMs = existing.endTimeMs();
                }
                if (coords.isEmpty() && !existing.coords().isEmpty()) {
                    coords = existing.coords();
                }
                if (status.isEmpty() && !existing.statusNote().isEmpty()) {
                    status = existing.statusNote();
                }
            }
            tracked.put(detected.key(), new TrackedEntry(detected.key(), detected.displayName(), detected.kind(), endTimeMs, coords, status, now));
        }
    }

    private static DetectedInfo detectHolyWorldTarget(String lower, String itemTitleHint) {
        if (lower.contains("\u0448\u0430\u0445\u0442")) {
            if (lower.contains("\u043b\u0435\u0433\u0435\u043d\u0434\u0430\u0440")) {
                return new DetectedInfo("hw_mine_legend", "\u041b\u0435\u0433\u0435\u043d\u0434\u0430\u0440\u043d\u0430\u044f \u0448\u0430\u0445\u0442\u0430", EntryKind.MINE);
            }
            if (lower.contains("\u043c\u0438\u0444\u0438\u0447")) {
                return new DetectedInfo("hw_mine_mythic", "\u041c\u0438\u0444\u0438\u0447\u0435\u0441\u043a\u0430\u044f \u0448\u0430\u0445\u0442\u0430", EntryKind.MINE);
            }
            if (lower.contains("\u044d\u043f\u0438\u0447\u0435\u0441\u043a")) {
                return new DetectedInfo("hw_mine_epic", "\u042d\u043f\u0438\u0447\u0435\u0441\u043a\u0430\u044f \u0448\u0430\u0445\u0442\u0430", EntryKind.MINE);
            }
            if (lower.contains("\u0440\u0435\u0434\u043a")) {
                return new DetectedInfo("hw_mine_rare", "\u0420\u0435\u0434\u043a\u0430\u044f \u0448\u0430\u0445\u0442\u0430", EntryKind.MINE);
            }
            if (lower.contains("\u043d\u0435\u0437\u0435\u0440\u0438\u0442")) {
                return new DetectedInfo("hw_mine_netherite", "\u041d\u0435\u0437\u0435\u0440\u0438\u0442\u043e\u0432\u0430\u044f \u0448\u0430\u0445\u0442\u0430", EntryKind.MINE);
            }
            if (lower.contains("\u0430\u043b\u043c\u0430\u0437")) {
                return new DetectedInfo("hw_mine_diamond", "\u0410\u043b\u043c\u0430\u0437\u043d\u0430\u044f \u0448\u0430\u0445\u0442\u0430", EntryKind.MINE);
            }
            if (lower.contains("\u0437\u043e\u043b\u043e\u0442")) {
                return new DetectedInfo("hw_mine_gold", "\u0417\u043e\u043b\u043e\u0442\u0430\u044f \u0448\u0430\u0445\u0442\u0430", EntryKind.MINE);
            }
            if (lower.contains("\u0438\u0432\u0435\u043d\u0442\u043e\u0432")) {
                return new DetectedInfo("hw_mine_event", "\u0418\u0432\u0435\u043d\u0442\u043e\u0432\u0430\u044f \u0448\u0430\u0445\u0442\u0430", EntryKind.MINE);
            }
            if (lower.contains("\u0434\u043e\u043d\u0430\u0442")) {
                return new DetectedInfo("hw_mine_donate", "\u0414\u043e\u043d\u0430\u0442\u0435\u0440\u0441\u043a\u0430\u044f \u0448\u0430\u0445\u0442\u0430", EntryKind.MINE);
            }
            if (lower.contains("\u0430\u0432\u0442\u043e")) {
                return new DetectedInfo("hw_mine_auto", "\u0410\u0432\u0442\u043e-\u0448\u0430\u0445\u0442\u0430", EntryKind.MINE);
            }
            if (lower.contains("\u043e\u0431\u044b\u0447")) {
                return new DetectedInfo("hw_mine_common", "\u041e\u0431\u044b\u0447\u043d\u0430\u044f \u0448\u0430\u0445\u0442\u0430", EntryKind.MINE);
            }
            return new DetectedInfo("hw_mine_main", "\u0410\u0432\u0442\u043e-\u0448\u0430\u0445\u0442\u0430", EntryKind.MINE);
        }
        if (lower.contains("\u043d\u0435\u0431\u0435\u0441\u043d") || lower.contains("\u0433\u0440\u0443\u0437") || lower.contains("\u0430\u0438\u0440\u0434\u0440\u043e\u043f") || lower.contains("airdrop") || lower.contains("\u043f\u043e\u0441\u044b\u043b\u043a")) {
            return new DetectedInfo("hw_ev_cargo", "\u0413\u0440\u0443\u0437 / \u0410\u0438\u0440\u0434\u0440\u043e\u043f", EntryKind.EVENT);
        }
        if (lower.contains("\u043a\u043e\u0440\u0430\u0431\u043b") || lower.contains("\u043f\u0438\u0440\u0430\u0442") || lower.contains("\u0433\u043e\u043b\u043b\u0430\u043d\u0434\u0435\u0446")) {
            return new DetectedInfo("hw_ev_ship", "\u041f\u0438\u0440\u0430\u0442\u0441\u043a\u0438\u0439 \u043a\u043e\u0440\u0430\u0431\u043b\u044c", EntryKind.EVENT);
        }
        if (lower.contains("\u0434\u0436\u0435\u0439\u043a")) {
            return new DetectedInfo("hw_ev_jake", "\u0418\u0432\u0435\u043d\u0442 \u0414\u0436\u0435\u0439\u043a\u0430", EntryKind.EVENT);
        }
        if (lower.contains("\u043c\u0438\u0441\u0442\u0438\u0447\u0435\u0441\u043a") || lower.contains("\u043c\u0438\u0441\u0442\u0438\u043a") || lower.contains("\u0442\u0430\u0439\u043d\u0438\u043a")) {
            return new DetectedInfo("hw_ev_mystic", "\u041c\u0438\u0441\u0442\u0438\u0447\u0435\u0441\u043a\u0438\u0439 \u0441\u0443\u043d\u0434\u0443\u043a", EntryKind.EVENT);
        }
        if (lower.contains("\u0432\u0443\u043b\u043a\u0430\u043d")) {
            return new DetectedInfo("hw_ev_volcano", "\u0412\u0443\u043b\u043a\u0430\u043d", EntryKind.EVENT);
        }
        if (lower.contains("\u043c\u0430\u044f\u043a")) {
            return new DetectedInfo("hw_ev_beacon", "\u041c\u0430\u044f\u043a", EntryKind.EVENT);
        }
        if (lower.contains("\u043c\u0435\u0442\u0435\u043e\u0440\u0438\u0442") || lower.contains("\u043a\u043e\u043c\u0435\u0442")) {
            return new DetectedInfo("hw_ev_meteor", "\u041c\u0435\u0442\u0435\u043e\u0440\u0438\u0442 / \u041a\u043e\u043c\u0435\u0442\u0430", EntryKind.EVENT);
        }
        if (lower.contains("\u0441\u043e\u043b\u043d\u0435\u0447\u043d") || lower.contains("\u0448\u0442\u043e\u0440\u043c")) {
            return new DetectedInfo("hw_ev_storm", "\u0421\u043e\u043b\u043d\u0435\u0447\u043d\u044b\u0439 \u0448\u0442\u043e\u0440\u043c", EntryKind.EVENT);
        }
        if (lower.contains("\u043a\u043e\u043d\u0442\u0440\u0430\u0431\u0430\u043d\u0434")) {
            return new DetectedInfo("hw_ev_contra", "\u041a\u043e\u043d\u0442\u0440\u0430\u0431\u0430\u043d\u0434\u0430", EntryKind.EVENT);
        }
        if (lower.contains("\u0430\u043b\u0442\u0430\u0440\u044c") || lower.contains("\u0433\u0440\u043e\u0431\u043d\u0438\u0446")) {
            return new DetectedInfo("hw_ev_altar", "\u0410\u043b\u0442\u0430\u0440\u044c / \u0413\u0440\u043e\u0431\u043d\u0438\u0446\u0430", EntryKind.EVENT);
        }
        if (lower.contains("\u0441\u0443\u043d\u0434\u0443\u043a \u0441\u043c\u0435\u0440\u0442\u0438")) {
            return new DetectedInfo("hw_ev_deathchest", "\u0421\u0443\u043d\u0434\u0443\u043a \u0441\u043c\u0435\u0440\u0442\u0438", EntryKind.EVENT);
        }
        if (lower.contains("\u0431\u043e\u0441\u0441")) {
            return new DetectedInfo("hw_ev_boss", "\u0411\u043e\u0441\u0441", EntryKind.EVENT);
        }
        if (itemTitleHint != null && !itemTitleHint.isBlank() && (lower.contains("\u0434\u043e \u0441\u0442\u0430\u0440\u0442") || lower.contains("\u0434\u043e \u043d\u0430\u0447\u0430\u043b") || lower.contains("\u0441\u043b\u0435\u0434\u0443\u044e\u0449"))) {
            String key = "hw_ev_" + Integer.toHexString(itemTitleHint.toLowerCase(Locale.ROOT).hashCode());
            return new DetectedInfo(key, itemTitleHint, EntryKind.EVENT);
        }
        return null;
    }

    private static long parseDurationSeconds(String lower) {
        Matcher mmss;
        Matcher hms = TIME_HH_MM_SS.matcher(lower);
        if (hms.find()) {
            long h = Long.parseLong(hms.group(1));
            long m = Long.parseLong(hms.group(2));
            long s = Long.parseLong(hms.group(3));
            if (m < 60L && s < 60L) {
                return h * 3600L + m * 60L + s;
            }
        }
        if ((mmss = TIME_MM_SS.matcher(lower)).find()) {
            long m = Long.parseLong(mmss.group(1));
            long s = Long.parseLong(mmss.group(2));
            if (s < 60L) {
                return m * 60L + s;
            }
        }
        Matcher ru = TIME_HMS_RU.matcher(lower);
        while (ru.find()) {
            long s;
            long m;
            long h;
            long total;
            String hg = ru.group(1);
            String mg = ru.group(2);
            String sg = ru.group(3);
            if (hg == null && mg == null && sg == null || (total = (h = hg != null ? Long.parseLong(hg) : 0L) * 3600L + (m = mg != null ? Long.parseLong(mg) : 0L) * 60L + (s = sg != null ? Long.parseLong(sg) : 0L)) <= 0L) continue;
            return total;
        }
        return -1L;
    }

    private static String extractCoords(String line) {
        Matcher m = COORDS_PATTERN.matcher(line);
        if (m.find()) {
            return m.group(1) + ", " + m.group(2) + ", " + m.group(3);
        }
        return "";
    }

    public static String cleanText(String raw) {
        if (raw == null) {
            return "";
        }
        return STRIP_COLOR.matcher(raw).replaceAll("").trim();
    }

    public record TrackedEntry(String id, String title, EntryKind kind, long endTimeMs, String coords, String statusNote, long updatedAtMs) {
        public long remainingSeconds(long nowMs) {
            if (this.endTimeMs <= 0L) {
                return -1L;
            }
            return Math.max(0L, (this.endTimeMs - nowMs + 999L) / 1000L);
        }
    }

    public static enum EntryKind {
        EVENT,
        MINE;

    }

    private record DetectedInfo(String key, String displayName, EntryKind kind) {
    }
}

