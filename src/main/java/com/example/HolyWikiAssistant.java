/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.PlayerInfo
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.item.ItemStack
 */
package com.example;

import com.example.EventTracker;
import com.example.PvpCombatTracker;
import com.example.StorageClusterMod;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

public final class HolyWikiAssistant {
    private static final String WIKI_LLMS_FULL_URL = "https://wiki.holyworld.me/llms-full.txt";
    private static final Path CACHE_PATH = FabricLoader.getInstance().getConfigDir().resolve("stw0l_holywiki_cache.txt");
    private static final long CACHE_TTL_MS = 86400000L;
    private static final Pattern MARKDOWN_LINK = Pattern.compile("\\[([^\\]]+)\\]\\([^)]+\\)");
    private static final Pattern LIQUID_TAG = Pattern.compile("\\{%[^%]*%\\}");
    private static final Pattern HTML_BREAK = Pattern.compile("(?i)<(?:br\\s*/?|/p|/tr|/li|/td|/th|/h[1-6]|/div|/summary)>");
    private static final Pattern HTML_TAG = Pattern.compile("<[^>]+>");
    private static final Pattern MULTI_SPACE = Pattern.compile("\\s{2,}");
    private static final Map<String, List<String>> SLANG_EXPANSIONS = HolyWikiAssistant.createSlangMap();
    private static volatile List<WikiSection> builtinSections = null;
    private static volatile Map<String, Double> builtinIdf = null;
    private static volatile List<WikiSection> liveSections = List.of();
    private static volatile Map<String, Double> liveIdf = Map.of();
    private static volatile boolean syncStarted = false;
    private static volatile boolean syncing = false;
    private static volatile String syncLabel = "\u0411\u0430\u0437\u0430 HW";
    private static List<String> lastTopicStems = List.of();
    private static String lastQuery = "";
    private static List<ScoredSection> lastRankedResults = List.of();
    private static int lastResultIndex = 0;

    private HolyWikiAssistant() {
    }

    public static void ensureSyncedAsync() {
        ensureBuiltinLoaded();
        if (syncStarted) {
            return;
        }
        HolyWikiAssistant.startSync(false);
    }

    private static void ensureBuiltinLoaded() {
        if (builtinSections != null && builtinIdf != null) {
            return;
        }
        synchronized (HolyWikiAssistant.class) {
            if (builtinSections == null) {
                List<WikiSection> built = HolyWikiAssistant.buildBuiltinSections();
                builtinIdf = HolyWikiAssistant.computeIdf(built);
                builtinSections = built;
            }
        }
    }

