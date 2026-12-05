/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen
 *  net.minecraft.client.gui.screens.inventory.InventoryScreen
 *  net.minecraft.client.input.CharacterEvent
 *  net.minecraft.client.input.KeyEvent
 *  net.minecraft.client.input.MouseButtonEvent
 *  net.minecraft.util.Mth
 */
package com.example;

import com.example.GuiShapeUtils;
import com.example.HolyWikiAssistant;
import com.example.NotificationManager;
import com.example.StorageClusterMod;
import com.example.ThemeManager;
import com.example.mixin.AbstractContainerScreenAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Mth;

public final class HolyWikiOverlay {
    private static final int COMPACT_W = 224;
    private static final int COMPACT_H = 198;
    private static final int WIDE_W = 282;
    private static final int WIDE_H = 236;
    private static final int HEADER_H = 18;
    private static final List<ChatMessage> HISTORY = new ArrayList<ChatMessage>();
    private static final List<String> QUERY_HISTORY = new ArrayList<String>();
    private static int historyCursor = -1;
    private static boolean expanded = false;
    private static String inputText = "";
    private static boolean inputFocused = false;
    private static int scrollOffset = 0;
    private static boolean dragging = false;
    private static int dragOffsetX = 0;
    private static int dragOffsetY = 0;
    private static HolyWikiAssistant.WikiAnswer lastAnswer = new HolyWikiAssistant.WikiAnswer("\u041f\u043e\u043c\u043e\u0449\u043d\u0438\u043a \u0425\u043e\u043b\u0438\u043a\u0430 \u2022 \u0418\u0418 2.0", "\u0417\u0430\u0434\u0430\u0439 \u043b\u044e\u0431\u043e\u0439 \u0432\u043e\u043f\u0440\u043e\u0441 \u043f\u0440\u043e HolyWorld, PvP-\u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b, \u0442\u0435\u043a\u0443\u0449\u0438\u0435 \u0438\u0432\u0435\u043d\u0442\u044b \u0438\u043b\u0438 \u043d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438 STV0l VIZUAL!\n\u041f\u043e\u043f\u0440\u043e\u0431\u0443\u0439 \u0431\u044b\u0441\u0442\u0440\u044b\u0435 \u043a\u043d\u043e\u043f\u043a\u0438 \u043d\u0438\u0436\u0435 \u0438\u043b\u0438 \u043d\u0430\u043f\u0438\u0448\u0438 \u00ab\u043f\u0440\u0438\u0432\u0435\u0442\u00bb.", false);
    private static int cachedX;
    private static int cachedY;
    private static int cachedW;
    private static int cachedH;
    private static boolean hasBounds;
    private static final List<Chip> activeChips;
    private static int askBtnX;
    private static int askBtnY;
    private static int askBtnW;
    private static int askBtnH;
    private static int syncBtnX;
    private static int syncBtnY;
    private static int syncBtnW;
    private static int syncBtnH;
    private static int expandBtnX;
    private static int expandBtnY;
    private static int expandBtnW;
    private static int expandBtnH;
    private static int nextBtnX;
    private static int nextBtnY;
    private static int nextBtnW;
    private static int nextBtnH;
    private static int copyBtnX;
    private static int copyBtnY;
    private static int copyBtnW;
    private static int copyBtnH;
    private static int inputBoxX;
    private static int inputBoxY;
    private static int inputBoxW;
    private static int inputBoxH;
    private static int ansBoxX;
    private static int ansBoxY;
    private static int ansBoxW;
    private static int ansBoxH;

    private HolyWikiOverlay() {
    }

    public static boolean isVisibleFor(Screen screen) {
        return FeatureControlClient.isActive("holyassistant", StorageClusterMod.holyAssistantEnabled)
                && (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen);
    }

    public static void onScreenOpened(Screen screen) {
        dragging = false;
        if (!HolyWikiOverlay.isVisibleFor(screen)) {
            hasBounds = false;
            inputFocused = false;
        } else {
            HolyWikiAssistant.ensureSyncedAsync();
        }
    }

