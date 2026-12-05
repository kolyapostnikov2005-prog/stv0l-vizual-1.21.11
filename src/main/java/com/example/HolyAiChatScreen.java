package com.example;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Dedicated standalone AI & Wiki chat window accessible directly from the Right-Shift menu.
 */
public class HolyAiChatScreen extends Screen {
    private static final List<String[]> MESSAGES = new ArrayList<>();
    private final Screen parent;
    private String input = "";
    private int scrollOffset = 0;
    private int panelX, panelY, panelW, panelH;
    private int chatX, chatY, chatW, chatH;
    private int inputX, inputY, inputW, inputH;
    private int sendX, sendY, sendW, sendH;
    private int backX, backY, backW, backH;
    private final List<QuickChip> chips = new ArrayList<>();

    static {
        MESSAGES.add(new String[]{"ai", "\u041f\u0440\u0438\u0432\u0435\u0442! \u042f \u043e\u0431\u043d\u043e\u0432\u043b\u0451\u043d\u043d\u044b\u0439 \u0418\u0418-\u043f\u043e\u043c\u043e\u0449\u043d\u0438\u043a STV0l.\n\u0421\u043f\u0440\u043e\u0441\u0438 \u0447\u0442\u043e \u0443\u0433\u043e\u0434\u043d\u043e \u043f\u0440\u043e\u0441\u0442\u044b\u043c\u0438 \u0441\u043b\u043e\u0432\u0430\u043c\u0438 \u2014 \u043d\u0430\u043f\u0440\u0438\u043c\u0435\u0440:\n\u2022 \u00ab\u0441\u043a\u0430\u0436\u0438 \u043c\u043d\u0435 \u043a\u0430\u043a \u0440\u0430\u0431\u043e\u0442\u0430\u0435\u0442 \u043e\u0441\u0442\u0440\u043e\u0442\u0430\u00bb\n\u2022 \u00ab\u043a\u0430\u043a \u0440\u0430\u0431\u043e\u0442\u0430\u0435\u0442 \u0437\u0430\u0449\u0438\u0442\u0430 4 \u0438 \u043d\u0435\u0432\u0435\u0441\u043e\u043c\u043e\u0441\u0442\u044c\u00bb\n\u2022 \u00ab\u043a\u0430\u043a \u0431\u0438\u0442\u044c \u043a\u0440\u0438\u0442\u0430\u043c\u0438 \u0438 \u043b\u043e\u043c\u0430\u0442\u044c \u0449\u0438\u0442\u00bb\n\u2022 \u00ab\u0447\u0442\u043e \u0434\u0435\u043b\u0430\u0435\u0442 \u0442\u0440\u0430\u043f\u043a\u0430\u00bb / \u00ab\u0438\u0432\u0435\u043d\u0442\u044b \u0441\u0435\u0439\u0447\u0430\u0441\u00bb"});
    }