    public static void resyncAsync() {
        HolyWikiAssistant.startSync(true);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void startSync(boolean forceDownload) {
        Class<HolyWikiAssistant> clazz = HolyWikiAssistant.class;
        synchronized (HolyWikiAssistant.class) {
            if (syncing) {
                // ** MonitorExit[var1_1] (shouldn't be in output)
                return;
            }
            if (!forceDownload && syncStarted) {
                // ** MonitorExit[var1_1] (shouldn't be in output)
                return;
            }
            syncStarted = true;
            syncing = true;
            syncLabel = "\u0421\u0438\u043d\u043a...";
            // ** MonitorExit[var1_1] (shouldn't be in output)
            Thread thread = new Thread(() -> {
                try {
                    List<WikiSection> parsed;
                    String content;
                    String string = content = forceDownload ? null : HolyWikiAssistant.loadFreshCache();
                    if ((content == null || content.isBlank()) && (content = HolyWikiAssistant.downloadWiki()) != null && !content.isBlank()) {
                        HolyWikiAssistant.saveCache(content);
                    }
                    if (content != null && !content.isBlank() && !(parsed = HolyWikiAssistant.parseLlmsMarkdown(content)).isEmpty()) {
                        liveIdf = HolyWikiAssistant.computeIdf(parsed);
                        liveSections = parsed;
                        syncLabel = "\u0412\u0438\u043a\u0438 " + parsed.size();
                        return;
                    }
                    syncLabel = "\u0411\u0430\u0437\u0430 HW";
                }
                catch (Throwable ignored) {
                    syncLabel = "\u0411\u0430\u0437\u0430 HW";
                }
                finally {
                    syncing = false;
                }
            }, "stw0l-holywiki-sync");
            thread.setDaemon(true);
            thread.start();
            return;
        }
    }

    public static String getSyncLabel() {
        return syncLabel;
    }

    public static boolean isSyncing() {
        return syncing;
    }

    public static WikiAnswer ask(String rawQuery) {
        double topScore;
        HolyWikiAssistant.ensureSyncedAsync();
        if (rawQuery == null || rawQuery.isBlank()) {
            return new WikiAnswer("\u041f\u043e\u043c\u043e\u0449\u043d\u0438\u043a \u0425\u043e\u043b\u0438\u043a\u0430 \u2022 \u0418\u0418", "\u0421\u043f\u0440\u043e\u0441\u0438 \u043e \u0447\u0451\u043c \u0443\u0433\u043e\u0434\u043d\u043e \u043f\u043e HolyWorld, PvP \u0438\u043b\u0438 \u043d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0435 STV0l VIZUAL!\n\u2022 \u00ab\u0447\u0442\u043e \u0434\u0435\u043b\u0430\u0435\u0442 \u0442\u0440\u0430\u043f\u043a\u0430 \u0438 \u0435\u0451 \u043a\u0434\u00bb\n\u2022 \u00ab\u043a\u0430\u043a\u0438\u0435 \u0438\u0432\u0435\u043d\u0442\u044b \u0441\u0435\u0439\u0447\u0430\u0441\u00bb\n\u2022 \u00ab\u0447\u0442\u043e \u0431\u0440\u0430\u0442\u044c \u0432 \u043f\u0432\u043f / \u0431\u0438\u043b\u0434\u00bb\n\u2022 \u00ab\u043a\u0430\u043a \u0434\u043e\u0431\u0430\u0432\u0438\u0442\u044c \u0442\u0438\u043c\u0435\u0439\u0442\u0430\u00bb / \u00ab\u043f\u043e\u0434\u043d\u044f\u0442\u044c \u0444\u043f\u0441\u00bb", !liveSections.isEmpty());
        }
        lastQuery = rawQuery.trim();
        lastResultIndex = 0;
        String norm = HolyWikiAssistant.normalizeText(rawQuery);
        WikiAnswer smartIntent = HolyWikiAssistant.tryHandleSmartIntent(norm, rawQuery.trim());
        if (smartIntent != null) {
            lastRankedResults = List.of();
            return smartIntent;
        }
        boolean isFollowUp = HolyWikiAssistant.isFollowUpQuery(norm) && !lastTopicStems.isEmpty();
        ArrayList<String> queryStems = new ArrayList<String>(HolyWikiAssistant.expandQueryStems(norm));
        if (isFollowUp) {
            for (String prev : lastTopicStems) {
                if (queryStems.contains(prev)) continue;
                queryStems.add(prev);
            }
        }
        if (queryStems.isEmpty()) {
            return new WikiAnswer("\u0423\u0442\u043e\u0447\u043d\u0438 \u0432\u043e\u043f\u0440\u043e\u0441", "\u041d\u0430\u043f\u0438\u0448\u0438 \u0447\u0443\u0442\u044c \u0442\u043e\u0447\u043d\u0435\u0435, \u043d\u0430\u043f\u0440\u0438\u043c\u0435\u0440: \u00ab\u0447\u0442\u043e \u0434\u0435\u043b\u0430\u0435\u0442 \u0441\u0432\u0435\u0442\u0438\u043b\u044c\u043d\u0438\u043a \u0434\u0436\u0435\u0439\u043a\u0430\u00bb, \u00ab\u043a\u0430\u043a \u0440\u0430\u0431\u043e\u0442\u0430\u0435\u0442 \u0441\u0444\u0435\u0440\u0430\u00bb, \u00ab\u0440\u0430\u0437\u0440\u0435\u0448\u0451\u043d\u043d\u044b\u0435 \u043c\u043e\u0434\u044b\u00bb \u0438\u043b\u0438 \u00ab\u043c\u043e\u0439 \u0441\u0442\u0430\u0442\u0443\u0441\u00bb.", !liveSections.isEmpty());
        }
        List<ScoredSection> rankedLive = HolyWikiAssistant.rankPool(liveSections, liveIdf, norm, queryStems);
        ensureBuiltinLoaded();
        List<ScoredSection> rankedBuiltin = HolyWikiAssistant.rankPool(builtinSections, builtinIdf, norm, queryStems);
        double topLive = rankedLive.isEmpty() ? 0.0 : rankedLive.get(0).score();
        double topBuiltin = rankedBuiltin.isEmpty() ? 0.0 : rankedBuiltin.get(0).score();
        boolean useLive = !rankedLive.isEmpty() && topLive >= Math.max(6.0, topBuiltin * 1.15);
        List<ScoredSection> chosenPool = useLive ? rankedLive : rankedBuiltin;
        double d = topScore = useLive ? topLive : topBuiltin;
        if (chosenPool.isEmpty() || topScore < 2.2) {
            lastRankedResults = List.of();
            return new WikiAnswer("\u041d\u0435 \u043d\u0430\u0448\u0451\u043b \u0442\u043e\u0447\u043d\u043e\u0433\u043e \u0441\u043e\u0432\u043f\u0430\u0434\u0435\u043d\u0438\u044f", "\u041f\u043e \u0437\u0430\u043f\u0440\u043e\u0441\u0443 \u00ab" + rawQuery.trim() + "\u00bb \u0432 \u0431\u0430\u0437\u0435 HolyWorld \u0442\u043e\u0447\u043d\u043e\u0433\u043e \u0440\u0430\u0437\u0434\u0435\u043b\u0430 \u043d\u0435\u0442.\n\u2022 \u041f\u043e\u043f\u0440\u043e\u0431\u0443\u0439 \u043d\u0430\u0437\u0432\u0430\u0442\u044c \u043f\u0440\u0435\u0434\u043c\u0435\u0442 \u043f\u0440\u043e\u0449\u0435: \u0442\u0440\u0430\u043f\u043a\u0430, \u043f\u043b\u0430\u0441\u0442, \u0441\u0442\u0430\u043d, \u0434\u0435\u0437\u0438\u043a, \u043a\u043e\u043c \u0441\u043d\u0435\u0433\u0430, \u0434\u0436\u0435\u0439\u043a, \u044f\u0432\u043d\u0430\u044f \u043f\u044b\u043b\u044c, \u0431\u043e\u0436\u044c\u044f \u0430\u0443\u0440\u0430, /tnt, \u0441\u043f\u0430\u0432\u043d\u0435\u0440, \u0441\u0444\u0435\u0440\u0430, \u0442\u0430\u043b\u0438\u0441\u043c\u0430\u043d.\n\u2022 \u0418\u043b\u0438 \u0441\u043f\u0440\u043e\u0441\u0438 \u043f\u0440\u043e \u043c\u043e\u0434: \u00ab\u0444\u0443\u043d\u043a\u0446\u0438\u0438 \u043c\u043e\u0434\u0430\u00bb, \u00ab\u043a\u0430\u043a \u043f\u043e\u0434\u043d\u044f\u0442\u044c \u0444\u043f\u0441\u00bb, \u00ab\u043a\u0430\u043a\u0438\u0435 \u0438\u0432\u0435\u043d\u0442\u044b \u0441\u0435\u0439\u0447\u0430\u0441\u00bb.", !liveSections.isEmpty());
        }
        if (!isFollowUp) {
            lastTopicStems = List.copyOf(queryStems.subList(0, Math.min(4, queryStems.size())));
        }
        lastRankedResults = chosenPool.subList(0, Math.min(5, chosenPool.size()));
        return HolyWikiAssistant.buildSynthesizedAnswer(lastRankedResults, 0, queryStems, useLive);
    }

    public static WikiAnswer nextAlternative() {
        if (lastRankedResults.size() <= 1) {
            return new WikiAnswer("\u0414\u0440\u0443\u0433\u0438\u0445 \u0432\u0430\u0440\u0438\u0430\u043d\u0442\u043e\u0432 \u043d\u0435\u0442", (String)(lastQuery.isEmpty() ? "\u0421\u043d\u0430\u0447\u0430\u043b\u0430 \u0437\u0430\u0434\u0430\u0439 \u0432\u043e\u043f\u0440\u043e\u0441." : "\u041f\u043e \u0437\u0430\u043f\u0440\u043e\u0441\u0443 \u00ab" + lastQuery + "\u00bb \u0431\u043e\u043b\u044c\u0448\u0435 \u043f\u043e\u0445\u043e\u0436\u0438\u0445 \u0440\u0430\u0437\u0434\u0435\u043b\u043e\u0432 \u043d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d\u043e."), !liveSections.isEmpty());
        }
        lastResultIndex = (lastResultIndex + 1) % lastRankedResults.size();
        String norm = HolyWikiAssistant.normalizeText(lastQuery);
        List<String> stems = HolyWikiAssistant.expandQueryStems(norm);
        ScoredSection single = lastRankedResults.get(lastResultIndex);
        boolean fromLive = liveSections.contains(single.section());
        String title = HolyWikiAssistant.formatSectionTitle(single.section()) + " (" + (lastResultIndex + 1) + "/" + lastRankedResults.size() + ")";
        String body = HolyWikiAssistant.synthesizeLines(single.section(), stems, 920);
        return new WikiAnswer(title, body, fromLive);
    }

    private static WikiAnswer buildSynthesizedAnswer(List<ScoredSection> ranked, int primaryIdx, List<String> stems, boolean fromLive) {
        String extra;
        ScoredSection second;
        WikiSection primary = ranked.get(primaryIdx).section();
        double primaryScore = ranked.get(primaryIdx).score();
        StringBuilder body = new StringBuilder();
        body.append(HolyWikiAssistant.synthesizeLines(primary, stems, 760));
        if (ranked.size() > 1 && primaryIdx == 0 && (second = ranked.get(1)).score() >= primaryScore * 0.7 && !second.section().heading().equalsIgnoreCase(primary.heading()) && !(extra = HolyWikiAssistant.synthesizeLines(second.section(), stems, 340)).isEmpty() && !body.toString().contains(extra.substring(0, Math.min(30, extra.length())))) {
            body.append("\n\n\u00a7b\u25b8 ").append(HolyWikiAssistant.formatSectionTitle(second.section())).append(":\n").append(extra);
        }
        if (ranked.size() > 1) {
            body.append("\n\u00a77(\u041d\u0430\u0436\u043c\u0438 \u00ab\u0421\u043b\u0435\u0434.\u00bb \u0447\u0442\u043e\u0431\u044b \u043f\u043e\u0441\u043c\u043e\u0442\u0440\u0435\u0442\u044c \u0440\u0430\u0437\u0434\u0435\u043b 2/").append(ranked.size()).append(")");
        }
        return new WikiAnswer(HolyWikiAssistant.formatSectionTitle(primary), HolyWikiAssistant.trimBody(body.toString(), 1350), fromLive);
    }

    private static String formatSectionTitle(WikiSection sec) {
        String title = sec.heading().isEmpty() ? sec.pageTitle() : sec.pageTitle() + " \u2022 " + sec.heading();
        return title.length() > 40 ? title.substring(0, 39) + "\u2026" : title;
    }

    private static WikiAnswer tryHandleSmartIntent(String norm, String raw) {
        Minecraft mc;
        if (norm.matches("^(\u043f\u0440\u0438\u0432\u0435\u0442|\u043a\u0443|\u0437\u0434\u0430\u0440\u043e\u0432|\u0445\u0430\u0439|\u0445\u0435\u043b\u043b\u043e\u0443|\u0434\u043e\u0431\u0440\u044b\u0439 \u0434\u0435\u043d\u044c|\u0434\u043e\u0431\u0440\u044b\u0439 \u0432\u0435\u0447\u0435\u0440|\u043a\u0442\u043e \u0442\u044b|\u0442\u044b \u0442\u0443\u0442|\u0447\u0442\u043e \u0442\u044b \u0443\u043c\u0435\u0435\u0448\u044c|\u043f\u043e\u043c\u043e\u0449\u044c|help).*") && norm.length() < 42) {
            return new WikiAnswer("\u041f\u0440\u0438\u0432\u0435\u0442! \u042f \u0418\u0418 \u0425\u043e\u043b\u0438\u043a\u0430", "\u042f \u043f\u043e\u043c\u043e\u0433\u0443 \u043f\u043e \u0441\u0435\u0440\u0432\u0435\u0440\u0443 HolyWorld \u0438 \u0432\u0438\u0437\u0443\u0430\u043b\u0430\u043c STV0l VIZUAL.\n\u2022 \u0421\u043f\u0440\u0430\u0448\u0438\u0432\u0430\u0439 \u043f\u0440\u043e \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b PvP: \u0442\u0440\u0430\u043f\u043a\u0430, \u043f\u043b\u0430\u0441\u0442, \u0441\u0442\u0430\u043d, \u0434\u0435\u0437\u0438\u043a, \u044f\u0432\u043d\u0430\u044f \u043f\u044b\u043b\u044c, \u0431\u043e\u0436\u044c\u044f \u0430\u0443\u0440\u0430, \u0434\u0436\u0435\u0439\u043a, \u0441\u0444\u0435\u0440\u044b, \u0442\u0430\u043b\u0438\u0441\u043c\u0430\u043d\u044b.\n\u2022 \u041c\u043e\u0433\u0443 \u043f\u043e\u043a\u0430\u0437\u0430\u0442\u044c \u0436\u0438\u0432\u044b\u0435 \u0434\u0430\u043d\u043d\u044b\u0435: \u00ab\u0438\u0432\u0435\u043d\u0442\u044b \u0441\u0435\u0439\u0447\u0430\u0441\u00bb, \u00ab\u043c\u043e\u0439 \u0441\u0442\u0430\u0442\u0443\u0441\u00bb, \u00ab\u043c\u043e\u0438 \u043a\u0434\u00bb.\n\u2022 \u041f\u043e\u0434\u0441\u043a\u0430\u0436\u0443 \u043f\u043e \u043c\u043e\u0434\u0443: \u00ab\u043a\u0430\u043a \u0434\u043e\u0431\u0430\u0432\u0438\u0442\u044c \u0442\u0438\u043c\u0435\u0439\u0442\u0430\u00bb, \u00ab\u0444\u0443\u043d\u043a\u0446\u0438\u0438 \u043c\u043e\u0434\u0430\u00bb, \u00ab\u043a\u0430\u043a \u043f\u043e\u0434\u043d\u044f\u0442\u044c \u0444\u043f\u0441\u00bb, \u00ab\u0441\u043e\u0432\u0435\u0442 \u043f\u043e \u043f\u0432\u043f\u00bb.", !liveSections.isEmpty());
        }
        if ((norm.contains("\u0438\u0432\u0435\u043d\u0442") || norm.contains("\u0433\u0440\u0443\u0437") || norm.contains("\u043a\u043e\u0440\u0430\u0431\u043b") || norm.contains("\u0448\u0430\u0445\u0442")) && (norm.contains("\u0441\u0435\u0439\u0447\u0430\u0441") || norm.contains("\u043a\u043e\u0433\u0434") || norm.contains("\u0441\u043a\u043e\u0440") || norm.contains("\u0442\u0430\u0439\u043c\u0435\u0440") || norm.equals("\u0438\u0432\u0435\u043d\u0442\u044b"))) {
            long now = System.currentTimeMillis();
            List<EventTracker.TrackedEntry> all = EventTracker.getEntries(null);
            if (all.isEmpty()) {
                return new WikiAnswer("\u0418\u0432\u0435\u043d\u0442\u044b (Live)", "\u0421\u0435\u0439\u0447\u0430\u0441 \u0430\u043a\u0442\u0438\u0432\u043d\u044b\u0445 \u0442\u0430\u0439\u043c\u0435\u0440\u043e\u0432 \u0435\u0449\u0451 \u043d\u0435 \u043f\u043e\u0439\u043c\u0430\u043d\u043e.\n\u2022 \u0412\u0432\u0435\u0434\u0438 \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440\u0435 \u043a\u043e\u043c\u0430\u043d\u0434\u0443 /event \u2014 \u043c\u043e\u0434 \u0430\u0432\u0442\u043e\u043c\u0430\u0442\u0438\u0447\u0435\u0441\u043a\u0438 \u0441\u0447\u0438\u0442\u0430\u0435\u0442 \u0438\u0432\u0435\u043d\u0442\u044b \u0438\u0437 \u0447\u0430\u0442\u0430, BossBar \u0438 \u0441\u043a\u043e\u0440\u0431\u043e\u0440\u0434\u0430!\n\u2022 \u0412\u043a\u043b\u044e\u0447\u0438 \u0432\u0438\u0434\u0436\u0435\u0442 \u00ab\u0418\u0432\u0435\u043d\u0442\u044b \u043d\u0430 HUD\u00bb \u0432\u043e \u0432\u043a\u043b\u0430\u0434\u043a\u0435 \u00ab\u0418\u0432\u0435\u043d\u0442\u044b\u00bb (Right Shift).", false);
            }
            StringBuilder sb = new StringBuilder("\u0410\u043a\u0442\u0438\u0432\u043d\u044b\u0435 \u0438\u0432\u0435\u043d\u0442\u044b \u0438 \u0448\u0430\u0445\u0442\u044b \u043f\u0440\u044f\u043c\u043e \u0441\u0435\u0439\u0447\u0430\u0441:\n");
            for (int i = 0; i < Math.min(6, all.size()); ++i) {
                EventTracker.TrackedEntry e = all.get(i);
                sb.append("\u2022 ").append(e.title()).append(" \u2014 ").append(EventTracker.formatRemaining(e, now));
                if (!e.coords().isEmpty()) {
                    sb.append(" [").append(e.coords()).append("]");
                }
                sb.append('\n');
            }
            return new WikiAnswer("\u0416\u0438\u0432\u044b\u0435 \u0442\u0430\u0439\u043c\u0435\u0440\u044b HolyWorld", sb.toString().trim(), false);
        }
        if ((norm.contains("\u043c\u043e\u0439 \u0441\u0442\u0430\u0442\u0443\u0441") || norm.contains("\u0441\u0442\u0430\u0442\u0443\u0441") || norm.contains("\u043f\u0438\u043d\u0433") || norm.contains("\u043c\u043e\u0438 \u043a\u0434") || norm.contains("\u0447\u0442\u043e \u0432 \u0440\u0443\u043a\u0435") || norm.contains("\u0442\u0438\u043c\u0435\u0439\u0442\u044b")) && (mc = Minecraft.getInstance()) != null && mc.player != null) {
            PlayerInfo info;
            int fps = mc.getFps();
            int ping = 0;
            if (mc.getConnection() != null && (info = mc.getConnection().getPlayerInfo(mc.player.getUUID())) != null) {
                ping = info.getLatency();
            }
            BlockPos pos = mc.player.blockPosition();
            ItemStack main = mc.player.getMainHandItem();
            String itemText = main.isEmpty() ? "\u041f\u0443\u0441\u0442\u043e" : main.getHoverName().getString();
            String teamText = StorageClusterMod.teammateNames.isEmpty() ? "\u043d\u0435\u0442 (\u043d\u0430\u0432\u0435\u0434\u0438\u0441\u044c \u043d\u0430 \u0438\u0433\u0440\u043e\u043a\u0430 \u0438 \u043d\u0430\u0436\u043c\u0438 \u0421\u041a\u041c)" : String.join((CharSequence)", ", StorageClusterMod.teammateNames);
            String body = String.format("\u2022 FPS: %d | \u041f\u0438\u043d\u0433: %d ms | \u0425\u041f: %.1f\n\u2022 \u041a\u043e\u043e\u0440\u0434\u0438\u043d\u0430\u0442\u044b: %d %d %d\n\u2022 \u0412 \u0440\u0443\u043a\u0435: %s\n\u2022 \u0422\u0438\u043c\u0435\u0439\u0442\u044b: %s\n\u2022 \u0421\u0431\u0438\u0442\u043e \u0442\u043e\u0442\u0435\u043c\u043e\u0432 (\u0432 \u043e\u0431\u0437\u043e\u0440\u0435): %d | \u0423\u0434\u0430\u0440\u043e\u0432: %d", fps, ping, Float.valueOf(mc.player.getHealth()), pos.getX(), pos.getY(), pos.getZ(), itemText, teamText, PvpCombatTracker.getTotalPoppedVisible(), PvpCombatTracker.getSessionHits());
            return new WikiAnswer("\u0422\u0432\u043e\u0439 Live-\u0441\u0442\u0430\u0442\u0443\u0441", body, false);
        }
        if (norm.contains("\u043a\u0430\u043a \u0434\u043e\u0431\u0430\u0432\u0438\u0442\u044c \u0442\u0438\u043c\u0435\u0439\u0442") || norm.contains("\u0442\u0438\u043c\u0435\u0439\u0442") && norm.contains("\u0434\u043e\u0431\u0430\u0432")) {
            return new WikiAnswer("\u041a\u0430\u043a \u0434\u043e\u0431\u0430\u0432\u0438\u0442\u044c \u0442\u0438\u043c\u0435\u0439\u0442\u0430", "\u041d\u0430\u0432\u0435\u0434\u0438 \u043f\u0440\u0438\u0446\u0435\u043b \u043d\u0430 \u0441\u043e\u044e\u0437\u043d\u0438\u043a\u0430 \u0438 \u043d\u0430\u0436\u043c\u0438 \u0441\u0440\u0435\u0434\u043d\u044e\u044e \u043a\u043d\u043e\u043f\u043a\u0443 \u043c\u044b\u0448\u0438 (\u0421\u041a\u041c / \u043a\u043e\u043b\u0451\u0441\u0438\u043a\u043e).\n\u2022 \u041f\u043e\u0432\u0442\u043e\u0440\u043d\u043e\u0435 \u043d\u0430\u0436\u0430\u0442\u0438\u0435 \u0443\u0434\u0430\u043b\u044f\u0435\u0442 \u0438\u0433\u0440\u043e\u043a\u0430 \u0438\u0437 \u0442\u0438\u043c\u0435\u0439\u0442\u043e\u0432.\n\u2022 \u0411\u0440\u043e\u043d\u044f \u0431\u043b\u0438\u0436\u0430\u0439\u0448\u0435\u0433\u043e \u0442\u0438\u043c\u0435\u0439\u0442\u0430 \u043f\u043e\u044f\u0432\u0438\u0442\u0441\u044f \u0432 HUD-\u0432\u0438\u0434\u0436\u0435\u0442\u0435 \u00ab\u0411\u0440\u043e\u043d\u044f \u0442\u0438\u043c\u0435\u0439\u0442\u0430\u00bb, \u0430 \u043d\u0430\u0434 \u043d\u0438\u043c \u043c\u043e\u0436\u043d\u043e \u0432\u043a\u043b\u044e\u0447\u0438\u0442\u044c China Hat.", false);
        }
        if (norm.contains("\u0444\u0443\u043d\u043a\u0446\u0438\u0438 \u043c\u043e\u0434\u0430") || norm.contains("\u0447\u0442\u043e \u0435\u0441\u0442\u044c \u0432 \u043c\u043e\u0434\u0435") || norm.contains("\u043a\u043b\u0430\u0432\u0438\u0448") || norm.contains("\u0431\u0438\u043d\u0434")) {
            return new WikiAnswer("\u0413\u0438\u0434 \u043f\u043e STV0l VIZUAL", "\u2022 Right Shift \u2014 \u043e\u0442\u043a\u0440\u044b\u0442\u044c \u043c\u0435\u043d\u044e (8 \u0440\u0430\u0437\u0434\u0435\u043b\u043e\u0432: HUD, \u0418\u0432\u0435\u043d\u0442\u044b, \u041f\u0435\u0440\u0441\u043e\u043d\u0430\u0436, \u041f\u0440\u0438\u0446\u0435\u043b, \u0420\u0443\u043a\u0430, \u041c\u0438\u0440, FPS / UI, \u0421\u0442\u0438\u043b\u044c / \u0418\u0418).\n\u2022 C \u2014 \u043f\u043b\u0430\u0432\u043d\u044b\u0439 Zoom (\u043d\u0430\u0441\u0442\u0440\u0430\u0438\u0432\u0430\u0435\u0442\u0441\u044f \u0432 \u0440\u0430\u0437\u0434\u0435\u043b\u0435 \u00ab\u041f\u0440\u0438\u0446\u0435\u043b\u00bb).\n\u2022 Left Alt \u2014 \u043a\u0430\u043c\u0435\u0440\u0430 360\u00b0 (Freelook).\n\u2022 \u0421\u041a\u041c \u043f\u043e \u0438\u0433\u0440\u043e\u043a\u0443 \u2014 \u0434\u043e\u0431\u0430\u0432\u0438\u0442\u044c/\u0443\u0431\u0440\u0430\u0442\u044c \u0442\u0438\u043c\u0435\u0439\u0442\u0430.\n\u2022 \u0412 \u0440\u0430\u0437\u0434\u0435\u043b\u0435 \u00ab\u0421\u0442\u0438\u043b\u044c / \u0418\u0418\u00bb \u0435\u0441\u0442\u044c \u043f\u0440\u043e\u0444\u0438\u043b\u0438 \u0432 1 \u043a\u043b\u0438\u043a: \u041a\u0438\u0442 PvP, \u042d\u0441\u0442\u0435\u0442\u0438\u043a\u0430, \u0422\u0443\u0440\u0431\u043e FPS \u0438 \u041c\u0438\u043d\u0438\u043c\u0430\u043b.", false);
        }
        if (norm.contains("\u043f\u043e\u0434\u043d\u044f\u0442\u044c \u0444\u043f\u0441") || norm.contains("\u043b\u0430\u0433\u0438") || norm.contains("\u043c\u0430\u043b\u043e \u0444\u043f\u0441")) {
            return new WikiAnswer("\u041a\u0430\u043a \u043f\u043e\u0432\u044b\u0441\u0438\u0442\u044c FPS \u0432 STV0l VIZUAL", "\u041e\u0442\u043a\u0440\u043e\u0439 \u043c\u0435\u043d\u044e (Right Shift) \u2192 \u0432\u043a\u043b\u0430\u0434\u043a\u0430 \u00abFPS / UI\u00bb (\u0438\u043b\u0438 \u00ab\u0421\u0442\u0438\u043b\u044c / \u0418\u0418\u00bb):\n\u2022 \u041d\u0430\u0436\u043c\u0438 \u00ab\u041c\u0430\u043a\u0441. FPS (1 \u043a\u043b\u0438\u043a)\u00bb \u2014 \u043e\u0442\u043a\u043b\u044e\u0447\u0438\u0442 \u0442\u044f\u0436\u0451\u043b\u044b\u0435 \u0447\u0430\u0441\u0442\u0438\u0446\u044b, \u0442\u0435\u043d\u0438, \u0442\u0443\u043c\u0430\u043d, \u043e\u0431\u043b\u0430\u043a\u0430, \u0431\u043b\u0435\u0441\u043a \u0447\u0430\u0440 \u0438 \u0434\u0430\u043b\u044c\u043d\u0438\u0435 \u0442\u0430\u0431\u043b\u0438\u0447\u043a\u0438.\n\u2022 \u0414\u043e\u043f\u043e\u043b\u043d\u0438\u0442\u0435\u043b\u044c\u043d\u043e \u0432\u044b\u043a\u043b\u044e\u0447\u0438 \u00ab\u0427\u0430\u0441\u0442\u0438\u0446\u044b \u0432 \u043c\u0438\u0440\u0435\u00bb \u0438 \u00abBlur (\u0420\u0430\u0437\u043c\u044b\u0442\u0438\u0435)\u00bb.", false);
        }
        if ((norm.contains("\u0441\u043e\u0432\u0435\u0442") || norm.contains("\u0431\u0438\u043b\u0434") || norm.contains("\u0441\u0431\u043e\u0440\u043a") || norm.contains("\u0431\u0440\u0430\u0442\u044c \u0432 \u043f\u0432\u043f") || norm.contains("\u043a\u043e\u043d\u0442\u0440")) && (norm.contains("\u043f\u0432\u043f") || norm.contains("pvp") || norm.contains("\u0442\u0440\u0430\u043f\u043a") || norm.contains("\u0430\u043d\u0430\u0440\u0445"))) {
            return new WikiAnswer("PvP-\u0441\u043e\u0432\u0435\u0442\u044b \u0434\u043b\u044f HolyWorld", "\u041e\u043f\u0442\u0438\u043c\u0430\u043b\u044c\u043d\u044b\u0439 \u0445\u043e\u0442\u0431\u0430\u0440 \u0434\u043b\u044f \u0437\u0430\u043c\u0435\u0441\u043e\u0432 \u043d\u0430 HolyWorld:\n\u2022 \u041c\u0435\u0447 / \u0442\u043e\u043f\u043e\u0440 + \u0429\u0438\u0442 \u0438\u043b\u0438 \u0422\u043e\u0442\u0435\u043c \u0432 \u043b\u0435\u0432\u043e\u0439 \u0440\u0443\u043a\u0435.\n\u2022 \u042d\u043d\u0434\u0435\u0440-\u043f\u0435\u0440\u043b \u0438 \u0425\u043e\u0440\u0443\u0441 \u2014 \u0434\u043b\u044f \u0432\u044b\u0445\u043e\u0434\u0430 \u0438\u0437 \u0442\u0440\u0430\u043f\u043a\u0438 \u0438 \u0441\u043c\u0435\u043d\u044b \u043f\u043e\u0437\u0438\u0446\u0438\u0438.\n\u2022 \u0422\u0440\u0430\u043f\u043a\u0430 + \u041f\u043b\u0430\u0441\u0442 + \u0412\u0437\u0440\u044b\u0432\u043d\u0430\u044f \u0442\u0440\u0430\u043f\u043a\u0430 + \u041a\u043e\u043c \u0441\u043d\u0435\u0433\u0430 (\u0437\u0430\u043c\u043e\u0440\u043e\u0437\u043a\u0430 \u0438 \u043a\u043e\u043d\u0442\u0440\u043e\u043b\u044c).\n\u2022 \u0414\u0435\u0437\u043e\u0440\u0438\u0435\u043d\u0442\u0430\u0446\u0438\u044f / \u0421\u0442\u0430\u043d / \u042f\u0432\u043d\u0430\u044f \u043f\u044b\u043b\u044c (\u043f\u0440\u043e\u0442\u0438\u0432 \u0438\u043d\u0432\u0438\u0437\u043e\u0432) / \u0411\u043e\u0436\u044c\u044f \u0430\u0443\u0440\u0430.\n\u2022 \u0427\u0430\u0440\u043a\u0438 + \u0437\u043e\u043b\u043e\u0442\u044b\u0435 \u044f\u0431\u043b\u043e\u043a\u0438 + \u0431\u0430\u0444\u044b (\u0421\u0438\u043b\u0430 II, \u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c II, \u041e\u0433\u043d\u0435\u0441\u0442\u043e\u0439\u043a\u043e\u0441\u0442\u044c).\n\u2022 \u0421\u043e\u0432\u0435\u0442: \u0432\u043a\u043b\u044e\u0447\u0438 \u0432 STV0l VIZUAL \u043f\u0440\u043e\u0444\u0438\u043b\u044c \u00ab\u041a\u0438\u0442 PvP\u00bb \u2014 \u043f\u043e\u044f\u0432\u044f\u0442\u0441\u044f Hitmarker, \u0442\u0430\u0439\u043c\u0435\u0440 \u0435\u0434\u044b \u043f\u043e\u0434 \u043f\u0440\u0438\u0446\u0435\u043b\u043e\u043c, \u0430\u043b\u0435\u0440\u0442 \u0442\u043e\u0442\u0435\u043c\u043e\u0432 \u0438 \u0443\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u0435 \u043e \u0433\u043e\u0442\u043e\u0432\u043d\u043e\u0441\u0442\u0438 \u041a\u0414!", false);
        }
        return null;
    }

    private static boolean isFollowUpQuery(String norm) {
        if (norm.length() <= 16) {
            return norm.startsWith("\u0430 ") || norm.equals("\u043a\u0434") || norm.contains("\u043a\u0440\u0430\u0444\u0442") || norm.contains("\u043f\u043e\u0434\u0440\u043e\u0431\u043d") || norm.contains("\u0435\u0449\u0435") || norm.contains("\u0441\u043a\u043e\u043b\u044c\u043a\u043e") || norm.contains("\u0433\u0434\u0435") || norm.contains("\u0446\u0435\u043d\u0430") || norm.contains("\u0437\u0430\u0447\u0435\u043c");
        }
        return false;
    }

    private static List<ScoredSection> rankPool(List<WikiSection> pool, Map<String, Double> idfMap, String normQuery, List<String> queryStems) {
        if (pool == null || pool.isEmpty()) {
            return List.of();
        }
        ArrayList<ScoredSection> scored = new ArrayList<ScoredSection>();
        double avgLen = 45.0;
        for (WikiSection sec : pool) {
            double score = HolyWikiAssistant.scoreBm25Section(sec, idfMap, normQuery, queryStems, avgLen);
            if (!(score > 1.2)) continue;
            scored.add(new ScoredSection(sec, score));
        }
        scored.sort(Comparator.comparingDouble(ScoredSection::score).reversed());
        return scored;
    }

    private static double scoreBm25Section(WikiSection sec, Map<String, Double> idfMap, String normQuery, List<String> stems, double avgDocLen) {
        double score = 0.0;
        if (normQuery.length() >= 3 && sec.titleNorm().contains(normQuery)) {
            score += 22.0;
        }
        double k1 = 1.4;
        double b = 0.45;
        double lenNorm = 1.0 - b + b * ((double)sec.tokenCount() / Math.max(12.0, avgDocLen));
        int matchedUnique = 0;
        for (String qStem : stems) {
            double idf = idfMap.getOrDefault(qStem, 2.2);
            boolean inTitle = sec.titleNorm().contains(qStem);
            int tf = sec.stemFreq().getOrDefault(qStem, 0);
            if (tf == 0 && !inTitle && qStem.length() >= 4) {
                for (Map.Entry<String, Integer> entry : sec.stemFreq().entrySet()) {
                    String docStem = entry.getKey();
                    if (!docStem.startsWith(qStem) && !qStem.startsWith(docStem) && !HolyWikiAssistant.editDistanceAtMostOne(qStem, docStem)) continue;
                    tf = Math.max(tf, entry.getValue());
                    break;
                }
            }
            if (!inTitle && tf <= 0) continue;
            ++matchedUnique;
            if (inTitle) {
                score += 7.5 * Math.max(1.0, idf * 0.55);
            }
            if (tf <= 0) continue;
            double bm25 = idf * ((double)tf * (k1 + 1.0) / ((double)tf + k1 * lenNorm));
            score += bm25 * 2.1;
        }
        if (!stems.isEmpty()) {
            double coverage = (double)matchedUnique / (double)stems.size();
            score += coverage * coverage * 9.0;
        }
        return score;
    }

    private static boolean editDistanceAtMostOne(String a, String b) {
        int lb;
        int la = a.length();
        if (Math.abs(la - (lb = b.length())) > 1 || Math.min(la, lb) < 4) {
            return false;
        }
        int i = 0;
        int j = 0;
        int diffs = 0;
        while (i < la && j < lb) {
            if (a.charAt(i) == b.charAt(j)) {
                ++i;
                ++j;
                continue;
            }
            if (++diffs > 1) {
                return false;
            }
            if (la > lb) {
                ++i;
                continue;
            }
            if (lb > la) {
                ++j;
                continue;
            }
            ++i;
            ++j;
        }
        if (i < la || j < lb) {
            ++diffs;
        }
        return diffs <= 1;
    }

    private static String synthesizeLines(WikiSection sec, List<String> stems, int maxChars) {
        int start;
        List<String> lines = sec.lines();
        if (lines.isEmpty()) {
            return HolyWikiAssistant.trimBody(sec.cleanBody(), maxChars);
        }
        int bestIdx = 0;
        int bestLineScore = -1;
        for (int i = 0; i < lines.size(); ++i) {
            String norm = HolyWikiAssistant.normalizeText(lines.get(i));
            int s = 0;
            for (String stem : stems) {
                if (!norm.contains(stem)) continue;
                ++s;
            }
            if (s <= bestLineScore) continue;
            bestLineScore = s;
            bestIdx = i;
        }
        StringBuilder out = new StringBuilder();
        HashSet<String> seen = new HashSet<String>();
        for (int i = start = Math.max(0, bestLineScore <= 0 ? 0 : Math.max(0, bestIdx - 1)); i < lines.size() && out.length() < maxChars; ++i) {
            String l = lines.get(i).trim();
            if (l.isEmpty() || !seen.add(l)) continue;
            if (out.length() > 0) {
                out.append('\n');
            }
            out.append(l);
        }
        return HolyWikiAssistant.trimBody(out.toString(), maxChars);
    }

    private static Map<String, Double> computeIdf(List<WikiSection> sections) {
        HashMap<String, Integer> df = new HashMap<String, Integer>();
        for (WikiSection sec : sections) {
            for (String string : sec.stemFreq().keySet()) {
                df.merge(string, 1, Integer::sum);
            }
        }
        int total = Math.max(1, sections.size());
        HashMap<String, Double> idf = new HashMap<String, Double>(df.size());
        for (Map.Entry entry : df.entrySet()) {
            double val = Math.log(1.0 + ((double)(total - (Integer)entry.getValue()) + 0.5) / ((double)((Integer)entry.getValue()).intValue() + 0.5));
            idf.put((String)entry.getKey(), Math.max(0.6, val));
        }
        return Map.copyOf(idf);
    }

    private static String loadFreshCache() {
        try {
            if (!Files.exists(CACHE_PATH, new LinkOption[0])) {
                return null;
            }
            long ageMs = System.currentTimeMillis() - Files.getLastModifiedTime(CACHE_PATH, new LinkOption[0]).toMillis();
            if (ageMs > 86400000L) {
                return null;
            }
            return Files.readString(CACHE_PATH, StandardCharsets.UTF_8);
        }
        catch (IOException e) {
            return null;
        }
    }

    private static void saveCache(String content) {
        try {
            Files.createDirectories(CACHE_PATH.getParent(), new FileAttribute[0]);
            Files.writeString(CACHE_PATH, (CharSequence)content, StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static String downloadWiki() {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5L)).followRedirects(HttpClient.Redirect.NORMAL).build();){
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(WIKI_LLMS_FULL_URL)).timeout(Duration.ofSeconds(8L)).header("User-Agent", "STV0l-VIZUAL/2.0").GET().build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() < 200) return null;
            if (resp.statusCode() >= 300) return null;
            String string = resp.body();
            return string;
        }
        catch (Exception exception) {
            // empty catch block
        }
        return null;
    }

    private static List<WikiSection> parseLlmsMarkdown(String raw) {
        String[] rawLines;
        ArrayList<WikiSection> result = new ArrayList<WikiSection>();
        String currentPage = "HolyWorld Wiki";
        String currentHeading = "";
        StringBuilder bodyBuf = new StringBuilder();
        boolean skippingAgentPrelude = true;
        for (String line : rawLines = raw.split("\r?\n")) {
            String cleaned;
            String trimmed = line.trim();
            if (trimmed.startsWith("# ")) {
                String t = HolyWikiAssistant.cleanMarkdown(trimmed.substring(2));
                if (t.equalsIgnoreCase("Agent Instructions")) {
                    skippingAgentPrelude = true;
                    bodyBuf.setLength(0);
                    continue;
                }
                if (!skippingAgentPrelude && bodyBuf.length() > 8) {
                    HolyWikiAssistant.addSection(result, currentPage, currentHeading, bodyBuf.toString());
                }
                skippingAgentPrelude = false;
                currentPage = t;
                currentHeading = "";
                bodyBuf.setLength(0);
                continue;
            }
            if (trimmed.startsWith("## ") || trimmed.startsWith("### ") || trimmed.startsWith("#### ")) {
                int spaceIdx;
                if (skippingAgentPrelude) continue;
                if (bodyBuf.length() > 8) {
                    HolyWikiAssistant.addSection(result, currentPage, currentHeading, bodyBuf.toString());
                }
                currentHeading = (spaceIdx = trimmed.indexOf(32)) > 0 ? HolyWikiAssistant.cleanMarkdown(trimmed.substring(spaceIdx + 1)) : "";
                bodyBuf.setLength(0);
                continue;
            }
            if (skippingAgentPrelude || trimmed.startsWith("Source: ") || trimmed.equals("---") || (cleaned = HolyWikiAssistant.cleanMarkdown(trimmed)).isEmpty()) continue;
            bodyBuf.append(cleaned).append('\n');
        }
        if (!skippingAgentPrelude && bodyBuf.length() > 8) {
            HolyWikiAssistant.addSection(result, currentPage, currentHeading, bodyBuf.toString());
        }
        return result;
    }

    private static void addSection(List<WikiSection> out, String pageTitle, String heading, String cleanBody) {
        ArrayList<String> lines = new ArrayList<String>();
        for (String l : cleanBody.split("\n")) {
            String t = l.trim();
            if (t.isEmpty() || t.equals("|") || t.startsWith(":---") || t.startsWith("---")) continue;
            lines.add(t);
        }
        if (lines.isEmpty()) {
            return;
        }
        String titleNorm = HolyWikiAssistant.normalizeText(pageTitle + " " + heading);
        List<String> bodyStems = HolyWikiAssistant.tokenizeStems(HolyWikiAssistant.normalizeText(cleanBody));
        HashMap<String, Integer> freq = new HashMap<String, Integer>();
        for (String stem : bodyStems) {
            freq.merge(stem, 1, Integer::sum);
        }
        out.add(new WikiSection(pageTitle, heading, cleanBody.trim(), List.copyOf(lines), titleNorm, Map.copyOf(freq), Math.max(1, bodyStems.size())));
    }

    private static String cleanMarkdown(String s) {
        if (s == null) {
            return "";
        }
        Object out = LIQUID_TAG.matcher(s).replaceAll(" ");
        out = MARKDOWN_LINK.matcher((CharSequence)out).replaceAll("$1");
        out = HTML_BREAK.matcher((CharSequence)out).replaceAll(" ");
        out = HTML_TAG.matcher((CharSequence)out).replaceAll(" ");
        out = ((String)out).replace("**", "").replace("__", "").replace("`", "");
        if (((String)(out = ((String)out).trim())).startsWith(">")) {
            out = ((String)out).substring(1).trim();
        }
        if (((String)out).startsWith("|") && ((String)out).endsWith("|")) {
            String[] cols = ((String)out).split("\\|");
            ArrayList<String> nonEmpty = new ArrayList<String>();
            boolean separatorRow = true;
            for (String col : cols) {
                String c = col.trim();
                if (c.isEmpty()) continue;
                if (!c.matches("[-: ]+")) {
                    separatorRow = false;
                }
                nonEmpty.add(c);
            }
            if (separatorRow || nonEmpty.isEmpty()) {
                return "";
            }
            return "\u2022 " + String.join((CharSequence)" \u2014 ", nonEmpty);
        }
        if (((String)out).startsWith("- ") || ((String)out).startsWith("* ")) {
            out = "\u2022 " + ((String)out).substring(2).trim();
        }
        return MULTI_SPACE.matcher((CharSequence)out).replaceAll(" ").trim();
    }

    private static String normalizeText(String raw) {
        if (raw == null) {
            return "";
        }
        String lower = raw.toLowerCase(Locale.ROOT).replace('\u0451', '\u0435');
        StringBuilder sb = new StringBuilder(lower.length());
        for (int i = 0; i < lower.length(); ++i) {
            char c = lower.charAt(i);
            if (Character.isLetterOrDigit(c) || c == '/' || c == ' ') {
                sb.append(c);
                continue;
            }
            sb.append(' ');
        }
        return MULTI_SPACE.matcher(sb.toString()).replaceAll(" ").trim();
    }

    private static List<String> tokenizeStems(String normText) {
        ArrayList<String> out = new ArrayList<String>();
        if (normText.isEmpty()) {
            return out;
        }
        for (String tok : normText.split(" ")) {
            if (tok.length() < 2 || HolyWikiAssistant.isStopWord(tok)) continue;
            out.add(HolyWikiAssistant.stemWord(tok));
        }
        return out;
    }

    private static List<String> expandQueryStems(String normQuery) {
        LinkedHashSet<String> stems = new LinkedHashSet<String>(HolyWikiAssistant.tokenizeStems(normQuery));
        for (Map.Entry<String, List<String>> e : SLANG_EXPANSIONS.entrySet()) {
            if (!normQuery.contains(e.getKey())) continue;
            for (String syn : e.getValue()) {
                stems.add(HolyWikiAssistant.stemWord(syn));
            }
        }
        return List.copyOf(stems);
    }

    private static Map<String, List<String>> createSlangMap() {
        LinkedHashMap<String, List<String>> m = new LinkedHashMap<String, List<String>>();
        m.put("\u0434\u0435\u0437\u0438\u043a", List.of("\u0434\u0435\u0437\u043e\u0440\u0438\u0435\u043d\u0442\u0430\u0446\u0438\u044f", "\u043e\u043a\u043e"));
        m.put("\u0442\u0440\u0430\u043f", List.of("\u0442\u0440\u0430\u043f\u043a\u0430", "\u0441\u043a\u0440\u0430\u043f", "\u043b\u043e\u0432\u0443\u0448\u043a\u0430"));
        m.put("\u043a\u043e\u043c", List.of("\u0441\u043d\u0435\u0433\u0430", "\u0441\u043d\u0435\u0436\u043e\u043a", "\u0437\u0430\u043c\u043e\u0440\u043e\u0437\u043a\u0430"));
        m.put("\u0441\u043d\u0435\u0436", List.of("\u043a\u043e\u043c", "\u0441\u043d\u0435\u0433\u0430", "\u0437\u0430\u043c\u043e\u0440\u043e\u0437\u043a\u0430"));
        m.put("\u0434\u0436\u0435\u0439\u043a", List.of("\u0441\u0432\u0435\u0442\u0438\u043b\u044c\u043d\u0438\u043a", "\u0434\u0436\u0435\u0439\u043a\u0430", "\u0442\u044b\u043a\u0432\u0430"));
        m.put("\u043f\u043b\u0430\u0441\u0442", List.of("\u043f\u043b\u0430\u0441\u0442", "\u043b\u0430\u043c\u0438\u043d\u0430\u0440\u0438\u044f", "\u043a\u0443\u0431"));
        m.put("\u0441\u0442\u0430\u043d", List.of("\u0441\u0442\u0430\u043d", "\u0437\u0432\u0435\u0437\u0434\u0430", "\u0437\u0430\u043f\u0440\u0435\u0442"));
        m.put("\u043f\u044b\u043b", List.of("\u044f\u0432\u043d\u0430\u044f", "\u043f\u044b\u043b\u044c", "\u0438\u043d\u0432\u0438\u0437"));
        m.put("\u0430\u0443\u0440", List.of("\u0431\u043e\u0436\u044c\u044f", "\u0430\u0443\u0440\u0430", "\u043c\u0435\u043c\u0431\u0440\u0430\u043d\u0430"));
        m.put("\u0442\u0430\u043b\u0438\u043a", List.of("\u0442\u0430\u043b\u0438\u0441\u043c\u0430\u043d", "\u044d\u0444\u0444\u0435\u043a\u0442"));
        m.put("\u0448\u0430\u0440", List.of("\u0441\u0444\u0435\u0440\u0430", "\u0448\u0430\u0440\u044b"));
        m.put("\u0441\u0444\u0435\u0440", List.of("\u0441\u0444\u0435\u0440\u0430", "\u0442\u0430\u043b\u0438\u0441\u043c\u0430\u043d"));
        m.put("\u043f\u0435\u0440\u043b", List.of("\u044d\u043d\u0434\u0435\u0440", "\u0436\u0435\u043c\u0447\u0443\u0433"));
        m.put("\u0447\u0430\u0440\u043a", List.of("\u0437\u0430\u0447\u0430\u0440\u043e\u0432\u0430\u043d\u043d\u043e\u0435", "\u0437\u043e\u043b\u043e\u0442\u043e\u0435", "\u044f\u0431\u043b\u043e\u043a\u043e"));
        m.put("\u0433\u0435\u043f\u043b", List.of("\u0437\u043e\u043b\u043e\u0442\u043e\u0435", "\u044f\u0431\u043b\u043e\u043a\u043e"));
        m.put("\u0445\u043e\u0440\u0443\u0441", List.of("\u0445\u043e\u0440\u0443\u0441", "\u0442\u0435\u043b\u0435\u043f\u043e\u0440\u0442"));
        m.put("\u0431\u0443\u0440", List.of("\u043a\u0438\u0440\u043a\u0430", "\u0431\u0443\u0440", "\u043a\u043e\u043f\u0430\u043d\u0438\u0435"));
        m.put("/tnt", List.of("\u0434\u0438\u043d\u0430\u043c\u0438\u0442", "tnt", "\u0432\u0437\u0440\u044b\u0432"));
        m.put("\u0432\u0437\u043e\u0440\u0432", List.of("\u0434\u0438\u043d\u0430\u043c\u0438\u0442", "tnt", "\u0440\u0435\u0439\u0434"));
        m.put("\u0430\u0443\u043a", List.of("\u0430\u0443\u043a\u0446\u0438\u043e\u043d", "/ah", "\u0442\u043e\u0440\u0433\u043e\u0432\u043b\u044f"));
        m.put("/ah", List.of("\u0430\u0443\u043a\u0446\u0438\u043e\u043d", "\u0446\u0435\u043d\u0430", "\u0442\u043e\u0432\u0430\u0440"));
        m.put("\u0445\u043f", List.of("\u0437\u0434\u043e\u0440\u043e\u0432\u044c\u0435", "\u0441\u0435\u0440\u0434\u0446\u0430"));
        m.put("\u043f\u0432\u043f", List.of("pvp", "\u0431\u043e\u0439", "\u0434\u0443\u044d\u043b\u044c"));
        m.put("\u043a\u0434", List.of("\u043f\u0435\u0440\u0435\u0437\u0430\u0440\u044f\u0434\u043a\u0430", "\u043a\u0443\u043b\u0434\u0430\u0443\u043d", "\u0432\u0440\u0435\u043c\u044f"));
        m.put("\u0431\u0430\u043d", List.of("\u043f\u0440\u0430\u0432\u0438\u043b\u0430", "\u043f\u0440\u043e\u0432\u0435\u0440\u043a\u0430", "\u0437\u0430\u043f\u0440\u0435\u0449\u0435\u043d"));
        m.put("\u043c\u043e\u0434", List.of("\u043c\u043e\u0434\u0438\u0444\u0438\u043a\u0430\u0446\u0438\u0438", "\u0437\u0430\u043f\u0440\u0435\u0449\u0435\u043d\u043d\u044b\u0435", "\u0440\u0430\u0437\u0440\u0435\u0448\u0435\u043d\u044b"));
        m.put("\u0447\u0438\u0442", List.of("\u043f\u0440\u0430\u0432\u0438\u043b\u0430", "\u043f\u0440\u043e\u0432\u0435\u0440\u043a\u0430", "\u0437\u0430\u043f\u0440\u0435\u0449\u0435\u043d"));
        m.put("\u043a\u0440\u0430\u0444\u0442", List.of("\u043a\u0440\u0430\u0444\u0442", "\u0440\u0435\u0446\u0435\u043f\u0442", "\u0432\u0435\u0440\u0441\u0442\u0430\u043a"));
        m.put("\u0441\u043f\u0430\u0432\u043d", List.of("\u0441\u043f\u0430\u0432\u043d\u0435\u0440", "\u0437\u043e\u043b\u043e\u0442\u043e\u0439", "\u043c\u043e\u0431\u044b"));
        m.put("\u043f\u0440\u0438\u0432\u0430\u0442", List.of("\u0440\u0435\u0433\u0438\u043e\u043d", "\u0431\u043b\u043e\u043a", "\u043f\u0440\u0438\u0432\u0430\u0442"));
        m.put("\u043e\u0441\u0442\u0440\u043e\u0442", List.of("\u043e\u0441\u0442\u0440\u043e\u0442\u0430", "sharpness", "\u0443\u0440\u043e\u043d", "\u043c\u0435\u0447", "\u0442\u043e\u043f\u043e\u0440", "\u0437\u0430\u0447\u0430\u0440\u043e\u0432\u0430\u043d\u0438\u0435"));
        m.put("sharp", List.of("\u043e\u0441\u0442\u0440\u043e\u0442\u0430", "\u0443\u0440\u043e\u043d", "\u043c\u0435\u0447"));
        m.put("\u0437\u0430\u0449\u0438\u0442", List.of("\u0437\u0430\u0449\u0438\u0442\u0430", "protection", "\u0431\u0440\u043e\u043d\u044f", "\u0441\u043d\u0438\u0436\u0435\u043d\u0438\u0435", "\u0443\u0440\u043e\u043d"));
        m.put("\u043d\u0435\u0432\u0435\u0441\u043e\u043c", List.of("\u043d\u0435\u0432\u0435\u0441\u043e\u043c\u043e\u0441\u0442\u044c", "\u043f\u0430\u0434\u0435\u043d\u0438\u0435", "\u0431\u043e\u0442\u0438\u043d\u043a\u0438"));
        m.put("\u043f\u043e\u0447\u0438\u043d", List.of("\u043f\u043e\u0447\u0438\u043d\u043a\u0430", "\u043e\u043f\u044b\u0442", "\u043f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u044c", "\u0440\u0435\u043c\u043e\u043d\u0442"));
        m.put("\u043f\u0440\u043e\u0447\u043d", List.of("\u043f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u044c", "\u0431\u0440\u043e\u043d\u044f", "\u0438\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442"));
        m.put("\u0434\u043e\u0431\u044b\u0447", List.of("\u0434\u043e\u0431\u044b\u0447\u0430", "\u043b\u0443\u0442", "\u043c\u043e\u0431\u044b", "\u0434\u0440\u043e\u043f"));
        m.put("\u0443\u0434\u0430\u0447", List.of("\u0443\u0434\u0430\u0447\u0430", "\u0440\u0443\u0434\u044b", "\u043a\u0438\u0440\u043a\u0430", "\u0434\u0440\u043e\u043f"));
        m.put("\u0437\u0430\u0433\u043e\u0432\u043e\u0440", List.of("\u0437\u0430\u0433\u043e\u0432\u043e\u0440", "\u043e\u0433\u043e\u043d\u044c", "\u0433\u043e\u0440\u0435\u043d\u0438\u0435"));
        m.put("\u043e\u0442\u0434\u0430\u0447", List.of("\u043e\u0442\u0434\u0430\u0447\u0430", "\u043e\u0442\u043a\u0438\u0434\u044b\u0432\u0430\u043d\u0438\u0435", "\u043c\u0435\u0447"));
        m.put("\u043a\u0440\u0438\u0442", List.of("\u043a\u0440\u0438\u0442", "\u043a\u0440\u0438\u0442\u0438\u0447\u0435\u0441\u043a\u0438\u0439", "\u0443\u0440\u043e\u043d", "\u043f\u0440\u044b\u0436\u043e\u043a"));
        m.put("\u0449\u0438\u0442", List.of("\u0449\u0438\u0442", "\u0442\u043e\u043f\u043e\u0440", "\u043a\u0434", "\u0431\u043b\u043e\u043a"));
        m.put("\u0442\u044f\u0433\u0443\u043d", List.of("\u0442\u044f\u0433\u0443\u043d", "\u0442\u0440\u0435\u0437\u0443\u0431\u0435\u0446", "\u043f\u043e\u043b\u0435\u0442", "\u0432\u043e\u0434\u0430"));
        m.put("\u043f\u0440\u043e\u043d\u0437\u0430\u043d", List.of("\u043f\u0440\u043e\u043d\u0437\u0430\u043d\u0438\u0435", "\u0442\u0440\u0435\u0437\u0443\u0431\u0435\u0446", "\u0443\u0440\u043e\u043d"));
        return m;
    }

    private static String stemWord(String word) {
        String[] suffixes;
        if (word.length() <= 4) {
            return word;
        }
        for (String s : suffixes = new String[]{"\u0430\u043c\u0438", "\u044f\u043c\u0438", "\u043e\u0433\u043e", "\u0435\u043c\u0443", "\u044b\u043c\u0438", "\u0438\u043c\u0438", "\u043e\u0441\u0442\u044c", "\u0435\u043d\u0438\u0435", "\u0430\u043d\u0438\u0435", "\u0430\u0442\u044c", "\u044f\u0442\u044c", "\u0438\u0442\u044c", "\u0435\u0442\u044c", "\u043e\u0432\u0430\u0442\u044c", "\u0443\u0435\u0442", "\u0430\u0435\u0442", "\u044f\u0435\u0442", "\u043e\u0432", "\u0435\u0432", "\u0435\u0439", "\u043e\u0439", "\u0438\u0439", "\u044b\u0439", "\u0430\u044f", "\u044f\u044f", "\u043e\u0435", "\u0435\u0435", "\u0430\u043c", "\u044f\u043c", "\u0430\u0445", "\u044f\u0445", "\u044b\u0445", "\u0438\u0445", "\u043e\u043c", "\u0435\u043c", "\u043a\u0430", "\u043a\u0438", "\u043a\u0443", "\u043a\u0435", "\u043e\u043a", "\u0435\u043a", "\u044b", "\u0438", "\u0430", "\u044f", "\u0443", "\u044e", "\u0435", "\u043e"}) {
            if (word.length() - s.length() < 3 || !word.endsWith(s)) continue;
            return word.substring(0, word.length() - s.length());
        }
        return word;
    }

    private static boolean isStopWord(String w) {
        return w.equals("\u0447\u0442\u043e") || w.equals("\u043a\u0430\u043a") || w.equals("\u0433\u0434\u0435") || w.equals("\u0434\u043b\u044f") || w.equals("\u0438\u043b\u0438") || w.equals("\u044d\u0442\u043e") || w.equals("\u043f\u0440\u043e") || w.equals("\u043f\u0440\u0438") || w.equals("\u043d\u0430") || w.equals("\u043f\u043e") || w.equals("\u0437\u0430") || w.equals("\u043e\u0442") || w.equals("\u0438\u0437") || w.equals("\u043f\u043e\u0434") || w.equals("\u043b\u0438") || w.equals("\u0445\u043e\u043b\u0438\u043a") || w.equals("holyworld") || w.equals("\u0442\u0430\u043a\u043e\u0435") || w.equals("\u0442\u0430\u043a\u043e\u0439") || w.equals("\u043d\u0443\u0436\u043d\u043e") || w.equals("\u043c\u043e\u0436\u043d\u043e") || w.equals("\u0440\u0430\u0431\u043e\u0442\u0430\u0435\u0442") || w.equals("\u0434\u0435\u043b\u0430\u0435\u0442")
                || w.equals("\u0441\u043a\u0430\u0436\u0438") || w.equals("\u043c\u043d\u0435") || w.equals("\u0440\u0430\u0441\u0441\u043a\u0430\u0436\u0438") || w.equals("\u043e\u0431\u044a\u044f\u0441\u043d\u0438") || w.equals("\u043f\u043e\u0434\u0440\u043e\u0431\u043d\u043e") || w.equals("\u0434\u0435\u0442\u0430\u043b\u044c\u043d\u043e") || w.equals("\u043f\u043e\u043d\u044f\u0442\u043d\u043e") || w.equals("\u043f\u0440\u043e\u0441\u0442\u043e") || w.equals("\u043f\u043e\u0436\u0430\u043b\u0443\u0439\u0441\u0442\u0430") || w.equals("\u0434\u0430\u0432\u0430\u0439") || w.equals("\u043f\u043b\u0438\u0437");
    }

    private static String trimBody(String s, int maxLen) {
        if (s == null) {
            return "";
        }
        if (s.length() <= maxLen) {
            return s;
        }
        return s.substring(0, maxLen - 1) + "\u2026";
    }

    private static List<WikiSection> buildBuiltinSections() {
        ArrayList<WikiSection> list = new ArrayList<WikiSection>();
        HolyWikiAssistant.addBuiltin(list, "\u041a\u0430\u0441\u0442\u043e\u043c\u043d\u044b\u0435 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b", "\u0422\u0440\u0430\u043f\u043a\u0430 \u0438 \u0412\u0437\u0440\u044b\u0432\u043d\u0430\u044f \u0442\u0440\u0430\u043f\u043a\u0430", "\u2022 \u0422\u0440\u0430\u043f\u043a\u0430 (\u043d\u0435\u0437\u0435\u0440\u0438\u0442\u043e\u0432\u044b\u0439 \u0441\u043a\u0440\u0430\u043f): \u0441\u043e\u0437\u0434\u0430\u0451\u0442 \u0432\u0440\u0435\u043c\u0435\u043d\u043d\u0443\u044e \u043f\u0440\u043e\u0447\u043d\u0443\u044e \u043a\u043e\u0440\u043e\u0431\u043a\u0443 5x5 \u0432 PvP \u0434\u043b\u044f \u0437\u0430\u043a\u0440\u044b\u0442\u0438\u044f \u0441\u043e\u043f\u0435\u0440\u043d\u0438\u043a\u0430.\n\u2022 \u0412\u0437\u0440\u044b\u0432\u043d\u0430\u044f \u0442\u0440\u0430\u043f\u043a\u0430 (\u043e\u0441\u043a\u043e\u043b\u043e\u043a \u043f\u0440\u0438\u0437\u043c\u0430\u0440\u0438\u043d\u0430): \u0431\u0440\u043e\u0441\u0430\u0435\u0442\u0441\u044f \u043a\u0430\u043a \u0441\u043d\u0430\u0440\u044f\u0434 \u0438 \u0441\u0442\u0430\u0432\u0438\u0442 \u043b\u043e\u0432\u0443\u0448\u043a\u0443 \u0432 \u043c\u0435\u0441\u0442\u0435 \u043f\u043e\u043f\u0430\u0434\u0430\u043d\u0438\u044f.\n\u2022 \u041a\u043e\u043d\u0442\u0440\u0430: \u0445\u043e\u0440\u0443\u0441, \u044d\u043d\u0434\u0435\u0440-\u043f\u0435\u0440\u043b \u0438\u043b\u0438 \u0441\u0432\u043e\u0439 \u043f\u043b\u0430\u0441\u0442/\u043a\u0440\u0438\u0441\u0442\u0430\u043b\u043b \u0432 \u043a\u0440\u0430\u0439.");
        HolyWikiAssistant.addBuiltin(list, "\u041a\u0430\u0441\u0442\u043e\u043c\u043d\u044b\u0435 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b", "\u041a\u043e\u043c \u0441\u043d\u0435\u0433\u0430, \u041f\u043b\u0430\u0441\u0442, \u0421\u0442\u0430\u043d, \u0414\u0435\u0437\u043e\u0440\u0438\u0435\u043d\u0442\u0430\u0446\u0438\u044f", "\u2022 \u041a\u043e\u043c \u0441\u043d\u0435\u0433\u0430: \u0437\u0430\u043c\u043e\u0440\u0430\u0436\u0438\u0432\u0430\u0435\u0442/\u0437\u0430\u043c\u0435\u0434\u043b\u044f\u0435\u0442 \u0446\u0435\u043b\u044c \u0432 \u0440\u0430\u0434\u0438\u0443\u0441\u0435 \u043f\u043e\u043f\u0430\u0434\u0430\u043d\u0438\u044f, \u0443\u0434\u043e\u0431\u043d\u043e \u0434\u043e\u0431\u0438\u0432\u0430\u0442\u044c.\n\u2022 \u041f\u043b\u0430\u0441\u0442: \u0441\u0442\u0430\u0432\u0438\u0442 \u0437\u0430\u0449\u0438\u0442\u043d\u0443\u044e \u0441\u0442\u0435\u043d\u0443 \u0438\u043b\u0438 \u043f\u043b\u0430\u0442\u0444\u043e\u0440\u043c\u0443 \u043d\u0430 \u043d\u0435\u0441\u043a\u043e\u043b\u044c\u043a\u043e \u0441\u0435\u043a\u0443\u043d\u0434.\n\u2022 \u0421\u0442\u0430\u043d (\u0437\u0432\u0435\u0437\u0434\u0430 \u041d\u0435\u0437\u0435\u0440\u0430): \u043d\u0430\u043a\u043b\u0430\u0434\u044b\u0432\u0430\u0435\u0442 \u0437\u0430\u043f\u0440\u0435\u0442 \u0441\u043f\u043e\u0441\u043e\u0431\u043d\u043e\u0441\u0442\u0435\u0439/\u0437\u0430\u043c\u0435\u0434\u043b\u0435\u043d\u0438\u0435 \u0440\u044f\u0434\u043e\u043c.\n\u2022 \u0414\u0435\u0437\u043e\u0440\u0438\u0435\u043d\u0442\u0430\u0446\u0438\u044f: \u0441\u0431\u0438\u0432\u0430\u0435\u0442 \u044d\u0444\u0444\u0435\u043a\u0442\u044b/\u043e\u0440\u0438\u0435\u043d\u0442\u0430\u0446\u0438\u044e \u0438 \u0434\u0430\u0451\u0442 \u0441\u0438\u043b\u044c\u043d\u044b\u0439 \u0434\u0435\u0431\u0430\u0444 \u0432\u043e\u043a\u0440\u0443\u0433.\n\u2022 \u042f\u0432\u043d\u0430\u044f \u043f\u044b\u043b\u044c \u0438 \u0411\u043e\u0436\u044c\u044f \u0430\u0443\u0440\u0430: \u0441\u043d\u0438\u043c\u0430\u0435\u0442/\u0440\u0430\u0441\u043a\u0440\u044b\u0432\u0430\u0435\u0442 \u044d\u0444\u0444\u0435\u043a\u0442\u044b \u0432\u043e\u043a\u0440\u0443\u0433 \u0432 \u0440\u0430\u0434\u0438\u0443\u0441\u0435 \u0434\u0435\u0439\u0441\u0442\u0432\u0438\u044f.");
        HolyWikiAssistant.addBuiltin(list, "\u041a\u0430\u0441\u0442\u043e\u043c\u043d\u044b\u0435 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b", "\u0414\u0438\u043d\u0430\u043c\u0438\u0442\u044b (/tnt) \u0438 \u0440\u0435\u0439\u0434\u044b", "\u041d\u0430 HolyWorld \u0434\u043e\u0441\u0442\u0443\u043f\u043d\u044b \u043e\u0441\u043e\u0431\u044b\u0435 \u0432\u0438\u0434\u044b \u0434\u0438\u043d\u0430\u043c\u0438\u0442\u0430 \u0438 \u0441\u0432\u0435\u0442\u0438\u043b\u044c\u043d\u0438\u043a \u0414\u0436\u0435\u0439\u043a\u0430 \u0434\u043b\u044f \u0440\u0435\u0439\u0434\u0430 \u0437\u0430\u0449\u0438\u0449\u0451\u043d\u043d\u044b\u0445 \u0431\u0430\u0437 \u0438\u0437 \u043e\u0431\u0441\u0438\u0434\u0438\u0430\u043d\u0430 \u0438 \u0432\u043e\u0434\u044b. \u041e\u0431\u044b\u0447\u043d\u044b\u0439 TNT, \u0443\u0441\u0438\u043b\u0435\u043d\u043d\u044b\u0435 TNT (B/C/D \u0438 \u0434\u0440.) \u0440\u0430\u0437\u043b\u0438\u0447\u0430\u044e\u0442\u0441\u044f \u043c\u043e\u0449\u043d\u043e\u0441\u0442\u044c\u044e \u0432\u0437\u0440\u044b\u0432\u0430 \u0438 \u0441\u043f\u043e\u0441\u043e\u0431\u043d\u043e\u0441\u0442\u044c\u044e \u043f\u0440\u043e\u0431\u0438\u0432\u0430\u0442\u044c \u043e\u0431\u0441\u0438\u0434\u0438\u0430\u043d/\u0432\u043e\u0434\u0443. \u0418\u0441\u043f\u043e\u043b\u044c\u0437\u0443\u0439 /tnt \u0438\u043b\u0438 \u0441\u043c\u043e\u0442\u0440\u0438 \u043a\u0440\u0430\u0444\u0442\u044b \u043d\u0430 wiki.holyworld.me.");
        HolyWikiAssistant.addBuiltin(list, "\u0421\u0444\u0435\u0440\u044b \u0438 \u0422\u0430\u043b\u0438\u0441\u043c\u0430\u043d\u044b", "\u0421\u0444\u0435\u0440\u044b, \u0422\u0430\u043b\u0438\u0441\u043c\u0430\u043d\u044b \u0438 \u0410\u0440\u0442\u0435\u0444\u0430\u043a\u0442\u044b", "\u0421\u0444\u0435\u0440\u044b \u0432 \u043b\u0435\u0432\u043e\u0439 \u0440\u0443\u043a\u0435 \u0438 \u0422\u0430\u043b\u0438\u0441\u043c\u0430\u043d\u044b \u0432 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u0435 \u0434\u0430\u044e\u0442 \u043f\u0430\u0441\u0441\u0438\u0432\u043d\u044b\u0435 \u0431\u043e\u043d\u0443\u0441\u044b (\u0443\u0440\u043e\u043d, \u0431\u0440\u043e\u043d\u044f, \u0441\u043a\u043e\u0440\u043e\u0441\u0442\u044c, \u0441\u043e\u043f\u0440\u043e\u0442\u0438\u0432\u043b\u0435\u043d\u0438\u0435, \u0443\u0434\u0430\u0447\u0430). \u0420\u0430\u0437\u043b\u0438\u0447\u0430\u044e\u0442\u0441\u044f \u043f\u043e \u0442\u0438\u0440\u0443 \u0438 \u0445\u0430\u0440\u0430\u043a\u0442\u0435\u0440\u0438\u0441\u0442\u0438\u043a\u0430\u043c \u2014 \u0447\u0435\u043c \u0432\u044b\u0448\u0435 \u0442\u0438\u0440, \u0442\u0435\u043c \u0441\u0438\u043b\u044c\u043d\u0435\u0435 \u043f\u0440\u0438\u0440\u043e\u0441\u0442, \u043d\u043e \u0447\u0430\u0441\u0442\u043e \u0435\u0441\u0442\u044c \u0448\u0442\u0440\u0430\u0444\u044b \u043a \u0434\u0440\u0443\u0433\u043e\u043c\u0443 \u0441\u0442\u0430\u0442\u0443.");
        HolyWikiAssistant.addBuiltin(list, "\u041f\u0440\u0430\u0432\u0438\u043b\u0430 HolyWorld", "\u0420\u0430\u0437\u0440\u0435\u0448\u0451\u043d\u043d\u044b\u0435 \u0438 \u0437\u0430\u043f\u0440\u0435\u0449\u0451\u043d\u043d\u044b\u0435 \u043c\u043e\u0434\u044b (2.4)", "\u2022 \u0417\u0430\u043f\u0440\u0435\u0449\u0435\u043d\u044b (IP-\u0431\u0430\u043d): \u0447\u0438\u0442-\u043a\u043b\u0438\u0435\u043d\u0442\u044b, ESP/\u043f\u043e\u0434\u0441\u0432\u0435\u0442\u043a\u0430 \u043c\u043e\u0434\u0435\u043b\u0435\u0439 \u0438 \u0445\u0438\u0442\u0431\u043e\u043a\u0441\u043e\u0432, \u0442\u0440\u0435\u0439\u0441\u0435\u0440\u044b \u043a \u0438\u0433\u0440\u043e\u043a\u0430\u043c, Trajectories/Predict, ElytraSwap, \u0430\u0432\u0442\u043e\u043a\u043b\u0438\u043a\u0435\u0440\u044b, \u043c\u0430\u043a\u0440\u043e\u0441\u044b \u043d\u0430 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c \u0438 \u0430\u0432\u0442\u043e\u0431\u0430\u0439.\n\u2022 \u0420\u0430\u0437\u0440\u0435\u0448\u0435\u043d\u044b: \u0432\u0438\u0437\u0443\u0430\u043b\u044c\u043d\u044b\u0435 HUD-\u0438\u043d\u0434\u0438\u043a\u0430\u0442\u043e\u0440\u044b, HP-\u0438\u043d\u0434\u0438\u043a\u0430\u0442\u043e\u0440\u044b, \u0443\u0441\u0438\u043b\u0435\u043d\u043d\u044b\u0435 \u0447\u0430\u0441\u0442\u0438\u0446\u044b, \u043f\u0440\u0438\u0446\u0435\u043b\u044b, ViewModel, \u043e\u043f\u0442\u0438\u043c\u0438\u0437\u0430\u0446\u0438\u044f FPS \u0438 STV0l VIZUAL.");
        HolyWikiAssistant.addBuiltin(list, "\u0421\u043f\u0430\u0432\u043d\u0435\u0440\u044b \u0438 \u042d\u043a\u043e\u043d\u043e\u043c\u0438\u043a\u0430", "\u0417\u043e\u043b\u043e\u0442\u043e\u0439 \u0441\u043f\u0430\u0432\u043d\u0435\u0440 \u0438 /ah", "\u2022 \u0417\u043e\u043b\u043e\u0442\u043e\u0439 \u0441\u043f\u0430\u0432\u043d\u0435\u0440: \u043c\u043e\u0436\u043d\u043e \u0434\u043e\u0431\u044b\u0442\u044c \u0448\u0451\u043b\u043a\u043e\u0432\u044b\u043c \u043a\u0430\u0441\u0430\u043d\u0438\u0435\u043c, \u0443\u043b\u0443\u0447\u0448\u0430\u0442\u044c \u0438 \u043c\u0435\u043d\u044f\u0442\u044c \u043c\u043e\u0431\u043e\u0432 \u0434\u043b\u044f \u0444\u0430\u0440\u043c\u0430 \u043c\u043e\u043d\u0435\u0442 \u0438 \u0440\u0435\u0441\u0443\u0440\u0441\u043e\u0432.\n\u2022 /ah: \u0441\u0435\u0440\u0432\u0435\u0440\u043d\u044b\u0439 \u0430\u0443\u043a\u0446\u0438\u043e\u043d. \u0412 STV0l VIZUAL \u0432\u0441\u0442\u0440\u043e\u0435\u043d \u043f\u043e\u043c\u043e\u0449\u043d\u0438\u043a /ah, \u043a\u043e\u0442\u043e\u0440\u044b\u0439 \u0441\u0440\u0430\u0437\u0443 \u043f\u0435\u0440\u0435\u0432\u043e\u0434\u0438\u0442 \u043e\u0431\u0449\u0443\u044e \u0446\u0435\u043d\u0443 \u0441\u0442\u0430\u043a\u0430 \u0432 \u0446\u0435\u043d\u0443 \u0437\u0430 1 \u0448\u0442\u0443\u043a\u0443 \u043f\u0440\u0438 \u043d\u0430\u0432\u0435\u0434\u0435\u043d\u0438\u0438!");
        HolyWikiAssistant.addEnchantAndMechanicSections(list);
        return list;
    }

    private static void addEnchantAndMechanicSections(List<WikiSection> list) {
        addBuiltin(list, "Зачарования", "Острота (Sharpness I–V)",
                "Как работает Острота простыми словами:\n"
                + "• Это универсальный чар на меч или топор — увеличивает урон по ВСЕМ мобам и игрокам.\n"
                + "• Точная прибавка в Java 1.21: 0.5 × уровень + 0.5:\n"
                + "  Острота I = +1.0 урона | II = +1.5 | III = +2.0 | IV = +2.5 | V = +3.0 урона (0.5–1.5 сердца сверху!).\n"
                + "• Пример с Незеритовым мечом (база 8 урона): с Остротой V обычный удар бьёт 11 урона.\n"
                + "• Важный нюанс с критом: при крите (прыжок вниз, удар в падении) ×1.5 умножает ТОЛЬКО базовый урон (8 × 1.5 = 12), а Острота прибавляется сверху: 12 + 3 = 15 урона до брони!\n"
                + "• С топором: Острота V на незерит-топоре (10 базы) даёт 13 урона, крит = 18 урона.\n"
                + "• Для PvP против игроков ВСЕГДА бери Остроту (Небесная кара и Бич работают только по мобам).");

        addBuiltin(list, "Зачарования", "Защита (Protection) и броня",
                "Как работает Защита на броне:\n"
                + "• Защита I–IV снижает ЛЮБОЙ урон (удары, стрелы, огонь, падение, взрывы, зелья).\n"
                + "• Каждый уровень даёт +4% снижения урона (максимум 80% от чар).\n"
                + "• Полный сет Защита IV (4 вещи × 4 = 16 уровней) режет 64% оставшегося урона ПОСЛЕ самой брони!\n"
                + "• Огнеупорность / Взрывоустойчивость / Защита от снарядов дают по +8% за уровень, но только от одного типа урона.\n"
                + "• Идеал в PvP: Шлем, Нагрудник и Ботинки — Защита IV; Штаны иногда ставят Взрывоустойчивость IV против кристаллов/якорей.");

        addBuiltin(list, "Зачарования", "Невесомость, Починка и Прочность",
                "• Невесомость IV (ботинки): снижает урон от падения на 48% и суммируется с Защитой IV до капа 80% — спасает при пёрлах и падениях с высоты!\n"
                + "• Починка (Mending): весь подбираемый опыт сразу чинит надетую броню или предмет в руке (1 XP = +2 прочности).\n"
                + "• Прочность III (Unbreaking): инструменты/оружие служат в ~4 раза дольше, а броня — примерно на 43% дольше (меньше шансов сгореть в сете за долгий файт).");

        addBuiltin(list, "Зачарования", "Заговор огня, Отдача, Добыча, Разящий клинок",
                "• Заговор огня I/II: поджигает цель на 4 сек (I = 3 урона) или 8 сек (II = 7 урона) и сразу жарит мясо с животных. В PvP мешает обзор врагу (если нет Огнестойкости).\n"
                + "• Отдача (Knockback I/II): сильно отталкивает врага. В комбо-PvP часто НЕ ставят на основной меч, чтобы не отбивать противника из радиуса ударов, но удобно скидывать в бездну.\n"
                + "• Разящий клинок I–III: усиливает круговой удар меча по нескольким мобам (до 75% урона по целям рядом) — топ для фармилок.\n"
                + "• Добыча III (Looting): +3 к максимуму дропа с мобов и выше шанс редкого лута (головы, жемчуг, стержни).");

        addBuiltin(list, "Зачарования", "Лук, Арбалет и Трезубец (Сила, Тягун, Пронзание)",
                "• Сила V (Power): увеличивает урон лука на +150% (обычная стрела до ~25 урона!).\n"
                + "• Бесконечность vs Починка: на лук нельзя поставить оба — для долгих рейдов Бесконечность, для топовых луков с опытом Починка.\n"
                + "• Быстрая перезарядка III (арбалет): сокращает зарядку до 0.5 сек (быстрее лука!).\n"
                + "• Мультивыстрел (3 стрелы/фейерверка веером) несовместим с Пронзающей стрелой (пробивает щит насквозь!).\n"
                + "• Тягун III (Riptide): запускает тебя в полёт в воде или под дождём, а Пронзание V бьёт дополнительно +12.5 урона по водным мобам.");

        addBuiltin(list, "Механики PvP", "Криты, Щит, Топор, Тотем и Яблоки",
                "• Критический удар (Крит): бей ровно в момент, когда падаешь вниз после прыжка (без спринта в момент удара — спринт сбивает крит на первый удар!). Даёт ×1.5 к базовому урону.\n"
                + "• Топор против Щита: удар топором гарантированно отключает щит противника на 5 секунд (с задержкой КД).\n"
                + "• Незеритовая броня: каждая часть даёт +10% защиты от откидывания (полный сет = -40% откидывания) + не горит в лаве.\n"
                + "• Гепл (Золотое яблоко): 4с регенерации II + 2 мин поглощения (2 жёлтых сердца). Чарка: 20с регенерации II, 5 мин огнестойкости + сопротивление I (снижает весь урон на 20%).\n"
                + "• Тотем в левой руке: спасает от смертельного удара, оставляя 1 HP, сбрасывает эффекты и даёт реген II + огнестойкость + 4с поглощения.");

        addBuiltin(list, "STV0l VIZUAL", "Правило 2.4 HolyWorld, Меню и Боард",
                "• HolyWorld-режим (включён по умолчанию): ограничивает моргание прочности брони только своей бронёй — всё остальное чистый HUD/визуал/FPS по Правилу 2.4!\n"
                + "• Меню (Right Shift): перетаскивается за верхнюю шапку в любое место, размер меняется кнопками «- / +» вверху справа или за правый нижний уголок.\n"
                + "• Боард (Scoreboard): открой «Редактор HUD» в меню, схвати правый боард мышкой и перетащи куда удобно, колёсиком меняй масштаб.\n"
                + "• PvP-фишки: Индикатор крита (золотой прицел в момент крита), КТ 15с (таймер боя над хотбаром), счётчик Тотемов и скрытие спирали зелий от 1-го лица.\n"
                + "• FPS: Culling сундуков, голов и флагов на расстоянии (вкладка «FPS и Запуск»).");
    }

    private static void addBuiltin(List<WikiSection> list, String page, String heading, String body) {
        HolyWikiAssistant.addSection(list, page, heading, body);
    }

    public record WikiAnswer(String title, String body, boolean fromLiveWiki) {
    }

    private record ScoredSection(WikiSection section, double score) {
    }

    private record WikiSection(String pageTitle, String heading, String cleanBody, List<String> lines, String titleNorm, Map<String, Integer> stemFreq, int tokenCount) {
    }
}

