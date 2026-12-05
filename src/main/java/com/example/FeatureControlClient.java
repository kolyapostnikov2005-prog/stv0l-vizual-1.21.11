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
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Implements HolyWorld In-Game API: Feature Control on channel {@code liteapi:feature-control}.
 * Queries {@code checkFeatures} on join and safely hides/disables any server-blocked features.
 */
public final class FeatureControlClient {
    public static final Identifier CHANNEL_ID = Identifier.fromNamespaceAndPath("liteapi", "feature-control");
    public static final String CLIENT_ID = "stv0l-vizual";
    private static final long RATE_LIMIT_MS = 10_000L;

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
    private static volatile long lastRequestMs = 0L;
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
                client.execute(() -> sendCheckFeatures(client, true));
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            resetBlocklist();
        });
    }

    public static void resetBlocklist() {
        blockedFeatures = Collections.emptySet();
        PENDING.clear();
        lastRequestMs = 0L;
    }

    public static boolean isBlocked(String featureId) {
        if (featureId == null || blockedFeatures.isEmpty()) {
            return false;
        }
        return blockedFeatures.contains(featureId.toLowerCase(Locale.ROOT));
    }

    public static boolean isActive(String featureId, boolean enabledSetting) {
        return enabledSetting && !isBlocked(featureId);
    }

    public static boolean areAnyBlocked(String... featureIds) {
        if (featureIds == null || blockedFeatures.isEmpty()) {
            return false;
        }
        for (String id : featureIds) {
            if (isBlocked(id)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Requests a feature check if at least 10 seconds have passed since the previous request.
     */
    public static void requestCheckOnToggle() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.isLocalServer() || mc.getConnection() == null) {
            return;
        }
        sendCheckFeatures(mc, false);
    }

    private static CompletableFuture<List<String>> sendCheckFeatures(Minecraft client, boolean forceIgnoreTimer) {
        if (client == null || client.getConnection() == null || client.isLocalServer()) {
            return CompletableFuture.completedFuture(List.of());
        }
        long now = System.currentTimeMillis();
        if (!forceIgnoreTimer && now - lastRequestMs < RATE_LIMIT_MS) {
            return CompletableFuture.completedFuture(List.copyOf(blockedFeatures));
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
            ClientPlayNetworking.send(new RawJsonPayload(envelope.toString()));
        } catch (Throwable t) {
            PENDING.remove(reqId);
            future.completeExceptionally(t);
            return future;
        }

        return future
                .orTimeout(5, TimeUnit.SECONDS)
                .whenComplete((res, ex) -> PENDING.remove(reqId));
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
                    applyBlocklist(list, client);
                }
                return;
            }

            String id = root.has("id") && !root.get("id").isJsonNull() ? root.get("id").getAsString() : null;
            boolean ok = root.has("ok") && root.get("ok").isJsonPrimitive() && root.get("ok").getAsBoolean();
            if (!ok) {
                String error = root.has("error") && !root.get("error").isJsonNull() ? root.get("error").getAsString() : "UNKNOWN";
                if ("RATE_LIMITED".equals(error)) {
                    lastRequestMs = System.currentTimeMillis();
                }
                if (id != null) {
                    CompletableFuture<List<String>> f = PENDING.remove(id);
                    if (f != null) {
                        f.complete(List.copyOf(blockedFeatures));
                    }
                }
                return;
            }

            JsonObject payload = root.has("payload") && root.get("payload").isJsonObject()
                    ? root.getAsJsonObject("payload") : null;
            List<String> list = payload != null && payload.has("blocklist") && payload.get("blocklist").isJsonArray()
                    ? extractBlocklist(payload.getAsJsonArray("blocklist"))
                    : List.of();

            applyBlocklist(list, client);
            if (id != null) {
                CompletableFuture<List<String>> f = PENDING.remove(id);
                if (f != null) {
                    f.complete(list);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static List<String> extractBlocklist(JsonArray arr) {
        List<String> out = new ArrayList<>(arr.size());
        for (JsonElement el : arr) {
            if (el != null && el.isJsonPrimitive()) {
                String val = el.getAsString().trim().toLowerCase(Locale.ROOT);
                if (!val.isEmpty()) {
                    out.add(val);
                }
            }
        }
        return out;
    }

    private static void applyBlocklist(List<String> list, Minecraft client) {
        Set<String> next = list.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(new HashSet<>(list));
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
