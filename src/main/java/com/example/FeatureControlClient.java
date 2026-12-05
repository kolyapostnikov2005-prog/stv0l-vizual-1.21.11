package com.example;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implements HolyWorld In-Game API: Feature Control on channel {@code liteapi:feature-control}.
 * Queries {@code checkFeatures} on join and safely hides/disables any server-blocked features.
 */
public final class FeatureControlClient {
    public static final Identifier CHANNEL_ID = Identifier.fromNamespaceAndPath("liteapi", "feature-control");
    public static final String CLIENT_ID = "stv0l-vizual";
    private static final long RATE_LIMIT_MS = 10_000L;
    private static final Logger LOGGER = LoggerFactory.getLogger("stv0l_vizual");

    public static final List<String> ALL_FEATURES = List.of(
            "watermark",
            "cooldowns",
            "buffs",
            "armorhud",
            "teammatearmor",
            "targethud",
            "eventshud",
            "keystrokes",
            "auctionhelper",
            "scoreboard",
            "totemhud",
            "combattimer",
            "critindicator",
            "useprogress",
            "hidepotionparticles",
            "togglesprint",
            "customcrosshair",
            "hitmarker",
            "zoom",
            "freelook",
            "totemalert",
            "numericenchants",
            "armorenchant",
            "armorblink",
            "chinahat",
            "jumpcircles",
            "lowfire",
            "nohurtcam",
            "fullbright",
            "blockoverlay",
            "viewmodel",
            "fastboot",
            "fpsstabilizer",
            "blockentitycull",
            "holyassistant",
            "binds",
            "replay",
            "aspectratio",
            "trails",
            "orbitcrystals",
            "halo",
            "feetaura",
            "hitparticles",
            "worldparticles"
    );

    private static final ConcurrentHashMap<String, CompletableFuture<List<String>>> PENDING = new ConcurrentHashMap<>();
    private static volatile Set<String> blockedFeatures = Collections.emptySet();
    private static volatile List<String> rawBlocklist = List.of();
    private static volatile long lastRequestMs = 0L;
    private static volatile boolean apiVerified = false;
    private static volatile String statusText = "LiteAPI: \u043e\u0436\u0438\u0434\u0430\u043d\u0438\u0435 \u0441\u0435\u0440\u0432\u0435\u0440\u0430";
    private static volatile boolean registered = false;

    private FeatureControlClient() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        PayloadTypeRegistry.playC2S().register(RawJsonPayload.TYPE, RawJsonPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(RawJsonPayload.TYPE, RawJsonPayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(RawJsonPayload.TYPE, (payload, context) -> {
            handleIncomingJson(payload.json(), context.client());
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            resetBlocklist();
            if (client != null && !client.isLocalServer()) {
                statusText = "LiteAPI: \u0437\u0430\u043f\u0440\u043e\u0441 checkFeatures...";
                client.execute(() -> sendCheckFeatures(client, true, false));
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            resetBlocklist();
        });
    }

    public static void resetBlocklist() {
        blockedFeatures = Collections.emptySet();
        rawBlocklist = List.of();
        PENDING.clear();
        lastRequestMs = 0L;
        apiVerified = false;
        statusText = "LiteAPI: \u043e\u0436\u0438\u0434\u0430\u043d\u0438\u0435 \u0441\u0435\u0440\u0432\u0435\u0440\u0430";
    }

    private static String normalizeId(String featureId) {
        return featureId.trim().toLowerCase(Locale.ROOT).replace("-", "").replace("_", "");
    }

    public static boolean isBlocked(String featureId) {
        if (featureId == null || blockedFeatures.isEmpty()) {
            return false;
        }
        return blockedFeatures.contains(normalizeId(featureId));
    }

    public static boolean isActive(String featureId, boolean enabledSetting) {
        return enabledSetting && !isBlocked(featureId);
    }

    public static boolean isApiVerified() {
        return apiVerified;
    }

    public static String getBadgeText() {
        return statusText;
    }

    public static List<String> getRawBlocklist() {
        return rawBlocklist;
    }

    /**
     * Requests a feature check if at least 10 seconds have passed since the previous request.
     */
    public static void requestCheckOnToggle() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.isLocalServer() || mc.getConnection() == null) {
            return;
        }
        sendCheckFeatures(mc, false, false);
    }

