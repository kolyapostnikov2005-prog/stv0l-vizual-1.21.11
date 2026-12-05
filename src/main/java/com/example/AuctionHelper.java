/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
 *  net.minecraft.core.NonNullList
 *  net.minecraft.core.component.DataComponents
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.network.chat.Component
 *  net.minecraft.world.inventory.Slot
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.component.ItemLore
 */
package com.example;

import com.example.EventTracker;
import com.example.GuiShapeUtils;
import com.example.StorageClusterMod;
import com.example.ThemeManager;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

public final class AuctionHelper {
    private static final Pattern STRIP_COLOR = Pattern.compile("(?i)\u00a7x(?:\u00a7[0-9a-f]){6}|\u00a7[0-9a-fk-orx]");
    private static final Pattern TOTAL_PRICE_KEYWORD = Pattern.compile("(?i)(?:\u0446\u0435\u043d\u0430|\u0441\u0442\u043e\u0438\u043c\u043e\u0441\u0442\u044c|\u0432\u044b\u043a\u0443\u043f|price)(?!\\s*\u0437\u0430\\s*(?:1|\u043e\u0434\u043d|\u0448\u0442))[^0-9]*([0-9][0-9\\s.,_]*)(\u043a\u043a|\u043a|kk|k|m|\u043c)?");
    private static final Pattern UNIT_PRICE_KEYWORD = Pattern.compile("(?i)\u0437\u0430\\s*(?:1\\s*)?(?:\u0448\u0442\\.?|\u0448\u0442\u0443\u043a[\u0443\u0438]?|\u0435\u0434\\.?)[^0-9]*([0-9][0-9\\s.,_]*)(\u043a\u043a|\u043a|kk|k|m|\u043c)?");
    private static final Pattern CURRENCY_NUMBER = Pattern.compile("(?i)(?:\\$|\u00a4|\u26c1)\\s*([0-9][0-9\\s.,_]*)(\u043a\u043a|\u043a|kk|k|m|\u043c)?|([0-9][0-9\\s.,_]*)(\u043a\u043a|\u043a|kk|k|m|\u043c)?\\s*(?:\\$|\u00a4|\u26c1|\u043c\u043e\u043d\u0435\u0442[\u0430\u044b]?|coins?|\u0440\u0443\u0431)");
    private static final Pattern TRAILING_STACK_HINT = Pattern.compile("\\s*(?:\\[|\\()\\s*[x\u0445]?\\s*\\d+\\s*(?:\u0448\u0442\\.?|x)?\\s*(?:\\]|\\))\\s*$");
    private static final DecimalFormat PRICE_FORMAT = AuctionHelper.createFormatter();
    private static final Map<Integer, SlotPrice> cachedSlotPrices = new HashMap<Integer, SlotPrice>();
    private static final Map<String, Double> bestUnitPriceByGroup = new HashMap<String, Double>();
    private static final Map<String, Integer> groupCounts = new HashMap<String, Integer>();
    private static boolean auctionActiveOnScreen = false;

    private AuctionHelper() {
    }

