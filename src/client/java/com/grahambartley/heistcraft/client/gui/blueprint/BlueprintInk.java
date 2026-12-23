package com.grahambartley.heistcraft.client.gui.blueprint;

import java.util.List;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class BlueprintInk {

  public static final int CHALK = 0xFFF0F8FF;
  public static final int LINE = 0xFF9ECFFF;
  public static final int GRID = 0x2A9ECFFF;
  public static final int ROOM_FILL = 0x269ECFFF;
  public static final int OTHER_LEVEL = 0x669ECFFF;
  public static final int PANEL = 0xF01E5092;
  private static final int GRID_STEP = 8;
  private static final int TOOLTIP_PAD = 4;

  private BlueprintInk() {}

  public static void drawFrame(
      final DrawContext context,
      final int left,
      final int top,
      final int right,
      final int bottom,
      final int titleLine,
      final int footerLine) {
    for (int x = left + GRID_STEP; x < right; x += GRID_STEP) {
      context.fill(x, titleLine + 1, x + 1, footerLine, GRID);
    }
    for (int y = titleLine + GRID_STEP; y < footerLine; y += GRID_STEP) {
      context.fill(left + 1, y, right - 1, y + 1, GRID);
    }
    context.drawBorder(left, top, right - left, bottom - top, LINE);
    context.fill(left, titleLine, right, titleLine + 1, LINE);
    context.fill(left, footerLine, right, footerLine + 1, LINE);
  }

  public static void drawTooltip(
      final DrawContext context,
      final TextRenderer textRenderer,
      final List<Text> lines,
      final int mouseX,
      final int mouseY) {
    final int lineHeight = textRenderer.fontHeight + 1;
    final int boxWidth =
        lines.stream().mapToInt(textRenderer::getWidth).max().orElse(0) + TOOLTIP_PAD * 2;
    final int boxHeight = lines.size() * lineHeight + TOOLTIP_PAD * 2 - 1;
    final int x = Math.max(2, Math.min(mouseX + 10, context.getScaledWindowWidth() - boxWidth - 2));
    final int y =
        Math.clamp(mouseY - 6, 2, Math.max(2, context.getScaledWindowHeight() - boxHeight - 2));
    context.getMatrices().push();
    context.getMatrices().translate(0, 0, 400);
    context.fill(x, y, x + boxWidth, y + boxHeight, PANEL);
    context.drawBorder(x, y, boxWidth, boxHeight, LINE);
    for (int index = 0; index < lines.size(); index++) {
      context.drawText(
          textRenderer,
          lines.get(index),
          x + TOOLTIP_PAD,
          y + TOOLTIP_PAD + index * lineHeight,
          index == 0 ? CHALK : LINE,
          false);
    }
    context.getMatrices().pop();
  }
}
