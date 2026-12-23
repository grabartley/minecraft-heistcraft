package com.grahambartley.heistcraft.client.gui.plan;

import com.grahambartley.heistcraft.client.gui.blueprint.BlueprintScreen;
import com.grahambartley.heistcraft.plan.PlanText;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

final class GearToggle extends PressableWidget {

  static final int SIZE = 18;
  private static final int CHOSEN_FILL = 0x599ECFFF;
  private static final int CARRIED = 0xFF7CFC7C;
  private static final int MISSING = 0xFFFF8A80;
  private static final int MARK = 4;

  private final ItemStack icon;
  private final BooleanSupplier chosen;
  private final BooleanSupplier carried;
  private final Runnable press;

  GearToggle(
      final int x,
      final int y,
      final Item item,
      final BooleanSupplier chosen,
      final BooleanSupplier carried,
      final Runnable press) {
    super(x, y, SIZE, SIZE, item.getName());
    icon = item.getDefaultStack();
    this.chosen = chosen;
    this.carried = carried;
    this.press = press;
  }

  @Override
  public void onPress() {
    press.run();
  }

  @Override
  protected void renderWidget(
      final DrawContext context, final int mouseX, final int mouseY, final float delta) {
    final boolean on = chosen.getAsBoolean();
    if (on) {
      context.fill(getX(), getY(), getRight(), getBottom(), CHOSEN_FILL);
    }
    if (on || active && isSelected()) {
      context.drawBorder(
          getX(),
          getY(),
          width,
          height,
          isSelected() ? BlueprintScreen.CHALK : BlueprintScreen.LINE);
    }
    context.drawItem(icon, getX() + 1, getY() + 1);
    if (on) {
      final int right = getRight() - 1;
      final int bottom = getBottom() - 1;
      context.getMatrices().push();
      context.getMatrices().translate(0, 0, 200);
      context.fill(
          right - MARK, bottom - MARK, right, bottom, carried.getAsBoolean() ? CARRIED : MISSING);
      context.getMatrices().pop();
    }
  }

  List<Text> lines() {
    return List.of(getMessage(), state());
  }

  private Text state() {
    if (!chosen.getAsBoolean()) {
      return PlanText.of("screen.gear.off");
    }
    return PlanText.of(carried.getAsBoolean() ? "screen.gear.carried" : "screen.gear.missing");
  }

  @Override
  protected MutableText getNarrationMessage() {
    return getNarrationMessage(ScreenTexts.joinSentences(getMessage(), state()));
  }

  @Override
  protected void appendClickableNarrations(final NarrationMessageBuilder builder) {
    appendDefaultNarrations(builder);
  }
}