    public static void render(Screen screen, GuiGraphics g, int mouseX, int mouseY) {
        int inputColor;
        Object displayInput;
        int y;
        int x;
        if (!HolyWikiOverlay.isVisibleFor(screen)) {
            hasBounds = false;
            inputFocused = false;
            return;
        }
        HolyWikiAssistant.ensureSyncedAsync();
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.font == null) {
            return;
        }
        Font font = mc.font;
        int sw = g.guiWidth();
        int sh = g.guiHeight();
        int panelW = Math.min(expanded ? 282 : 224, Math.max(180, sw - 12));
        int panelH = Math.min(expanded ? 236 : 198, Math.max(166, sh - 12));
        cachedW = panelW;
        cachedH = panelH;
        if (StorageClusterMod.holyAssistantX >= 0 && StorageClusterMod.holyAssistantY >= 0) {
            x = Mth.clamp((int)StorageClusterMod.holyAssistantX, (int)4, (int)Math.max(4, sw - panelW - 4));
            y = Mth.clamp((int)StorageClusterMod.holyAssistantY, (int)4, (int)Math.max(4, sh - panelH - 4));
        } else {
            int leftPos = (sw - 176) / 2;
            int topPos = (sh - 166) / 2;
            int imageWidth = 176;
            if (screen instanceof AbstractContainerScreenAccessor) {
                AbstractContainerScreenAccessor acc = (AbstractContainerScreenAccessor)screen;
                leftPos = acc.im_stv0l$getLeftPos();
                topPos = acc.im_stv0l$getTopPos();
                imageWidth = acc.im_stv0l$getImageWidth();
            }
            if (leftPos - panelW - 8 >= 4) {
                x = leftPos - panelW - 8;
                y = Mth.clamp((int)topPos, (int)4, (int)Math.max(4, sh - panelH - 4));
            } else if (leftPos + imageWidth + panelW + 8 <= sw - 4) {
                x = leftPos + imageWidth + 8;
                y = Mth.clamp((int)topPos, (int)4, (int)Math.max(4, sh - panelH - 4));
            } else {
                x = Math.max(4, sw - panelW - 6);
                y = 6;
            }
        }
        cachedX = x;
        cachedY = y;
        hasBounds = true;
        GuiShapeUtils.fillRoundedRect(g, x, y, panelW, panelH, 6, -234352610);
        GuiShapeUtils.fillRoundedRect(g, x, y, panelW, 18, 6, ThemeManager.withAlpha(ThemeManager.primaryArgb(), 78));
        GuiShapeUtils.drawRoundedBorder(g, x, y, panelW, panelH, 6, ThemeManager.borderArgb());
        GuiShapeUtils.fillRoundedTopAccent(g, x, y, panelW, 6, ThemeManager.accentArgb());
        g.drawString(font, "\u00a7b\u041f\u043e\u043c\u043e\u0449\u043d\u0438\u043a \u0425\u043e\u043b\u0438\u043a\u0430", x + 6, y + 5, ThemeManager.accentArgb(), false);
        expandBtnW = 14;
        expandBtnH = 12;
        expandBtnX = x + panelW - expandBtnW - 4;
        expandBtnY = y + 3;
        HolyWikiOverlay.drawMiniBtn(g, font, expandBtnX, expandBtnY, expandBtnW, expandBtnH, expanded ? "\u2212" : "+", mouseX, mouseY);
        syncBtnW = 14;
        syncBtnH = 12;
        syncBtnX = expandBtnX - syncBtnW - 3;
        syncBtnY = y + 3;
        HolyWikiOverlay.drawMiniBtn(g, font, syncBtnX, syncBtnY, syncBtnW, syncBtnH, "\u21bb", mouseX, mouseY);
        String sync = HolyWikiAssistant.getSyncLabel();
        g.drawString(font, sync, syncBtnX - font.width(sync) - 4, y + 5, HolyWikiAssistant.isSyncing() ? -278748 : -7035976, false);
        g.fill(x + 5, y + 18, x + panelW - 5, y + 18 + 1, ThemeManager.borderArgb());
        int bottomReserve = 58;
        ansBoxX = x + 6;
        ansBoxY = y + 22;
        ansBoxW = panelW - 12;
        ansBoxH = Math.max(76, panelH - 22 - bottomReserve);
        GuiShapeUtils.fillRoundedRect(g, ansBoxX, ansBoxY, ansBoxW, ansBoxH, 4, -1039461596);
        GuiShapeUtils.drawRoundedBorder(g, ansBoxX, ansBoxY, ansBoxW, ansBoxH, 4, ThemeManager.withAlpha(ThemeManager.borderArgb(), 180));
        copyBtnW = 28;
        copyBtnH = 11;
        copyBtnX = ansBoxX + ansBoxW - copyBtnW - 3;
        copyBtnY = ansBoxY + 2;
        HolyWikiOverlay.drawMiniBtn(g, font, copyBtnX, copyBtnY, copyBtnW, copyBtnH, "\u041a\u043e\u043f.", mouseX, mouseY);
        nextBtnW = 32;
        nextBtnH = 11;
        nextBtnX = copyBtnX - nextBtnW - 2;
        nextBtnY = ansBoxY + 2;
        HolyWikiOverlay.drawMiniBtn(g, font, nextBtnX, nextBtnY, nextBtnW, nextBtnH, "\u0421\u043b\u0435\u0434.", mouseX, mouseY);
        int maxTitleW = Math.max(40, nextBtnX - (ansBoxX + 6));
        String trimmedTitle = HolyWikiOverlay.trimRightToFit(font, lastAnswer.title(), maxTitleW);
        g.drawString(font, trimmedTitle, ansBoxX + 4, ansBoxY + 3, -8530948, false);
        g.fill(ansBoxX + 3, ansBoxY + 14, ansBoxX + ansBoxW - 3, ansBoxY + 15, ThemeManager.withAlpha(ThemeManager.borderArgb(), 150));
        List<String[]> renderLines = HolyWikiOverlay.buildHistoryLines(font, ansBoxW - 12);
        int textTop = ansBoxY + 17;
        int lineHeight = 10;
        int maxVisibleLines = Math.max(4, (ansBoxH - 20) / lineHeight);
        int maxScroll = Math.max(0, renderLines.size() - maxVisibleLines);
        scrollOffset = Mth.clamp((int)scrollOffset, (int)0, (int)maxScroll);
        g.enableScissor(ansBoxX + 2, textTop, ansBoxX + ansBoxW - 2, ansBoxY + ansBoxH - 2);
        for (int i = 0; i < maxVisibleLines && i + scrollOffset < renderLines.size(); ++i) {
            String[] pair = renderLines.get(i + scrollOffset);
            int color = Integer.parseInt(pair[1]);
            g.drawString(font, pair[0], ansBoxX + 5, textTop + i * lineHeight, color, false);
        }
        g.disableScissor();
        if (maxScroll > 0) {
            int barX = ansBoxX + ansBoxW - 3;
            int barTrackH = ansBoxH - 20;
            int thumbH = Math.max(10, Math.round((float)barTrackH * ((float)maxVisibleLines / (float)renderLines.size())));
            int thumbY = textTop + Math.round((float)(barTrackH - thumbH) * ((float)scrollOffset / (float)maxScroll));
            g.fill(barX, thumbY, barX + 2, thumbY + thumbH, ThemeManager.accentArgb());
        }
        activeChips.clear();
        int chipY1 = ansBoxY + ansBoxH + 4;
        String[][] presets = new String[][]{{"Острота V", "как работает острота"}, {"Защита IV", "как работает защита"}, {"Криты", "как работают криты и щит"}, {"Ивенты", "какие ивенты сейчас"}, {"Трапка", "что делает трапка"}, {"PvP", "совет по пвп билд"}};
        int cx = x + 6;
        int cy = chipY1;
        for (String[] p : presets) {
            int cw = font.width(p[0]) + 7;
            if (cx + cw > x + panelW - 6) {
                cx = x + 6;
                cy += 14;
            }
            Chip chip = new Chip(cx, cy, cw, 12, p[0], p[1]);
            activeChips.add(chip);
            boolean hov = chip.contains(mouseX, mouseY);
            GuiShapeUtils.fillRoundedRect(g, chip.x, chip.y, chip.w, chip.h, 3, hov ? ThemeManager.withAlpha(ThemeManager.primaryArgb(), 145) : -871293389);
            GuiShapeUtils.drawRoundedBorder(g, chip.x, chip.y, chip.w, chip.h, 3, hov ? ThemeManager.accentArgb() : ThemeManager.borderArgb());
            g.drawString(font, p[0], chip.x + 3, chip.y + 2, -1906448, false);
            cx += cw + 3;
        }
        askBtnW = 28;
        askBtnH = 18;
        askBtnX = x + panelW - 6 - askBtnW;
        askBtnY = y + panelH - 23;
        inputBoxX = x + 6;
        inputBoxY = askBtnY;
        inputBoxW = panelW - 15 - askBtnW;
        inputBoxH = 18;
        GuiShapeUtils.fillRoundedRect(g, inputBoxX, inputBoxY, inputBoxW, inputBoxH, 4, inputFocused ? -301131216 : -871820508);
        GuiShapeUtils.drawRoundedBorder(g, inputBoxX, inputBoxY, inputBoxW, inputBoxH, 4, inputFocused ? ThemeManager.accentArgb() : ThemeManager.borderArgb());
        if (inputText.isEmpty() && !inputFocused) {
            displayInput = "\u0421\u043f\u0440\u043e\u0441\u0438 \u0443 \u0418\u0418 \u0425\u043e\u043b\u0438\u043a\u0430...";
            inputColor = -10193781;
        } else {
            displayInput = HolyWikiOverlay.trimInputToFit(font, inputText, inputBoxW - 10);
            if (inputFocused && System.currentTimeMillis() / 500L % 2L == 0L) {
                displayInput = (String)displayInput + "_";
            }
            inputColor = -460036;
        }
        g.drawString(font, (String)displayInput, inputBoxX + 5, inputBoxY + 5, inputColor, false);
        boolean askHovered = mouseX >= askBtnX && mouseX <= askBtnX + askBtnW && mouseY >= askBtnY && mouseY <= askBtnY + askBtnH;
        GuiShapeUtils.fillRoundedRect(g, askBtnX, askBtnY, askBtnW, askBtnH, 4, ThemeManager.withAlpha(ThemeManager.primaryArgb(), askHovered ? 210 : 140));
        GuiShapeUtils.drawRoundedBorder(g, askBtnX, askBtnY, askBtnW, askBtnH, 4, ThemeManager.accentArgb());
        g.drawCenteredString(font, "\u0418\u0418", askBtnX + askBtnW / 2, askBtnY + 5, -1);
    }

    private static List<String[]> buildHistoryLines(Font font, int maxW) {
        ArrayList<String[]> out = new ArrayList<String[]>();
        for (int idx = HISTORY.size() - 1; idx >= Math.max(0, HISTORY.size() - 5); --idx) {
            ChatMessage msg = HISTORY.get(idx);
            int color = msg.isUser() ? -13058568 : -1906448;
            String prefix = msg.isUser() ? "\u0422\u044b: " : "";
            for (String line : HolyWikiOverlay.wrapText(font, prefix + msg.body(), maxW)) {
                out.add(new String[]{line, Integer.toString(color)});
            }
            if (idx <= Math.max(0, HISTORY.size() - 5)) continue;
            out.add(new String[]{"\u00a78\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500", Integer.toString(-12102295)});
        }
        return out;
    }

    private static void drawMiniBtn(GuiGraphics g, Font font, int bx, int by, int bw, int bh, String label, int mx, int my) {
        boolean hov = mx >= bx && mx <= bx + bw && my >= by && my <= by + bh;
        GuiShapeUtils.fillRoundedRect(g, bx, by, bw, bh, 3, hov ? ThemeManager.withAlpha(ThemeManager.primaryArgb(), 170) : -1442048213);
        g.drawCenteredString(font, label, bx + bw / 2, by + 2, hov ? -1 : -8530948);
    }

    public static boolean mouseClicked(Screen screen, MouseButtonEvent event) {
        if (!HolyWikiOverlay.isVisibleFor(screen) || !hasBounds) {
            inputFocused = false;
            return false;
        }
        double mx = event.x();
        double my = event.y();
        if (mx < (double)cachedX || mx > (double)(cachedX + cachedW) || my < (double)cachedY || my > (double)(cachedY + cachedH)) {
            inputFocused = false;
            return false;
        }
        if (mx >= (double)expandBtnX && mx <= (double)(expandBtnX + expandBtnW) && my >= (double)expandBtnY && my <= (double)(expandBtnY + expandBtnH)) {
            expanded = !expanded;
            return true;
        }
        if (mx >= (double)syncBtnX && mx <= (double)(syncBtnX + syncBtnW) && my >= (double)syncBtnY && my <= (double)(syncBtnY + syncBtnH)) {
            HolyWikiAssistant.resyncAsync();
            return true;
        }
        if (mx >= (double)copyBtnX && mx <= (double)(copyBtnX + copyBtnW) && my >= (double)copyBtnY && my <= (double)(copyBtnY + copyBtnH)) {
            HolyWikiOverlay.copyLastAnswer();
            return true;
        }
        if (mx >= (double)nextBtnX && mx <= (double)(nextBtnX + nextBtnW) && my >= (double)nextBtnY && my <= (double)(nextBtnY + nextBtnH)) {
            lastAnswer = HolyWikiAssistant.nextAlternative();
            HISTORY.add(new ChatMessage(false, lastAnswer.title(), lastAnswer.body(), lastAnswer.fromLiveWiki()));
            scrollOffset = 0;
            return true;
        }
        if (my >= (double)cachedY && my <= (double)(cachedY + 18)) {
            dragging = true;
            dragOffsetX = (int)(mx - (double)cachedX);
            dragOffsetY = (int)(my - (double)cachedY);
            inputFocused = false;
            return true;
        }
        if (mx >= (double)inputBoxX && mx <= (double)(inputBoxX + inputBoxW) && my >= (double)inputBoxY && my <= (double)(inputBoxY + inputBoxH)) {
            inputFocused = true;
            return true;
        }
        inputFocused = false;
        if (mx >= (double)askBtnX && mx <= (double)(askBtnX + askBtnW) && my >= (double)askBtnY && my <= (double)(askBtnY + askBtnH)) {
            HolyWikiOverlay.submitQuestion(inputText);
            return true;
        }
        for (Chip chip : activeChips) {
            if (!chip.contains(mx, my)) continue;
            HolyWikiOverlay.submitQuestion(chip.query());
            return true;
        }
        return true;
    }

    public static boolean mouseDragged(Screen screen, MouseButtonEvent event) {
        if (!HolyWikiOverlay.isVisibleFor(screen) || !dragging) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        StorageClusterMod.holyAssistantX = Mth.clamp((int)((int)event.x() - dragOffsetX), (int)4, (int)Math.max(4, sw - cachedW - 4));
        StorageClusterMod.holyAssistantY = Mth.clamp((int)((int)event.y() - dragOffsetY), (int)4, (int)Math.max(4, sh - cachedH - 4));
        return true;
    }

    public static boolean mouseReleased(Screen screen) {
        if (!dragging) {
            return false;
        }
        dragging = false;
        StorageClusterMod.saveConfig();
        return true;
    }

    public static boolean mouseScrolled(Screen screen, double mouseX, double mouseY, double verticalAmount) {
        if (!HolyWikiOverlay.isVisibleFor(screen) || !hasBounds) {
            return false;
        }
        if (mouseX >= (double)ansBoxX && mouseX <= (double)(ansBoxX + ansBoxW) && mouseY >= (double)ansBoxY && mouseY <= (double)(ansBoxY + ansBoxH)) {
            scrollOffset = Math.max(0, scrollOffset + (verticalAmount > 0.0 ? -1 : 1));
            return true;
        }
        return false;
    }

    public static boolean keyPressed(Screen screen, KeyEvent event) {
        if (!HolyWikiOverlay.isVisibleFor(screen) || !inputFocused) {
            return false;
        }
        int key = event.key();
        if (key == 256) {
            inputFocused = false;
            return true;
        }
        if (key == 257 || key == 335) {
            HolyWikiOverlay.submitQuestion(inputText);
            return true;
        }
        if (key == 265 && !QUERY_HISTORY.isEmpty()) {
            historyCursor = Math.min(QUERY_HISTORY.size() - 1, historyCursor + 1);
            inputText = QUERY_HISTORY.get(QUERY_HISTORY.size() - 1 - historyCursor);
            return true;
        }
        if (key == 264) {
            if (historyCursor > 0) {
                inputText = QUERY_HISTORY.get(QUERY_HISTORY.size() - 1 - --historyCursor);
            } else {
                historyCursor = -1;
                inputText = "";
            }
            return true;
        }
        if (key == 259) {
            if (!inputText.isEmpty()) {
                inputText = inputText.substring(0, inputText.length() - 1);
            }
            return true;
        }
        if (key == 67 && (event.modifiers() & 2) != 0 && inputText.isEmpty()) {
            HolyWikiOverlay.copyLastAnswer();
            return true;
        }
        if (key == 86 && (event.modifiers() & 2) != 0) {
            String clip;
            Minecraft mc = Minecraft.getInstance();
            if (mc.keyboardHandler != null && (clip = mc.keyboardHandler.getClipboard()) != null && !clip.isEmpty()) {
                inputText = HolyWikiOverlay.trimLen(inputText + clip.replaceAll("[\r\n]+", " "), 96);
            }
            return true;
        }
        if (key == 261) {
            inputText = "";
            return true;
        }
        return true;
    }

    public static boolean charTyped(Screen screen, CharacterEvent event) {
        if (!HolyWikiOverlay.isVisibleFor(screen) || !inputFocused) {
            return false;
        }
        if (event.isAllowedChatCharacter() && inputText.length() < 96) {
            inputText = inputText + event.codepointAsString();
        }
        return true;
    }

    private static void submitQuestion(String query) {
        String trimmed;
        String string = trimmed = query == null ? "" : query.trim();
        if (!trimmed.isEmpty()) {
            QUERY_HISTORY.add(trimmed);
            if (QUERY_HISTORY.size() > 20) {
                QUERY_HISTORY.remove(0);
            }
            HISTORY.add(new ChatMessage(true, "\u0422\u044b", trimmed, false));
        }
        historyCursor = -1;
        lastAnswer = HolyWikiAssistant.ask(trimmed);
        HISTORY.add(new ChatMessage(false, lastAnswer.title(), lastAnswer.body(), lastAnswer.fromLiveWiki()));
        while (HISTORY.size() > 14) {
            HISTORY.remove(0);
        }
        inputText = "";
        scrollOffset = 0;
    }

    private static void copyLastAnswer() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.keyboardHandler != null && lastAnswer != null) {
            mc.keyboardHandler.setClipboard(lastAnswer.title() + "\n" + lastAnswer.body());
            NotificationManager.push("\u0418\u0418 \u0425\u043e\u043b\u0438\u043a\u0430", "\u041e\u0442\u0432\u0435\u0442 \u0441\u043a\u043e\u043f\u0438\u0440\u043e\u0432\u0430\u043d \u0432 \u0431\u0443\u0444\u0435\u0440", false);
        }
    }

    private static String trimLen(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }

    private static String trimInputToFit(Font font, String s, int maxW) {
        String out = s;
        while (!out.isEmpty() && font.width(out) > maxW) {
            out = out.substring(1);
        }
        return out;
    }

    private static String trimRightToFit(Font font, String s, int maxW) {
        if (font.width(s) <= maxW) {
            return s;
        }
        String out = s;
        while (out.length() > 1 && font.width(out + "\u2026") > maxW) {
            out = out.substring(0, out.length() - 1);
        }
        return out + "\u2026";
    }

    private static List<String> wrapText(Font font, String text, int maxW) {
        ArrayList<String> out = new ArrayList<String>();
        if (text == null || text.isEmpty()) {
            return out;
        }
        for (String paragraph : text.split("\n")) {
            String trimmed = paragraph.trim();
            if (trimmed.isEmpty()) continue;
            StringBuilder line = new StringBuilder();
            for (String word : trimmed.split("\\s+")) {
                if (line.isEmpty()) {
                    line.append(word);
                    continue;
                }
                if (font.width(String.valueOf(line) + " " + word) <= maxW) {
                    line.append(' ').append(word);
                    continue;
                }
                out.add(line.toString());
                line.setLength(0);
                line.append(word);
            }
            if (line.isEmpty()) continue;
            out.add(line.toString());
        }
        return out;
    }

    static {
        HISTORY.add(new ChatMessage(false, lastAnswer.title(), lastAnswer.body(), false));
        cachedW = 224;
        cachedH = 198;
        hasBounds = false;
        activeChips = new ArrayList<Chip>();
    }

    private record Chip(int x, int y, int w, int h, String label, String query) {
        boolean contains(double mx, double my) {
            return mx >= (double)this.x && mx <= (double)(this.x + this.w) && my >= (double)this.y && my <= (double)(this.y + this.h);
        }
    }

    private record ChatMessage(boolean isUser, String title, String body, boolean fromLiveWiki) {
    }
}

