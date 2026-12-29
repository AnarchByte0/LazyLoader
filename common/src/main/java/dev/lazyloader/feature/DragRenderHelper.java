package dev.lazyloader.feature;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.network.chat.Component;

public final class DragRenderHelper {
    private static final int DROP_LINE_COLOR = 0xFF33CCFF;
    private static final int GHOST_BG_COLOR = 0xCC1E222A;
    private static final int GHOST_BORDER_COLOR = 0xFF33CCFF;
    private static final int GHOST_TEXT_COLOR = 0xFFFFFFFF;
    private static final int EDGE_SCROLL_ZONE = 18;
    private static final double EDGE_SCROLL_SPEED = 4.0;

    private DragRenderHelper() {}

    public static void renderDropLine(GuiGraphicsExtractor graphics, int left, int right, int y) {
        graphics.fill(left, y - 1, right, y + 1, DROP_LINE_COLOR);
        graphics.fill(left - 2, y - 3, left, y + 3, DROP_LINE_COLOR);
        graphics.fill(right, y - 3, right + 2, y + 3, DROP_LINE_COLOR);
    }

    public static void renderGhost(GuiGraphicsExtractor graphics, Font font, Component title, int mouseX, int mouseY) {
        int maxWidth = 180;
        String label = font.plainSubstrByWidth(title.getString(), maxWidth);
        int textWidth = font.width(label);
        int boxWidth = textWidth + 14;
        int boxHeight = 18;
        int x = mouseX + 10;
        int y = mouseY - boxHeight / 2;
        if (x + boxWidth > graphics.guiWidth() - 4) {
            x = mouseX - boxWidth - 10;
        }
        if (y < 4) {
            y = 4;
        }
        graphics.fill(x, y, x + boxWidth, y + boxHeight, GHOST_BG_COLOR);
        graphics.outline(x, y, boxWidth, boxHeight, GHOST_BORDER_COLOR);
        graphics.text(font, label, x + 7, y + 5, GHOST_TEXT_COLOR, true);
    }

    public static void autoScroll(AbstractSelectionList<?> list, double mouseY) {
        int top = list.getY();
        int bottom = list.getBottom();
        if (mouseY < top + EDGE_SCROLL_ZONE) {
            list.setScrollAmount(list.scrollAmount() - EDGE_SCROLL_SPEED);
        } else if (mouseY > bottom - EDGE_SCROLL_ZONE) {
            list.setScrollAmount(list.scrollAmount() + EDGE_SCROLL_SPEED);
        }
    }

    public static int computeInsertIndex(AbstractSelectionList<?> list, double mouseY, int count) {
        return computeInsertIndex(list, mouseY, 0, count);
    }

    public static int computeInsertIndex(AbstractSelectionList<?> list, double mouseY, int startIndex, int endIndex) {
        int start = Math.max(0, startIndex);
        for (int i = start; i < endIndex; i++) {
            int rowTop = list.getRowTop(i);
            int rowBottom = list.getRowBottom(i);
            int mid = (rowTop + rowBottom) / 2;
            if (mouseY < mid) {
                return i;
            }
        }
        return endIndex;
    }

    public static int computeDropLineY(AbstractSelectionList<?> list, int targetIndex, int count) {
        return computeDropLineY(list, targetIndex, 0, count);
    }

    public static int computeDropLineY(AbstractSelectionList<?> list, int targetIndex, int startIndex, int endIndex) {
        if (startIndex >= endIndex) {
            return startIndex > 0 ? list.getRowBottom(startIndex - 1) : list.getY() + 6;
        }
        if (targetIndex <= startIndex) {
            return list.getRowTop(startIndex);
        }
        if (targetIndex >= endIndex) {
            return list.getRowBottom(endIndex - 1);
        }
        return list.getRowTop(targetIndex);
    }
}
