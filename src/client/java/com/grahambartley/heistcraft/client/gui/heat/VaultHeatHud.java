package com.grahambartley.heistcraft.client.gui.heat;

import com.grahambartley.heistcraft.client.crew.CrewClient;
import com.grahambartley.heistcraft.config.PlayerSettings;
import com.grahambartley.heistcraft.crew.CrewMate;
import com.grahambartley.heistcraft.crew.CrewState;
import com.grahambartley.heistcraft.network.CoverPayload;
import com.grahambartley.heistcraft.network.VaultHeatPayload;
import com.grahambartley.heistcraft.vault.disguise.CoverState;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.QuietRun;
import com.grahambartley.shared.config.client.api.ClientSettings;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipBackgroundRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;

public final class VaultHeatHud {

  private static final HeatReadout READOUT = new HeatReadout();
  private static final int LEFT = 8;
  private static final int TOP = 8;
  private static final int ICON_SPACE = 20;
  private static final int MIN_TEXT_WIDTH = 100;
  private static final int PANEL_HEIGHT = 30;
  private static final int SHORT_PANEL_HEIGHT = 16;
  private static final int ICON_TOP = 3;
  private static final int BAR_TOP = 11;
  private static final int BAR_HEIGHT = 4;
  private static final int QUIET_TOP = 19;
  private static final int LINE_HEIGHT = 10;
  private static final int LINES_TOP = 8;
  private static final int CREW_TEXT_GAP = 2;
  private static final int COVER_TEXT_HEIGHT = 8;
  private static final int MARK_COLOR = 0xFF000000;
  private static final int TROUGH_COLOR = 0xFF1A1A1A;
  private static final int WHITE = 0xFFFFFFFF;
  private static final int RISE_COLOR = 0xFFFF55;
  private static final int MIN_VISIBLE_ALPHA = 8;

  private VaultHeatHud() {}

