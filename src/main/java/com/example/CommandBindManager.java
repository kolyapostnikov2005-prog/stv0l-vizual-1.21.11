/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants
 *  com.mojang.blaze3d.platform.Window
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.ChatScreen
 *  net.minecraft.client.gui.screens.Screen
 *  org.lwjgl.glfw.GLFW
 */
package com.example;

import com.example.NotificationManager;
import com.example.StorageClusterMod;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;

public final class CommandBindManager {
    public static final int MAX_BINDS = 16;
    private static final Path BINDS_PATH = FabricLoader.getInstance().getConfigDir().resolve("stv0l_vizual_binds.properties");
    private static final List<CommandBind> BINDS = new ArrayList<CommandBind>();

    private CommandBindManager() {
    }

    public static synchronized List<CommandBind> getBinds() {
        return BINDS;
    }

    public static synchronized CommandBind addBind(String defaultCmd) {
        if (BINDS.size() >= 16) {
            return null;
        }
        CommandBind bind = new CommandBind(false, 0, 0, defaultCmd, false);
        BINDS.add(bind);
        CommandBindManager.save();
        return bind;
    }

    public static synchronized void removeBind(int index) {
        if (index >= 0 && index < BINDS.size()) {
            BINDS.remove(index);
            CommandBindManager.save();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void tick(Minecraft mc) {
        if (!FeatureControlClient.isActive("binds", StorageClusterMod.bindsEnabled) || mc == null || mc.player == null || mc.getConnection() == null) {
            CommandBindManager.resetDownStates();
            return;
        }
        if (mc.screen != null) {
            CommandBindManager.resetDownStates();
            return;
        }
        Window window = mc.getWindow();
        long now = System.currentTimeMillis();
        Class<CommandBindManager> clazz = CommandBindManager.class;
        synchronized (CommandBindManager.class) {
            for (CommandBind bind : BINDS) {
                boolean comboDown;
                if (!bind.enabled || bind.key1 <= 0 || bind.command.isBlank()) {
                    bind.wasDown = false;
                    continue;
                }
                boolean down1 = InputConstants.isKeyDown((Window)window, (int)bind.key1);
                boolean down2 = bind.key2 <= 0 || bind.key2 == bind.key1 || InputConstants.isKeyDown((Window)window, (int)bind.key2);
                boolean bl = comboDown = down1 && down2;
                if (comboDown && !bind.wasDown && now - bind.lastFiredMs >= 400L) {
                    bind.lastFiredMs = now;
                    CommandBindManager.executeBind(mc, bind);
                }
                bind.wasDown = comboDown;
            }
            // ** MonitorExit[var4_3] (shouldn't be in output)
            return;
        }
    }

    private static void executeBind(Minecraft mc, CommandBind bind) {
        String cmd = bind.command.trim();
        if (cmd.isEmpty() || mc.player == null || mc.getConnection() == null) {
            return;
        }
        if (bind.openChatOnly) {
            mc.setScreen((Screen)new ChatScreen(cmd, false));
            return;
        }
        if (cmd.startsWith("/")) {
            String rawCmd = cmd.substring(1).trim();
            if (!rawCmd.isEmpty()) {
                mc.player.connection.sendCommand(rawCmd);
            }
        } else {
            mc.player.connection.sendChat(cmd);
        }
        NotificationManager.push("\u0411\u0438\u043d\u0434: " + bind.formatKeys(), cmd, false);
    }

    private static synchronized void resetDownStates() {
        for (CommandBind bind : BINDS) {
            bind.wasDown = false;
        }
    }

    public static synchronized void load() {
        BINDS.clear();
        if (!Files.exists(BINDS_PATH, new LinkOption[0])) {
            BINDS.add(new CommandBind(false, 341, 72, "/home", false));
            BINDS.add(new CommandBind(false, 341, 69, "/event", false));
            BINDS.add(new CommandBind(false, 341, 85, "/ah", false));
            BINDS.add(new CommandBind(false, 341, 66, "/spawn", false));
            CommandBindManager.save();
            return;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(BINDS_PATH, new OpenOption[0]);){
            props.load(in);
            int count = CommandBindManager.parseInt(props, "count", 0);
            for (int i = 0; i < Math.min(16, count); ++i) {
                boolean en = Boolean.parseBoolean(props.getProperty("b" + i + ".enabled", "false"));
                int k1 = CommandBindManager.parseInt(props, "b" + i + ".key1", 0);
                int k2 = CommandBindManager.parseInt(props, "b" + i + ".key2", 0);
                String cmd = props.getProperty("b" + i + ".cmd", "");
                boolean chatOnly = Boolean.parseBoolean(props.getProperty("b" + i + ".chat", "false"));
                BINDS.add(new CommandBind(en, k1, k2, cmd, chatOnly));
            }
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public static synchronized void save() {
        Properties props = new Properties();
        props.setProperty("count", Integer.toString(BINDS.size()));
        for (int i = 0; i < BINDS.size(); ++i) {
            CommandBind b = BINDS.get(i);
            props.setProperty("b" + i + ".enabled", Boolean.toString(b.enabled));
            props.setProperty("b" + i + ".key1", Integer.toString(b.key1));
            props.setProperty("b" + i + ".key2", Integer.toString(b.key2));
            props.setProperty("b" + i + ".cmd", b.command == null ? "" : b.command);
            props.setProperty("b" + i + ".chat", Boolean.toString(b.openChatOnly));
        }
        try {
            Files.createDirectories(BINDS_PATH.getParent(), new FileAttribute[0]);
            try (OutputStream out = Files.newOutputStream(BINDS_PATH, new OpenOption[0]);){
                props.store(out, "STV0l VIZUAL Command Keybinds");
            }
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public static String keyLabel(int key) {
        return switch (key) {
            case 0 -> "-";
            case 341 -> "L.Ctrl";
            case 345 -> "R.Ctrl";
            case 340 -> "L.Shift";
            case 344 -> "R.Shift";
            case 342 -> "L.Alt";
            case 346 -> "R.Alt";
            case 32 -> "Space";
            case 258 -> "Tab";
            case 280 -> "Caps";
            case 257 -> "Enter";
            case 259 -> "Bksp";
            case 96 -> "`";
            case 45 -> "-";
            case 61 -> "=";
            case 91 -> "[";
            case 93 -> "]";
            case 59 -> ";";
            case 39 -> "'";
            case 44 -> ",";
            case 46 -> ".";
            case 47 -> "/";
            default -> {
                if (key >= 290 && key <= 301) {
                    yield "F" + (key - 290 + 1);
                }
                if (key >= 320 && key <= 329) {
                    yield "Num" + (key - 320);
                }
                String name = GLFW.glfwGetKeyName((int)key, (int)0);
                if (name != null && !name.isBlank()) {
                    yield name.toUpperCase();
                }
                yield "Key" + key;
            }
        };
    }

    private static int parseInt(Properties props, String key, int def) {
        try {
            String raw = props.getProperty(key);
            return raw == null ? def : Integer.parseInt(raw.trim());
        }
        catch (NumberFormatException e) {
            return def;
        }
    }

    public static final class CommandBind {
        public boolean enabled;
        public int key1;
        public int key2;
        public String command;
        public boolean openChatOnly;
        public boolean wasDown;
        public long lastFiredMs;

        public CommandBind(boolean enabled, int key1, int key2, String command, boolean openChatOnly) {
            this.enabled = enabled;
            this.key1 = key1;
            this.key2 = key2;
            this.command = command == null ? "" : command;
            this.openChatOnly = openChatOnly;
        }

        public String formatKeys() {
            if (this.key1 <= 0) {
                return "\u041d\u0430\u0436\u043c\u0438 \u0447\u0442\u043e\u0431\u044b \u0437\u0430\u0434\u0430\u0442\u044c";
            }
            String k1 = CommandBindManager.keyLabel(this.key1);
            if (this.key2 > 0 && this.key2 != this.key1) {
                return k1 + " + " + CommandBindManager.keyLabel(this.key2);
            }
            return k1;
        }
    }
}