    private static DecimalFormat createFormatter() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(' ');
        return new DecimalFormat("#,##0.##", symbols);
    }

    public static void analyzeScreen(AbstractContainerScreen<?> screen) {
        cachedSlotPrices.clear();
        bestUnitPriceByGroup.clear();
        groupCounts.clear();
        auctionActiveOnScreen = false;
        if (!FeatureControlClient.isActive("auctionhelper", StorageClusterMod.auctionHelperEnabled) || screen == null) {
            return;
        }
        NonNullList slots = screen.getMenu().slots;
        int containerSlotLimit = Math.max(0, slots.size() - 36);
        if (containerSlotLimit <= 0) {
            return;
        }
        String title = EventTracker.cleanText(screen.getTitle().getString()).toLowerCase(Locale.ROOT);
        boolean titleLooksLikeAuction = AuctionHelper.isAuctionTitle(title);
        for (int i = 0; i < containerSlotLimit; ++i) {
            SlotPrice parsed;
            Slot slot = (Slot)slots.get(i);
            ItemStack stack = slot.getItem();
            if (stack.isEmpty() || (parsed = AuctionHelper.extractSlotPrice(stack)) == null) continue;
            cachedSlotPrices.put(slot.index, parsed);
            bestUnitPriceByGroup.merge(parsed.groupKey(), parsed.unitPrice(), Math::min);
            groupCounts.merge(parsed.groupKey(), 1, Integer::sum);
        }
        boolean bl = auctionActiveOnScreen = !cachedSlotPrices.isEmpty() && (titleLooksLikeAuction || cachedSlotPrices.size() >= 2);
        if (!auctionActiveOnScreen) {
            cachedSlotPrices.clear();
            bestUnitPriceByGroup.clear();
            groupCounts.clear();
        }
    }

    public static void renderSlotBack(GuiGraphics guiGraphics, Slot slot) {
        if (!AuctionHelper.isBestComparableSlot(slot)) {
            return;
        }
        guiGraphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 1428342110);
    }

    public static void renderSlotFront(GuiGraphics guiGraphics, Slot slot) {
        if (!AuctionHelper.isBestComparableSlot(slot)) {
            return;
        }
        int sx = slot.x;
        int sy = slot.y;
        guiGraphics.fill(sx, sy, sx + 16, sy + 1, -11870592);
        guiGraphics.fill(sx, sy + 15, sx + 16, sy + 16, -11870592);
        guiGraphics.fill(sx, sy, sx + 1, sy + 16, -11870592);
        guiGraphics.fill(sx + 15, sy, sx + 16, sy + 16, -11870592);
        Minecraft mc = Minecraft.getInstance();
        guiGraphics.drawString(mc.font, "\u2605", sx + 1, sy + 1, -11870592, true);
    }

    public static void renderInfoOverlay(GuiGraphics guiGraphics, AbstractContainerScreen<?> screen, Slot hoveredSlot) {
        int statusColor;
        Object line2;
        Object line1;
        SlotPrice hoveredInfo;
        if (!auctionActiveOnScreen) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        String header = "\u041f\u043e\u043c\u043e\u0449\u043d\u0438\u043a /ah  (" + cachedSlotPrices.size() + " \u043b\u043e\u0442\u043e\u0432)";
        SlotPrice slotPrice = hoveredInfo = hoveredSlot != null ? cachedSlotPrices.get(hoveredSlot.index) : null;
        if (hoveredInfo != null) {
            Double best = bestUnitPriceByGroup.get(hoveredInfo.groupKey());
            int countInGroup = groupCounts.getOrDefault(hoveredInfo.groupKey(), 1);
            boolean isBest = best != null && Math.abs(hoveredInfo.unitPrice() - best) <= 0.01;
            line1 = "\u041b\u043e\u0442: $" + AuctionHelper.formatPrice(hoveredInfo.totalPrice()) + "  |  1 \u0448\u0442: $" + AuctionHelper.formatPrice(hoveredInfo.unitPrice());
            if (countInGroup >= 2 && isBest) {
                line2 = "\u2605 \u041b\u0443\u0447\u0448\u0430\u044f \u0446\u0435\u043d\u0430 \u0437\u0430 1 \u0448\u0442. (\u0441\u0440\u0435\u0434\u0438 " + countInGroup + " \u043b\u043e\u0442\u043e\u0432)";
                statusColor = -11870592;
            } else if (countInGroup >= 2 && best != null && best > 0.0) {
                double diffPct = (hoveredInfo.unitPrice() - best) / best * 100.0;
                line2 = String.format("\u0414\u043e\u0440\u043e\u0436\u0435 \u043b\u0443\u0447\u0448\u0435\u0439 ($%s) \u043d\u0430 +%.0f%%", AuctionHelper.formatPrice(best), diffPct);
                statusColor = -278748;
            } else {
                line2 = "\u0415\u0434\u0438\u043d\u0441\u0442\u0432\u0435\u043d\u043d\u044b\u0439 \u043b\u043e\u0442 \u044d\u0442\u043e\u0433\u043e \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430 \u043d\u0430 \u0441\u0442\u0440\u0430\u043d\u0438\u0446\u0435";
                statusColor = -7035976;
            }
        } else {
            line1 = "\u0417\u0435\u043b\u0451\u043d\u0430\u044f \u0440\u0430\u043c\u043a\u0430 \u2605 \u2014 \u043b\u0443\u0447\u0448\u0430\u044f \u0446\u0435\u043d\u0430 \u0437\u0430 1 \u0448\u0442. \u0432 \u0433\u0440\u0443\u043f\u043f\u0435";
            line2 = "\u041d\u0430\u0432\u0435\u0434\u0438 \u043d\u0430 \u043b\u044e\u0431\u043e\u0439 \u043b\u043e\u0442 \u0434\u043b\u044f \u0440\u0430\u0441\u0447\u0451\u0442\u0430 \u0446\u0435\u043d\u044b \u0437\u0430 1 \u0448\u0442.";
            statusColor = -7035976;
        }
        int width = Math.max(210, Math.max(mc.font.width((String)line1), mc.font.width((String)line2)) + 16);
        int height = 44;
        int x = (guiGraphics.guiWidth() - width) / 2;
        int y = 6;
        GuiShapeUtils.fillRoundedRect(guiGraphics, x, y, width, height, 5, -536014824);
        GuiShapeUtils.drawRoundedBorder(guiGraphics, x, y, width, height, 5, ThemeManager.borderArgb());
        GuiShapeUtils.fillRoundedTopAccent(guiGraphics, x, y, width, 5, -11870592);
        guiGraphics.drawString(mc.font, header, x + 8, y + 5, -8530948, false);
        guiGraphics.drawString(mc.font, (String)line1, x + 8, y + 17, -920071, false);
        guiGraphics.drawString(mc.font, (String)line2, x + 8, y + 29, statusColor, false);
    }

    public static void appendTooltipPrice(ItemStack stack, List<Component> lines) {
        boolean isBest;
        if (!FeatureControlClient.isActive("auctionhelper", StorageClusterMod.auctionHelperEnabled) || !auctionActiveOnScreen || stack == null || stack.isEmpty() || lines == null) {
            return;
        }
        ArrayList<String> plainLines = new ArrayList<String>(lines.size());
        for (int i = 1; i < lines.size(); ++i) {
            String clean = AuctionHelper.stripAll(lines.get(i).getString());
            if (clean.isEmpty()) continue;
            plainLines.add(clean);
        }
        SlotPrice info = AuctionHelper.extractSlotPriceFromLines(stack, plainLines);
        if (info == null) {
            return;
        }
        Double best = bestUnitPriceByGroup.get(info.groupKey());
        int count = groupCounts.getOrDefault(info.groupKey(), 1);
        boolean bl = isBest = count >= 2 && best != null && Math.abs(info.unitPrice() - best) <= 0.01;
        String suffix = isBest ? " \u00a7a\u2605 \u041b\u0423\u0427\u0428\u0410\u042f" : (count >= 2 && best != null ? " \u00a7e(\u043b\u0443\u0447\u0448\u0430\u044f: $" + AuctionHelper.formatPrice(best) + ")" : "");
        lines.add((Component)Component.literal((String)("\u00a7b[AH] \u00a7f\u0417\u0430 1 \u0448\u0442.: \u00a7a$" + AuctionHelper.formatPrice(info.unitPrice()) + suffix)));
    }

    static boolean isAuctionTitle(String cleanLowerTitle) {
        return cleanLowerTitle.contains("\u0430\u0443\u043a\u0446\u0438\u043e\u043d") || cleanLowerTitle.contains("auction") || cleanLowerTitle.contains("/ah") || cleanLowerTitle.contains("\u043f\u043e\u0438\u0441\u043a") || cleanLowerTitle.contains("\u0440\u044b\u043d\u043e\u043a") || cleanLowerTitle.contains("\u043c\u0430\u0440\u043a\u0435\u0442");
    }

    private static boolean isBestComparableSlot(Slot slot) {
        if (!auctionActiveOnScreen || slot == null) {
            return false;
        }
        SlotPrice info = cachedSlotPrices.get(slot.index);
        if (info == null) {
            return false;
        }
        if (groupCounts.getOrDefault(info.groupKey(), 1) < 2) {
            return false;
        }
        Double best = bestUnitPriceByGroup.get(info.groupKey());
        return best != null && Math.abs(info.unitPrice() - best) <= 0.01;
    }

    static SlotPrice extractSlotPrice(ItemStack stack) {
        return AuctionHelper.extractSlotPriceFromLines(stack, AuctionHelper.collectLoreLines(stack));
    }

    private static SlotPrice extractSlotPriceFromLines(ItemStack stack, List<String> plainLines) {
        if (plainLines.isEmpty()) {
            return null;
        }
        boolean hasAuctionMarkers = false;
        for (String line : plainLines) {
            String lower = line.toLowerCase(Locale.ROOT);
            if (lower.contains("\u0431\u0430\u043b\u0430\u043d\u0441:") || lower.contains("\u0432\u0430\u0448 \u0431\u0430\u043b\u0430\u043d\u0441") || lower.contains("\u0441\u043b\u0435\u0434\u0443\u044e\u0449\u0430\u044f \u0441\u0442\u0440\u0430\u043d\u0438\u0446") || lower.contains("\u043f\u0440\u0435\u0434\u044b\u0434\u0443\u0449\u0430\u044f \u0441\u0442\u0440\u0430\u043d\u0438\u0446") || lower.contains("\u043d\u0430\u0436\u043c\u0438\u0442\u0435, \u0447\u0442\u043e\u0431\u044b \u043e\u0431\u043d\u043e\u0432\u0438\u0442\u044c") || lower.contains("\u0441\u043e\u0440\u0442\u0438\u0440\u043e\u0432\u043a\u0430:") || lower.contains("\u043a\u0430\u0442\u0435\u0433\u043e\u0440\u0438\u044f:")) {
                return null;
            }
            if (!lower.contains("\u043f\u0440\u043e\u0434\u0430\u0432\u0435\u0446") && !lower.contains("\u0438\u0441\u0442\u0435\u043a\u0430\u0435\u0442") && !lower.contains("\u0446\u0435\u043d\u0430") && !lower.contains("\u0441\u0442\u043e\u0438\u043c\u043e\u0441\u0442\u044c") && !lower.contains("\u043d\u0430\u0436\u043c\u0438\u0442\u0435, \u0447\u0442\u043e\u0431\u044b \u043a\u0443\u043f\u0438\u0442\u044c")) continue;
            hasAuctionMarkers = true;
        }
        if (!hasAuctionMarkers) {
            return null;
        }
        Double totalPrice = null;
        Double explicitUnitPrice = null;
        for (String plain : plainLines) {
            Double parsed;
            Double parsed2;
            Matcher unitMatcher = UNIT_PRICE_KEYWORD.matcher(plain);
            if (unitMatcher.find() && (parsed2 = AuctionHelper.parseNumberWithSuffix(unitMatcher.group(1), unitMatcher.group(2))) != null && parsed2 > 0.0) {
                explicitUnitPrice = parsed2;
                continue;
            }
            Matcher totalMatcher = TOTAL_PRICE_KEYWORD.matcher(plain);
            if (!totalMatcher.find() || (parsed = AuctionHelper.parseNumberWithSuffix(totalMatcher.group(1), totalMatcher.group(2))) == null || !(parsed > 0.0)) continue;
            totalPrice = parsed;
            break;
        }
        if (totalPrice == null) {
            for (String plain : plainLines) {
                String s;
                String n;
                Double parsed;
                Matcher cur;
                if (plain.toLowerCase(Locale.ROOT).contains("\u0437\u0430 1") || !(cur = CURRENCY_NUMBER.matcher(plain)).find() || (parsed = AuctionHelper.parseNumberWithSuffix(n = cur.group(1) != null ? cur.group(1) : cur.group(3), s = cur.group(2) != null ? cur.group(2) : cur.group(4))) == null || !(parsed > 0.0)) continue;
                totalPrice = parsed;
                break;
            }
        }
        int count = Math.max(1, stack.getCount());
        if (totalPrice == null && explicitUnitPrice != null) {
            totalPrice = explicitUnitPrice * (double)count;
        }
        if (totalPrice == null || totalPrice <= 0.0) {
            return null;
        }
        double unitPrice = explicitUnitPrice != null ? explicitUnitPrice : totalPrice / (double)count;
        return new SlotPrice(totalPrice, unitPrice, AuctionHelper.buildGroupKey(stack));
    }

    static List<String> collectLoreLines(ItemStack stack) {
        ArrayList<String> result = new ArrayList<String>();
        ItemLore lore = (ItemLore)stack.get(DataComponents.LORE);
        if (lore != null && !lore.lines().isEmpty()) {
            for (Component c : lore.lines()) {
                String clean = AuctionHelper.stripAll(c.getString());
                if (clean.isEmpty()) continue;
                result.add(clean);
            }
        }
        return result;
    }

    static String stripAll(String raw) {
        if (raw == null) {
            return "";
        }
        return STRIP_COLOR.matcher(raw).replaceAll("").trim();
    }

    static Double parseNumberWithSuffix(String rawNum, String suffix) {
        if (rawNum == null) {
            return null;
        }
        String cleaned = rawNum.replace(" ", "").replace("_", "").trim();
        if (cleaned.isEmpty()) {
            return null;
        }
        int lastComma = cleaned.lastIndexOf(44);
        int lastDot = cleaned.lastIndexOf(46);
        int digitsAfter;
        if (lastComma >= 0 && lastDot >= 0) {
            cleaned = cleaned.replace(",", "");
        } else if (lastComma >= 0) {
            digitsAfter = cleaned.length() - lastComma - 1;
            cleaned = digitsAfter == 3 ? cleaned.replace(",", "") : cleaned.replace(',', '.');
        } else if (lastDot >= 0) {
            digitsAfter = cleaned.length() - lastDot - 1;
            if (cleaned.indexOf(46) != lastDot || digitsAfter == 3) {
                cleaned = cleaned.replace(".", "");
            }
        }
        try {
            double value = Double.parseDouble(cleaned);
            if (suffix != null) {
                String s = suffix.toLowerCase(Locale.ROOT);
                if (s.equals("k") || s.equals("\u043a")) {
                    value *= 1000.0;
                } else if (s.equals("kk") || s.equals("\u043a\u043a") || s.equals("m") || s.equals("\u043c")) {
                    value *= 1000000.0;
                }
            }
            return value;
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    private static String buildGroupKey(ItemStack stack) {
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        String name = AuctionHelper.stripAll(stack.getHoverName().getString());
        name = TRAILING_STACK_HINT.matcher(name).replaceAll("").trim().toLowerCase(Locale.ROOT);
        return id + "|" + name;
    }

    static String formatPrice(double value) {
        return PRICE_FORMAT.format(value);
    }

    record SlotPrice(double totalPrice, double unitPrice, String groupKey) {
    }
}