  public static void register() {
    HudRenderCallback.EVENT.register(VaultHeatHud::render);
    ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> READOUT.clear());
  }

  public static void receiveCover(final CoverPayload payload) {
    READOUT.receiveCover(payload);
  }

  public static void receive(final VaultHeatPayload payload) {
    final MinecraftClient client = MinecraftClient.getInstance();
    READOUT.receive(payload, client.world == null ? 0L : client.world.getTime());
  }

  private static void render(final DrawContext context, final RenderTickCounter counter) {
    final MinecraftClient client = MinecraftClient.getInstance();
    final VaultHeatPayload reading = READOUT.reading();
    if (!reading.inside()
        || client.world == null
        || client.options.hudHidden
        || client.getDebugHud().shouldShowDebugHud()
        || !ClientSettings.value(PlayerSettings.HEAT_HUD)) {
      return;
    }
    final long now = client.world.getTime();
    final TextRenderer font = client.textRenderer;
    final Text title =
        Text.translatable("heistcraft.hud.heat.band." + reading.band().asString())
            .formatted(titleFormat(reading.band()));
    final Text quiet = quietLine(reading.quietRun());
    final boolean tall = reading.quietRun().isShown();
    final int height = tall ? PANEL_HEIGHT : SHORT_PANEL_HEIGHT;
    final int textWidth =
        Math.max(MIN_TEXT_WIDTH, Math.max(font.getWidth(title), font.getWidth(quiet)));
    final int x = LEFT + READOUT.joltAt(now);
    TooltipBackgroundRenderer.render(context, x, TOP, ICON_SPACE + textWidth, height, 0);
    context.drawItem(icon(reading.band()), x, tall ? TOP + ICON_TOP : TOP);
    final int textLeft = x + ICON_SPACE;
    context.drawText(font, title, textLeft, TOP, WHITE, true);
    drawBar(context, reading, textLeft, TOP + BAR_TOP, textWidth);
    context.drawText(font, quiet, textLeft, TOP + QUIET_TOP, WHITE, true);
    final int coverBottom = drawCover(context, font, TOP + height + LINES_TOP);
    final int crewBottom = drawCrew(context, font, coverBottom);
    drawLines(context, font, crewBottom, now, counter.getTickDelta(false));
  }

  private static int drawCover(final DrawContext context, final TextRenderer font, final int top) {
    final CoverPayload cover = READOUT.cover();
    if (cover.state() == CoverState.NONE) {
      return top;
    }
    final boolean held = cover.state() == CoverState.HELD;
    final Text label =
        Text.translatable("heistcraft.hud.cover." + cover.state().key())
            .formatted(held ? Formatting.GRAY : Formatting.RED);
    final int width = Math.max(MIN_TEXT_WIDTH, font.getWidth(label));
    final int height = held ? BAR_TOP + BAR_HEIGHT : COVER_TEXT_HEIGHT;
    TooltipBackgroundRenderer.render(context, LEFT, top, width, height, 0);
    context.drawText(font, label, LEFT, top, WHITE, true);
    if (held) {
      final int barTop = top + BAR_TOP;
      context.fill(LEFT, barTop, LEFT + width, barTop + BAR_HEIGHT, TROUGH_COLOR);
      context.fill(
          LEFT,
          barTop,
          LEFT + SuspicionGauge.pixelAt(cover.suspicion(), width),
          barTop + BAR_HEIGHT,
          SuspicionGauge.color(cover.suspicion()));
    }
    return top + height + LINES_TOP;
  }

  private static int drawCrew(final DrawContext context, final TextRenderer font, final int top) {
    final List<Text> rows = CrewClient.mates().stream().map(VaultHeatHud::crewRow).toList();
    if (rows.isEmpty()) {
      return top;
    }
    final int width = rows.stream().mapToInt(font::getWidth).max().orElse(0);
    final int height = rows.size() * LINE_HEIGHT - CREW_TEXT_GAP;
    TooltipBackgroundRenderer.render(context, LEFT, top, width, height, 0);
    int y = top;
    for (final Text row : rows) {
      context.drawText(font, row, LEFT, y, WHITE, true);
      y += LINE_HEIGHT;
    }
    return top + height + LINES_TOP;
  }

  private static void drawBar(
      final DrawContext context,
      final VaultHeatPayload reading,
      final int left,
      final int top,
      final int width) {
    context.fill(left, top, left + width, top + BAR_HEIGHT, TROUGH_COLOR);
    final int filled = HeatGauge.pixelAt(reading.heat(), width);
    context.fill(left, top, left + filled, top + BAR_HEIGHT, HeatGauge.color(reading.band()));
    for (final int mark : List.of(reading.stirring(), reading.alarm(), reading.failsafe())) {
      final int at = left + HeatGauge.pixelAt(mark, width);
      context.fill(at, top, at + 1, top + BAR_HEIGHT, MARK_COLOR);
    }
  }

  private static void drawLines(
      final DrawContext context,
      final TextRenderer font,
      final int top,
      final long now,
      final float delta) {
    int y = top;
    for (final HeatRiseLine line : READOUT.linesAt(now)) {
      final int alpha = MathHelper.floor(line.opacityAt(now + (double) delta) * 255.0);
      if (alpha >= MIN_VISIBLE_ALPHA) {
        final Text text =
            Text.translatable(
                "heistcraft.hud.heat.rise",
                line.rise(),
                Text.translatable("heistcraft.hud.heat.source." + line.source().key()));
        context.drawText(font, text, LEFT, y, alpha << 24 | RISE_COLOR, true);
      }
      y += LINE_HEIGHT;
    }
  }

  private static ItemStack icon(final HeatBand band) {
    return switch (band) {
      case QUIET -> Items.FEATHER.getDefaultStack();
      case STIRRING -> Items.SPYGLASS.getDefaultStack();
      case ALARM -> Items.BELL.getDefaultStack();
      case FAILSAFE -> Items.TNT.getDefaultStack();
    };
  }

  private static Formatting titleFormat(final HeatBand band) {
    return switch (band) {
      case QUIET -> Formatting.GREEN;
      case STIRRING -> Formatting.YELLOW;
      case ALARM -> Formatting.RED;
      case FAILSAFE -> Formatting.DARK_RED;
    };
  }

  private static Text crewRow(final CrewMate mate) {
    return Text.literal(mate.name() + " ")
        .append(
            Text.translatable("heistcraft.hud.crew." + mate.state().key())
                .formatted(crewFormat(mate.state())));
  }

  private static Formatting crewFormat(final CrewState state) {
    return switch (state) {
      case FINE -> Formatting.GREEN;
      case DOWNED -> Formatting.RED;
      case OUT -> Formatting.GRAY;
    };
  }

  private static Text quietLine(final QuietRun quietRun) {
    return switch (quietRun) {
      case GONE -> Text.empty();
      case ON -> quietLine(quietRun, Formatting.GRAY);
      case SLIPPING -> quietLine(quietRun, Formatting.GOLD);
      case BANKED -> quietLine(quietRun, Formatting.AQUA);
      case LOCKERS_OPEN -> quietLine(quietRun, Formatting.YELLOW);
    };
  }

  private static Text quietLine(final QuietRun quietRun, final Formatting color) {
    return Text.translatable("heistcraft.hud.heat.quiet." + quietRun.key()).formatted(color);
  }
}