    /**
     * Triggered from the menu button to verify API connectivity & display feedback in chat/UI.
     */
    public static void requestManualVerify(Minecraft client) {
        if (client == null || client.player == null || client.getConnection() == null || client.isLocalServer()) {
            NotificationManager.push("LiteAPI", "\u0417\u0430\u0439\u0434\u0438 \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440 HolyWorld \u0434\u043b\u044f \u043f\u0440\u043e\u0432\u0435\u0440\u043a\u0438 API", false);
            return;
        }
        long elapsed = System.currentTimeMillis() - lastRequestMs;
        if (lastRequestMs > 0L && elapsed < RATE_LIMIT_MS) {
            long waitSec = Math.max(1L, (RATE_LIMIT_MS - elapsed + 999L) / 1000L);
            if (apiVerified) {
                String msg = String.format("[STV0l LiteAPI] client=%s | ok=true | blocklist=%s (\u043f\u043e\u0432\u0442\u043e\u0440 \u0447\u0435\u0440\u0435\u0437 %d\u0441)", CLIENT_ID, rawBlocklist, waitSec);
                client.player.displayClientMessage(Component.literal("\u00a7b" + msg), false);
                NotificationManager.push("LiteAPI \u2713", "blocklist=" + rawBlocklist, false);
            } else {
                NotificationManager.push("LiteAPI", "\u041b\u0438\u043c\u0438\u0442: \u043f\u043e\u0434\u043e\u0436\u0434\u0438 " + waitSec + "\u0441", false);
            }
            return;
        }
        sendCheckFeatures(client, false, true);
    }

    private static CompletableFuture<List<String>> sendCheckFeatures(Minecraft client, boolean forceIgnoreTimer, boolean notifyInChat) {
        if (client == null || client.getConnection() == null || client.isLocalServer()) {
            return CompletableFuture.completedFuture(List.of());
        }
        long now = System.currentTimeMillis();
        if (!forceIgnoreTimer && now - lastRequestMs < RATE_LIMIT_MS) {
            return CompletableFuture.completedFuture(List.copyOf(rawBlocklist));
        }
        lastRequestMs = now;

        String reqId = UUID.randomUUID().toString();
        JsonArray featuresArr = new JsonArray();
        for (String f : ALL_FEATURES) {
            featuresArr.add(f);
        }

        JsonObject payloadObj = new JsonObject();
        payloadObj.addProperty("client", CLIENT_ID);
        payloadObj.add("features", featuresArr);

        JsonObject envelope = new JsonObject();
        envelope.addProperty("id", reqId);
        envelope.addProperty("method", "checkFeatures");
        envelope.add("payload", payloadObj);

        CompletableFuture<List<String>> future = new CompletableFuture<>();
        PENDING.put(reqId, future);

        try {
            LOGGER.info("[STV0l LiteAPI] -> {} id={} client={} features={}", CHANNEL_ID, reqId, CLIENT_ID, ALL_FEATURES.size());
            ClientPlayNetworking.send(new RawJsonPayload(envelope.toString()));
        } catch (Throwable t) {
            LOGGER.warn("[STV0l LiteAPI] send error: {}", t.getMessage());
            PENDING.remove(reqId);
            statusText = "LiteAPI: \u043e\u0448\u0438\u0431\u043a\u0430 \u043e\u0442\u043f\u0440\u0430\u0432\u043a\u0438";
            future.completeExceptionally(t);
            return future;
        }

        return future
                .orTimeout(5, TimeUnit.SECONDS)
                .whenComplete((res, ex) -> {
                    PENDING.remove(reqId);
                    if (ex != null) {
                        apiVerified = false;
                        statusText = "LiteAPI: \u043d\u0435\u0442 \u043e\u0442\u0432\u0435\u0442\u0430 \u0441\u0435\u0440\u0432\u0435\u0440\u0430";
                        LOGGER.info("[STV0l LiteAPI] no response on {} within 5s", CHANNEL_ID);
                        if (notifyInChat && client.player != null) {
                            client.execute(() -> client.player.displayClientMessage(
                                    Component.literal("\u00a7e[STV0l LiteAPI] \u0421\u0435\u0440\u0432\u0435\u0440 \u043d\u0435 \u043e\u0442\u0432\u0435\u0442\u0438\u043b \u043f\u043e \u043a\u0430\u043d\u0430\u043b\u0443 liteapi:feature-control"), false));
                        }
                    } else if (notifyInChat && client.player != null) {
                        client.execute(() -> {
                            String line = String.format("\u00a7a[STV0l LiteAPI] \u2713 client=%s | ok=true | blocklist=%s", CLIENT_ID, res);
                            client.player.displayClientMessage(Component.literal(line), false);
                            NotificationManager.push("LiteAPI \u2713", "blocklist=" + res, false);
                        });
                    }
                });
    }