    public HolyAiChatScreen(Screen parent) {
        super(Component.literal("STV0l AI Assistant"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        HolyWikiAssistant.ensureSyncedAsync();
        this.panelW = Math.min(460, Math.max(320, this.width - 28));
        this.panelH = Math.min(310, Math.max(230, this.height - 24));
        this.panelX = (this.width - this.panelW) / 2;
        this.panelY = (this.height - this.panelH) / 2;

        this.backW = 54;
        this.backH = 16;
        this.backX = this.panelX + this.panelW - this.backW - 10;
        this.backY = this.panelY + 8;

        this.chatX = this.panelX + 10;
        this.chatY = this.panelY + 32;
        this.chatW = this.panelW - 20;
        this.chatH = this.panelH - 86;

        this.sendW = 68;
        this.sendH = 20;
        this.sendX = this.panelX + this.panelW - 10 - this.sendW;
        this.sendY = this.panelY + this.panelH - 28;

        this.inputX = this.panelX + 10;
        this.inputY = this.sendY;
        this.inputW = this.panelW - 26 - this.sendW;
        this.inputH = 20;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, 0x99050912);
        GuiShapeUtils.drawSoftShadow(g, panelX, panelY, panelW, panelH, 10, 140);
        GuiShapeUtils.fillRoundedRect(g, panelX, panelY, panelW, panelH, 10, 0xF00B111E);
        GuiShapeUtils.drawRoundedBorder(g, panelX, panelY, panelW, panelH, 10, ThemeManager.withAlpha(ThemeManager.accentArgb(), 190));
        GuiShapeUtils.fillRoundedTopAccent(g, panelX, panelY, panelW, 10, ThemeManager.accentArgb());

        FontHelper.draw(g, this.font, "\u0418\u0418-\u041f\u043e\u043c\u043e\u0449\u043d\u0438\u043a STV0l \u2022 \u0427\u0430\u0440\u044b, PvP \u0438 HolyWorld", panelX + 12, panelY + 11, ThemeManager.accentArgb(), false);

        boolean backHov = mouseX >= backX && mouseX <= backX + backW && mouseY >= backY && mouseY <= backY + backH;
        GuiShapeUtils.fillRoundedRect(g, backX, backY, backW, backH, 4, backHov ? 0xCCF43F5E : 0x991E293B);
        GuiShapeUtils.drawRoundedBorder(g, backX, backY, backW, backH, 4, 0xFFFB7185);
        FontHelper.drawCentered(g, this.font, "\u041d\u0430\u0437\u0430\u0434", backX + backW / 2, backY + 4, 0xFFFFFFFF);

        // Chat box
        GuiShapeUtils.fillRoundedRect(g, chatX, chatY, chatW, chatH, 6, 0xD9070B14);
        GuiShapeUtils.drawRoundedBorder(g, chatX, chatY, chatW, chatH, 6, ThemeManager.withAlpha(ThemeManager.borderArgb(), 160));

        List<String[]> lines = buildLines(chatW - 18);
        int lineH = 11;
        int maxVis = Math.max(4, (chatH - 12) / lineH);
        int maxScroll = Math.max(0, lines.size() - maxVis);
        scrollOffset = Mth.clamp(scrollOffset, 0, maxScroll);

        g.enableScissor(chatX + 2, chatY + 4, chatX + chatW - 2, chatY + chatH - 4);
        for (int i = 0; i < maxVis && i + scrollOffset < lines.size(); i++) {
            String[] row = lines.get(i + scrollOffset);
            int col = Integer.parseInt(row[1]);
            FontHelper.draw(g, this.font, row[0], chatX + 8, chatY + 6 + i * lineH, col, false);
        }
        g.disableScissor();

        if (maxScroll > 0) {
            int trackH = chatH - 12;
            int thumbH = Math.max(14, Math.round((float) trackH * maxVis / lines.size()));
            int thumbY = chatY + 6 + Math.round((float) (trackH - thumbH) * ((float) scrollOffset / maxScroll));
            g.fill(chatX + chatW - 4, thumbY, chatX + chatW - 2, thumbY + thumbH, ThemeManager.accentArgb());
        }

        // Quick preset chips
        chips.clear();
        String[][] presets = new String[][]{
                {"\u041e\u0441\u0442\u0440\u043e\u0442\u0430 V", "\u0441\u043a\u0430\u0436\u0438 \u043c\u043d\u0435 \u043a\u0430\u043a \u0440\u0430\u0431\u043e\u0442\u0430\u0435\u0442 \u043e\u0441\u0442\u0440\u043e\u0442\u0430"},
                {"\u0417\u0430\u0449\u0438\u0442\u0430 IV", "\u043a\u0430\u043a \u0440\u0430\u0431\u043e\u0442\u0430\u0435\u0442 \u0437\u0430\u0449\u0438\u0442\u0430"},
                {"\u041f\u043e\u0447\u0438\u043d\u043a\u0430", "\u043a\u0430\u043a \u0440\u0430\u0431\u043e\u0442\u0430\u0435\u0442 \u043f\u043e\u0447\u0438\u043d\u043a\u0430 \u0438 \u043f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u044c"},
                {"\u041a\u0440\u0438\u0442\u044b", "\u043a\u0430\u043a \u0440\u0430\u0431\u043e\u0442\u0430\u044e\u0442 \u043a\u0440\u0438\u0442\u044b \u0438 \u0449\u0438\u0442"},
                {"\u0422\u0440\u0430\u043f\u043a\u0430", "\u0447\u0442\u043e \u0434\u0435\u043b\u0430\u0435\u0442 \u0442\u0440\u0430\u043f\u043a\u0430"},
                {"\u0418\u0432\u0435\u043d\u0442\u044b", "\u043a\u0430\u043a\u0438\u0435 \u0438\u0432\u0435\u043d\u0442\u044b \u0441\u0435\u0439\u0447\u0430\u0441"}
        };
        int cx = panelX + 10;
        int cy = chatY + chatH + 5;
        for (String[] p : presets) {
            int cw = FontHelper.width(this.font, p[0]) + 10;
            if (cx + cw > panelX + panelW - 10) {
                break;
            }
            QuickChip chip = new QuickChip(cx, cy, cw, 15, p[0], p[1]);
            chips.add(chip);
            boolean hov = mouseX >= chip.x && mouseX <= chip.x + chip.w && mouseY >= chip.y && mouseY <= chip.y + chip.h;
            GuiShapeUtils.fillRoundedRect(g, chip.x, chip.y, chip.w, chip.h, 4, hov ? ThemeManager.withAlpha(ThemeManager.primaryArgb(), 150) : 0xB8111827);
            GuiShapeUtils.drawRoundedBorder(g, chip.x, chip.y, chip.w, chip.h, 4, hov ? ThemeManager.accentArgb() : ThemeManager.borderArgb());
            FontHelper.draw(g, this.font, p[0], chip.x + 5, chip.y + 3, 0xFFE2E8F0, false);
            cx += cw + 4;
        }

        // Input box & Send button
        GuiShapeUtils.fillRoundedRect(g, inputX, inputY, inputW, inputH, 5, 0xE60F172A);
        GuiShapeUtils.drawRoundedBorder(g, inputX, inputY, inputW, inputH, 5, ThemeManager.accentArgb());
        String shown = input.isEmpty() ? "\u041d\u0430\u043f\u0438\u0448\u0438 \u0432\u043e\u043f\u0440\u043e\u0441 \u0438 \u043d\u0430\u0436\u043c\u0438 Enter..." : input + ((System.currentTimeMillis() / 500L % 2L == 0L) ? "_" : "");
        while (FontHelper.width(this.font, shown) > inputW - 12 && shown.length() > 4) {
            shown = shown.substring(1);
        }
        FontHelper.draw(g, this.font, shown, inputX + 6, inputY + 6, input.isEmpty() ? 0xFF64748B : 0xFFF8FAFC, false);

        boolean sendHov = mouseX >= sendX && mouseX <= sendX + sendW && mouseY >= sendY && mouseY <= sendY + sendH;
        GuiShapeUtils.fillRoundedRect(g, sendX, sendY, sendW, sendH, 5, ThemeManager.withAlpha(ThemeManager.primaryArgb(), sendHov ? 225 : 165));
        GuiShapeUtils.drawRoundedBorder(g, sendX, sendY, sendW, sendH, 5, ThemeManager.accentArgb());
        FontHelper.drawCentered(g, this.font, "\u0421\u043f\u0440\u043e\u0441\u0438\u0442\u044c", sendX + sendW / 2, sendY + 6, 0xFFFFFFFF);
    }

    private void ask(String raw) {
        if (raw == null || raw.isBlank()) {
            return;
        }
        String q = raw.trim();
        MESSAGES.add(new String[]{"user", "\u0422\u044b: " + q});
        HolyWikiAssistant.WikiAnswer ans = HolyWikiAssistant.ask(q);
        MESSAGES.add(new String[]{"ai", "\u25b8 " + ans.title() + "\n" + ans.body()});
        while (MESSAGES.size() > 18) {
            MESSAGES.remove(0);
        }
        input = "";
        // Jump to bottom
        scrollOffset = Integer.MAX_VALUE;
    }

    private List<String[]> buildLines(int maxW) {
        List<String[]> out = new ArrayList<>();
        for (int i = 0; i < MESSAGES.size(); i++) {
            String[] msg = MESSAGES.get(i);
            int col = "user".equals(msg[0]) ? 0xFF38BDF8 : 0xFFE2E8F0;
            for (String para : msg[1].split("\n")) {
                wrapLine(para, maxW, col, out);
            }
            if (i + 1 < MESSAGES.size()) {
                out.add(new String[]{" ", Integer.toString(0xFF475569)});
            }
        }
        return out;
    }

    private void wrapLine(String text, int maxW, int col, List<String[]> out) {
        if (text.isEmpty()) {
            out.add(new String[]{" ", Integer.toString(col)});
            return;
        }
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = cur.isEmpty() ? word : cur + " " + word;
            if (FontHelper.width(this.font, candidate) <= maxW) {
                cur.setLength(0);
                cur.append(candidate);
            } else {
                if (!cur.isEmpty()) {
                    out.add(new String[]{cur.toString(), Integer.toString(col)});
                }
                cur.setLength(0);
                cur.append(word);
            }
        }
        if (!cur.isEmpty()) {
            out.add(new String[]{cur.toString(), Integer.toString(col)});
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        if (mx >= backX && mx <= backX + backW && my >= backY && my <= backY + backH) {
            Minecraft.getInstance().setScreen(parent);
            return true;
        }
        if (mx >= sendX && mx <= sendX + sendW && my >= sendY && my <= sendY + sendH) {
            ask(input);
            return true;
        }
        for (QuickChip chip : chips) {
            if (mx >= chip.x && mx <= chip.x + chip.w && my >= chip.y && my <= chip.y + chip.h) {
                ask(chip.query);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= chatX && mouseX <= chatX + chatW && mouseY >= chatY && mouseY <= chatY + chatH) {
            scrollOffset = Math.max(0, scrollOffset - (int) Math.round(verticalAmount * 3.0));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == 256) {
            Minecraft.getInstance().setScreen(parent);
            return true;
        }
        if (key == 257 || key == 335) {
            ask(input);
            return true;
        }
        if (key == 259 && !input.isEmpty()) {
            input = input.substring(0, input.length() - 1);
            return true;
        }
        if (key == 86 && (event.modifiers() & 2) != 0 && this.minecraft != null && this.minecraft.keyboardHandler != null) {
            String clip = this.minecraft.keyboardHandler.getClipboard();
            if (clip != null && !clip.isEmpty()) {
                input = (input + clip.replaceAll("[\r\n]+", " "));
                if (input.length() > 110) {
                    input = input.substring(0, 110);
                }
            }
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (event.isAllowedChatCharacter() && input.length() < 110) {
            input = input + event.codepointAsString();
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record QuickChip(int x, int y, int w, int h, String label, String query) {
    }
}
