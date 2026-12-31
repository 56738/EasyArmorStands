package me.m56738.easyarmorstands.modded.client;

import me.m56738.easyarmorstands.api.EasyArmorStands;
import me.m56738.easyarmorstands.modded.protocol.EditorHudPayload;
import net.kyori.adventure.platform.modcommon.MinecraftAudiences;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class EditorHud {
    public static final Identifier LAYER_ID = MinecraftAudiences.asNative(EasyArmorStands.key("hud"));

    // Vanilla overlay message (action bar) draws text at guiHeight - 68 - 4 = guiHeight - 72.
    private static final int ACTION_BAR_TEXT_OFFSET_Y = 72;
    // textWithBackdrop adds 2px top and 2px bottom around 9px lineHeight (13px total); 14px keeps a 1px gap.
    private static final int LINE_STEP = 14;
    // Crosshair is 15x15 centered at guiHeight / 2; 12px places 1x cursor text cleanly below it.
    private static final int CURSOR_OFFSET_Y = 12;
    private static final int HORIZONTAL_MARGIN = 10;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final Component HINT_SEPARATOR = Component.literal("  ");

    private volatile EditorHudPayload state = EditorHudPayload.EMPTY;

    public void setState(EditorHudPayload state) {
        this.state = state;
    }

    public void clear() {
        this.state = EditorHudPayload.EMPTY;
    }

    public void renderOverlayMessage(GuiGraphicsExtractor graphics, Consumer<GuiGraphicsExtractor> original) {
        int offset = getOverlayMessageOffset(graphics);
        if (offset > 0) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(0, -offset);
            original.accept(graphics);
            graphics.pose().popMatrix();
        } else {
            original.accept(graphics);
        }
    }

    private int getOverlayMessageOffset(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gui.hud.isHidden()) {
            return 0;
        }
        EditorHudPayload current = this.state;
        int lines = layoutHintRows(minecraft.font, current.hints(), graphics.guiWidth()).size();
        if (hasVisibleText(current.status())) {
            lines++;
        }
        return lines * LINE_STEP;
    }

    public void extractRenderState(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gui.hud.isHidden()) {
            return;
        }

        EditorHudPayload current = this.state;
        Font font = minecraft.font;
        List<Component> hintRows = layoutHintRows(font, current.hints(), graphics.guiWidth());
        boolean hasStatus = hasVisibleText(current.status());
        boolean hasCursor = hasVisibleText(current.cursor());
        if (hintRows.isEmpty() && !hasStatus && !hasCursor) {
            return;
        }

        graphics.nextStratum();

        int y = graphics.guiHeight() - ACTION_BAR_TEXT_OFFSET_Y;
        if (!hintRows.isEmpty()) {
            y = renderHints(graphics, font, hintRows, y);
        }
        if (hasStatus) {
            renderStatus(graphics, font, current.status(), y);
        }
        if (hasCursor) {
            renderCursor(graphics, font, current.cursor());
        }
    }

    private int renderHints(GuiGraphicsExtractor graphics, Font font, List<Component> hintRows, int bottomY) {
        int y = bottomY;
        for (int i = hintRows.size() - 1; i >= 0; i--) {
            drawCenteredLine(graphics, font, hintRows.get(i), y);
            y -= LINE_STEP;
        }
        return y;
    }

    private void renderStatus(GuiGraphicsExtractor graphics, Font font, Component status, int y) {
        drawCenteredLine(graphics, font, status, y);
    }

    private void renderCursor(GuiGraphicsExtractor graphics, Font font, Component cursor) {
        drawCenteredLine(graphics, font, cursor, graphics.guiHeight() / 2 + CURSOR_OFFSET_Y);
    }

    private static void drawCenteredLine(GuiGraphicsExtractor graphics, Font font, Component line, int y) {
        int width = font.width(line);
        int x = graphics.guiWidth() / 2 - width / 2;
        graphics.textWithBackdrop(font, line, x, y, width, TEXT_COLOR);
    }

    private static List<Component> layoutHintRows(Font font, List<EditorHudPayload.Entry> hints, int guiWidth) {
        if (hints.isEmpty()) {
            return List.of();
        }
        int maxRowWidth = Math.max(100, guiWidth - HORIZONTAL_MARGIN * 2);
        int separatorWidth = font.width(HINT_SEPARATOR);

        List<Component> rows = new ArrayList<>();
        MutableComponent currentRow = null;
        int currentRowWidth = 0;

        for (EditorHudPayload.Entry entry : hints) {
            Component hint = Component.empty()
                    .withStyle(entry.label().getStyle())
                    .append("[")
                    .append(entry.key())
                    .append("] ")
                    .append(entry.label());
            int hintWidth = font.width(hint);

            if (currentRow != null && currentRowWidth + separatorWidth + hintWidth > maxRowWidth) {
                rows.add(currentRow);
                currentRow = null;
                currentRowWidth = 0;
            }

            if (currentRow == null) {
                currentRow = Component.empty().append(hint);
                currentRowWidth = hintWidth;
            } else {
                currentRow.append(HINT_SEPARATOR).append(hint);
                currentRowWidth += separatorWidth + hintWidth;
            }
        }
        if (currentRow != null) {
            rows.add(currentRow);
        }
        return rows;
    }

    private static boolean hasVisibleText(Component component) {
        return !component.equals(Component.empty()) && !component.getString().isEmpty();
    }
}
