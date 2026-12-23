package com.grahambartley.heistcraft.client.gui.downed;

import com.grahambartley.heistcraft.client.downed.ReviveHold;
import com.grahambartley.heistcraft.network.DownedPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipBackgroundRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class DownedHud {

  private static final DownedReadout READOUT = new DownedReadout();
  private static final int BELOW_CROSSHAIR = 24;
  private static final int MIN_WIDTH = 120;
  private static final int TEXT_HEIGHT = 8;
  private static final int BAR_TOP = 11;
  private static final int BAR_HEIGHT = 4;
  private static final int PANEL_GAP = 8;
  private static final int TROUGH_COLOR = 0xFF1A1A1A;
  private static final int BLEED_COLOR = 0xFFD03030;
  private static final int REVIVE_COLOR = 0xFF4CC04C;
  private static final int WHITE = 0xFFFFFFFF;

  private DownedHud() {}

  public static void register() {
    HudRenderCallback.EVENT.register(DownedHud::render);
    ClientTickEvents.END_CLIENT_TICK.register(
        client -> {
          if (!client.isPaused()) {
            READOUT.tick();
          }
        });
    ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> READOUT.clear());
  }

  public static void receive(final DownedPayload payload) {
    READOUT.receive(payload);
  }

  private static void render(final DrawContext context, final RenderTickCounter counter) {
    final MinecraftClient client = MinecraftClient.getInstance();
    if (client.player == null || client.options.hudHidden) {
      return;
    }
    final TextRenderer font = client.textRenderer;
    int top = context.getScaledWindowHeight() / 2 + BELOW_CROSSHAIR;
    if (READOUT.down()) {
      final Text title =
          Text.translatable("heistcraft.hud.downed", READOUT.secondsLeft())
              .formatted(Formatting.RED);
      final int width = widthOf(font, title);
      top = panel(context, font, title, top, READOUT.bleedPixels(width), BLEED_COLOR);
    }
    if (READOUT.reviving()) {
      final Text title =
          Text.translatable(
              READOUT.down() ? "heistcraft.hud.revived_by" : "heistcraft.hud.reviving",
              READOUT.other());
      panel(context, font, title, top, READOUT.revivePixels(widthOf(font, title)), REVIVE_COLOR);
      return;
    }
    final int hintTop = top;
    ReviveHold.aimedAt(client).ifPresent(mate -> hint(context, font, client.player, mate, hintTop));
  }

  private static void hint(
      final DrawContext context,
      final TextRenderer font,
      final PlayerEntity player,
      final PlayerEntity mate,
      final int top) {
    final Text text =
        Text.translatable(
            "heistcraft.hud.revive_hint",
            Text.keybind(ReviveHold.key(player)),
            mate.getGameProfile().getName());
    final int width = font.getWidth(text);
    final int left = (context.getScaledWindowWidth() - width) / 2;
    TooltipBackgroundRenderer.render(context, left, top, width, TEXT_HEIGHT, 0);
    context.drawText(font, text, left, top, WHITE, true);
  }

  private static int panel(
      final DrawContext context,
      final TextRenderer font,
      final Text title,
      final int top,
      final int filled,
      final int color) {
    final int width = widthOf(font, title);
    final int left = (context.getScaledWindowWidth() - width) / 2;
    final int barTop = top + BAR_TOP;
    TooltipBackgroundRenderer.render(context, left, top, width, BAR_TOP + BAR_HEIGHT, 0);
    context.drawText(font, title, left + (width - font.getWidth(title)) / 2, top, WHITE, true);
    context.fill(left, barTop, left + width, barTop + BAR_HEIGHT, TROUGH_COLOR);
    context.fill(left, barTop, left + filled, barTop + BAR_HEIGHT, color);
    return barTop + BAR_HEIGHT + PANEL_GAP;
  }

  private static int widthOf(final TextRenderer font, final Text title) {
    return Math.max(MIN_WIDTH, font.getWidth(title));
  }
}