    private static void handleIncomingJson(String rawJson, Minecraft client) {
        if (rawJson == null || rawJson.isBlank()) {
            return;
        }
        try {
            JsonElement parsed = JsonParser.parseString(rawJson);
            if (!parsed.isJsonObject()) {
                return;
            }
            JsonObject root = parsed.getAsJsonObject();

            // Push event without id/ok
            if (root.has("event") && !root.has("id")) {
                JsonObject evPayload = root.has("payload") && root.get("payload").isJsonObject()
                        ? root.getAsJsonObject("payload") : null;
                if (evPayload != null && evPayload.has("blocklist") && evPayload.get("blocklist").isJsonArray()) {
                    List<String> list = extractBlocklist(evPayload.getAsJsonArray("blocklist"));
                    LOGGER.info("[STV0l LiteAPI] <- push event blocklist={}", list);
                    applyBlocklist(list, client);
                }
                return;
            }

            String id = root.has("id") && !root.get("id").isJsonNull() ? root.get("id").getAsString() : null;
            boolean ok = root.has("ok") && root.get("ok").isJsonPrimitive() && root.get("ok").getAsBoolean();
            if (!ok) {
                String error = root.has("error") && !root.get("error").isJsonNull() ? root.get("error").getAsString() : "UNKNOWN";
                LOGGER.warn("[STV0l LiteAPI] <- error={} id={}", error, id);
                statusText = "LiteAPI: " + error;
                if ("RATE_LIMITED".equals(error)) {
                    lastRequestMs = System.currentTimeMillis();
                }
                if (id != null) {
                    CompletableFuture<List<String>> f = PENDING.remove(id);
                    if (f != null) {
                        f.complete(List.copyOf(rawBlocklist));
                    }
                }
                return;
            }

            JsonObject payload = root.has("payload") && root.get("payload").isJsonObject()
                    ? root.getAsJsonObject("payload") : null;
            List<String> list = payload != null && payload.has("blocklist") && payload.get("blocklist").isJsonArray()
                    ? extractBlocklist(payload.getAsJsonArray("blocklist"))
                    : List.of();

            LOGGER.info("[STV0l LiteAPI] <- ok=true id={} blocklist={}", id, list);
            applyBlocklist(list, client);
            if (id != null) {
                CompletableFuture<List<String>> f = PENDING.remove(id);
                if (f != null) {
                    f.complete(list);
                }
            }
        } catch (Throwable t) {
            LOGGER.warn("[STV0l LiteAPI] parse failure: {}", t.getMessage());
        }
    }

    private static List<String> extractBlocklist(JsonArray arr) {
        List<String> out = new ArrayList<>(arr.size());
        for (JsonElement el : arr) {
            if (el != null && el.isJsonPrimitive()) {
                String val = el.getAsString().trim();
                if (!val.isEmpty()) {
                    out.add(val);
                }
            }
        }
        return out;
    }

    private static void applyBlocklist(List<String> list, Minecraft client) {
        rawBlocklist = List.copyOf(list);
        apiVerified = true;
        statusText = list.isEmpty()
                ? "LiteAPI \u2713 (0 \u0431\u043b\u043e\u043a.)"
                : "LiteAPI \u2713 (\u0441\u043a\u0440\u044b\u0442\u043e: " + list.size() + ")";

        Set<String> normalized = new HashSet<>();
        for (String item : list) {
            normalized.add(normalizeId(item));
        }
        Set<String> next = normalized.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(normalized);
        boolean changed = !next.equals(blockedFeatures);
        blockedFeatures = next;
        if (changed && client != null) {
            client.execute(() -> {
                if (client.screen instanceof VisualsMenuScreen) {
                    client.setScreen(new VisualsMenuScreen());
                } else if (client.screen instanceof HudEditorScreen) {
                    client.setScreen(new HudEditorScreen());
                } else if (client.screen instanceof HolyAiChatScreen && isBlocked("holyassistant")) {
                    client.setScreen(null);
                }
            });
        }
    }

    public record RawJsonPayload(String json) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<RawJsonPayload> TYPE = new CustomPacketPayload.Type<>(CHANNEL_ID);
        public static final StreamCodec<RegistryFriendlyByteBuf, RawJsonPayload> CODEC = StreamCodec.of(
                (buf, payload) -> buf.writeBytes(payload.json().getBytes(StandardCharsets.UTF_8)),
                buf -> {
                    byte[] bytes = new byte[buf.readableBytes()];
                    buf.readBytes(bytes);
                    return new RawJsonPayload(new String(bytes, StandardCharsets.UTF_8));
                }
        );

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
