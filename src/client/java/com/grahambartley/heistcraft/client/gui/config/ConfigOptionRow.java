package com.grahambartley.heistcraft.client.gui.config;

import com.grahambartley.heistcraft.config.option.ConfigOption;
import com.grahambartley.heistcraft.config.option.OptionLabels;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

final class ConfigOptionRow extends ConfigOptionListWidget.OptionEntry {

  private final TextRenderer textRenderer;
  private final Text label;
  private final Text description;
  private final ClickableWidget control;
  private final BooleanSupplier rejected;

  ConfigOptionRow(
      final TextRenderer textRenderer,
      final ConfigOption<?> option,
      final ClickableWidget control,
      final BooleanSupplier rejected) {
    this.textRenderer = textRenderer;
    this.label = OptionLabels.option(option);
    this.description = OptionLabels.optionDescription(option);
    this.control = control;
    this.rejected = rejected;
    control.setTooltip(Tooltip.of(description));
  }

  @Override
  public void render(
      final DrawContext context,
      final int index,
      final int y,
      final int x,
      final int entryWidth,
      final int entryHeight,
      final int mouseX,
      final int mouseY,
      final boolean hovered,
      final float tickDelta) {
    final OptionRowLayout layout = OptionRowLayout.of(x, y, entryWidth, control.getWidth());
    context.drawText(
        textRenderer,
        ConfigRowText.trimmed(textRenderer, label, layout.labelWidth()),
        layout.textX(),
        layout.labelY(),
        rejected.getAsBoolean() ? ConfigRowText.PROBLEM_COLOUR : ConfigRowText.LABEL_COLOUR,
        true);
    final List<OrderedText> lines =
        ConfigRowText.wrapped(
            textRenderer,
            description,
            layout.descriptionWidth(),
            OptionRowLayout.MAX_DESCRIPTION_LINES);
    for (int line = 0; line < lines.size(); line++) {
      context.drawText(
          textRenderer,
          lines.get(line),
          layout.textX(),
          layout.descriptionLineY(line),
          ConfigRowText.DESCRIPTION_COLOUR,
          true);
    }
    control.setPosition(layout.controlX(), layout.controlY());
    control.render(context, mouseX, mouseY, tickDelta);
  }

  @Override
  public List<? extends Element> children() {
    return List.of(control);
  }

  @Override
  public List<? extends Selectable> selectableChildren() {
    return List.of(control);
  }
}
