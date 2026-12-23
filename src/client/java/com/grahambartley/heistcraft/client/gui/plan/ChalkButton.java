package com.grahambartley.heistcraft.client.gui.plan;

import com.grahambartley.heistcraft.client.gui.blueprint.BlueprintScreen;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.MutableText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Language;

final class ChalkButton extends PressableWidget {

  static final int HEIGHT = 14;
  private static final int PAD = 3;
  private static final int PRESSED_FILL = 0x599ECFFF;
  private static final int HOVER_FILL = 0x339ECFFF;

  private final Text label;
  private final Supplier<Text> value;
  private final BooleanSupplier chosen;
  private final IntConsumer turn;
  private final boolean turns;

  private ChalkButton(
      final int x,
      final int y,
      final int width,
      final Text label,
      final Supplier<Text> value,
      final BooleanSupplier chosen,
      final IntConsumer turn,
      final boolean turns) {
    super(x, y, width, HEIGHT, value.get());
    this.label = label;
    this.value = value;
    this.chosen = chosen;
    this.turn = turn;
    this.turns = turns;
  }

  static ChalkButton choice(
      final int x,
      final int y,
      final int width,
      final Text name,
      final BooleanSupplier chosen,
      final Runnable press) {
    return new ChalkButton(
        x, y, width, Text.empty(), () -> name, chosen, steps -> press.run(), false);
  }

  static ChalkButton cycle(
      final int x,
      final int y,
      final int width,
      final Text label,
      final Supplier<Text> value,
      final IntConsumer turn) {
    return new ChalkButton(x, y, width, label, value, () -> false, turn, true);
  }

  @Override
  public void onPress() {
    turn.accept(1);
  }

  @Override
  public boolean mouseScrolled(
      final double mouseX, final double mouseY, final double horizontal, final double vertical) {
    if (!turns || !active || vertical == 0) {
      return false;
    }
    turn.accept(vertical > 0 ? -1 : 1);
    return true;
  }

  @Override
  protected void renderWidget(
      final DrawContext context, final int mouseX, final int mouseY, final float delta) {
    final boolean lit = active && isSelected();
    final boolean on = chosen.getAsBoolean();
    if (on || lit) {
      context.fill(getX(), getY(), getRight(), getBottom(), on ? PRESSED_FILL : HOVER_FILL);
    }
    context.drawBorder(
        getX(),
        getY(),
        width,
        height,
        lit || on
            ? BlueprintScreen.CHALK
            : active ? BlueprintScreen.LINE : BlueprintScreen.OTHER_LEVEL);
    final TextRenderer font = MinecraftClient.getInstance().textRenderer;
    final Text text = value.get();
    final int room = width - PAD * 2;
    final int drawn = Math.min(room, font.getWidth(text));
    drawTrimmed(
        context,
        font,
        text,
        getX() + (width - drawn) / 2,
        getY() + (height - font.fontHeight) / 2 + 1,
        room,
        lit || on ? BlueprintScreen.CHALK : BlueprintScreen.LINE);
  }

  static void drawTrimmed(
      final DrawContext context,
      final TextRenderer font,
      final Text text,
      final int x,
      final int y,
      final int room,
      final int color) {
    if (font.getWidth(text) <= room) {
      context.drawText(font, text, x, y, color, false);
      return;
    }
    final StringVisitable cut =
        StringVisitable.concat(
            font.trimToWidth(text, room - font.getWidth(ScreenTexts.ELLIPSIS)),
            ScreenTexts.ELLIPSIS);
    context.drawText(font, Language.getInstance().reorder(cut), x, y, color, false);
  }

  Optional<List<Text>> cutText(final TextRenderer font) {
    final Text text = value.get();
    return font.getWidth(text) > width - PAD * 2 ? Optional.of(List.of(text)) : Optional.empty();
  }

  @Override
  protected MutableText getNarrationMessage() {
    final Text text = value.get();
    return getNarrationMessage(
        label.getString().isEmpty() ? text : ScreenTexts.composeGenericOptionText(label, text));
  }

  @Override
  protected void appendClickableNarrations(final NarrationMessageBuilder builder) {
    appendDefaultNarrations(builder);
    if (chosen.getAsBoolean()) {
      builder.put(NarrationPart.POSITION, Text.translatable("heistcraft.plan.screen.chosen"));
    }
  }
}
