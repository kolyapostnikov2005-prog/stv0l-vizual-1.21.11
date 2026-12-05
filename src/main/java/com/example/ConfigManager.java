package com.example;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Manages named configuration profiles under config/stv0l_vizual/profiles.
 */
public final class ConfigManager {
    private static final Path PROFILES_DIR = FabricLoader.getInstance().getConfigDir().resolve("stv0l_vizual").resolve("profiles");

    private ConfigManager() {
    }

    public static Path getProfilesDir() {
        return PROFILES_DIR;
    }

    public static List<String> listProfiles() {
        List<String> out = new ArrayList<>();
        try {
            Files.createDirectories(PROFILES_DIR);
            try (var stream = Files.list(PROFILES_DIR)) {
                stream.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().endsWith(".properties"))
                        .forEach(p -> {
                            String fname = p.getFileName().toString();
                            out.add(fname.substring(0, fname.length() - ".properties".length()));
                        });
            }
        } catch (IOException ignored) {
        }
        Collections.sort(out, String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    public static boolean saveProfile(String rawName) {
        String name = sanitizeName(rawName);
        if (name.isEmpty()) {
            return false;
        }
        try {
            Files.createDirectories(PROFILES_DIR);
            Path target = PROFILES_DIR.resolve(name + ".properties");
            Properties props = StorageClusterMod.snapshotProperties();
            try (OutputStream out = Files.newOutputStream(target)) {
                props.store(out, "STV0l VIZUAL Profile: " + name);
            }
            StorageClusterMod.activeProfileName = name;
            StorageClusterMod.saveConfig();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static boolean loadProfile(String rawName) {
        String name = sanitizeName(rawName);
        if (name.isEmpty()) {
            return false;
        }
        Path target = PROFILES_DIR.resolve(name + ".properties");
        if (!Files.exists(target)) {
            return false;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(target)) {
            props.load(in);
            StorageClusterMod.applyProperties(props);
            StorageClusterMod.activeProfileName = name;
            StorageClusterMod.saveConfig();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static boolean deleteProfile(String rawName) {
        String name = sanitizeName(rawName);
        if (name.isEmpty()) {
            return false;
        }
        try {
            boolean removed = Files.deleteIfExists(PROFILES_DIR.resolve(name + ".properties"));
            if (removed && name.equalsIgnoreCase(StorageClusterMod.activeProfileName)) {
                StorageClusterMod.activeProfileName = "default";
                StorageClusterMod.saveConfig();
            }
            return removed;
        } catch (IOException e) {
            return false;
        }
    }

    public static void ensureDefaultProfiles() {
        List<String> existing = listProfiles();
        if (!existing.isEmpty()) {
            return;
        }
        saveProfile("default");
    }

    public static String sanitizeName(String raw) {
        if (raw == null) {
            return "";
        }
        String cleaned = raw.trim().replaceAll("[^a-zA-Zа-яА-ЯёЁ0-9_\\- ]", "");
        if (cleaned.length() > 24) {
            cleaned = cleaned.substring(0, 24).trim();
        }
        return cleaned.toLowerCase(Locale.ROOT).replace(' ', '_');
    }
}
