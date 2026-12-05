package com.example;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/**
 * Provides styled components using the bundled modern sans-serif TTF font when enabled.
 */
public final class FontHelper {
    public static final Identifier MODERN_FONT_ID = Identifier.fromNamespaceAndPath("storage-cluster-finder", "modern");
    private static final FontDescription MODERN_DESC = new FontDescription.Resource(MODERN_FONT_ID);
    private static final Style MODERN_STYLE = Style.EMPTY.withFont(MODERN_DESC);
    private static final Map<String, Component> STYLED_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, Component>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Component> eldest) {
                    return size() > 256;
                }
            });

    private FontHelper() {
    }

    public static Component styled(String text) {
        if (text == null) {
            return Component.empty();
        }
        if (!StorageClusterMod.customFontEnabled) {
            return Component.literal(text);
        }
        if (text.length() <= 64) {
            Component cached = STYLED_CACHE.get(text);
            if (cached != null) {
                return cached;
            }
            Component built = Component.literal(text).withStyle(MODERN_STYLE);
            STYLED_CACHE.put(text, built);
            return built;
        }
        return Component.literal(text).withStyle(MODERN_STYLE);
    }

    public static MutableComponent styled(Component comp) {
        if (comp == null) {
            return Component.empty();
        }
        MutableComponent copy = comp.copy();
        if (StorageClusterMod.customFontEnabled) {
            copy.withStyle(style -> style.withFont(MODERN_DESC));
        }
        return copy;
    }

    public static int width(Font font, String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        return font.width(styled(text));
    }

    public static void draw(GuiGraphics g, Font font, String text, int x, int y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) {
            return;
        }
        g.drawString(font, styled(text), x, y, color, shadow);
    }

    public static void drawCentered(GuiGraphics g, Font font, String text, int cx, int y, int color) {
        if (text == null || text.isEmpty()) {
            return;
        }
        g.drawCenteredString(font, styled(text), cx, y, color);
    }
}
