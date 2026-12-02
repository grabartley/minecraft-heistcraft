package com.grahambartley.heistcraft.client.gui.config;

import com.grahambartley.heistcraft.config.option.ConfigOption;
import com.grahambartley.heistcraft.config.option.ConfigSection;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.ElementListWidget;

public final class ConfigOptionListWidget
    extends ElementListWidget<ConfigOptionListWidget.OptionEntry> {

  public ConfigOptionListWidget(
      final MinecraftClient client, final int width, final int height, final int y) {
    super(client, width, height, y, OptionRowLayout.ROW_HEIGHT);
  }

  @Override
  public int getRowWidth() {
    return OptionRowLayout.rowWidth(getWidth());
  }

  public <S> void addSection(
      final ConfigSection<S> section, final ConfigDraft<S> draft, final boolean editable) {
    addEntry(new ConfigSectionRow(client.textRenderer, section));
    for (final ConfigOption<S> option : section.options()) {
      final ClickableWidget widget =
          OptionWidgets.create(
              option,
              draft,
              OptionRowLayout.CONTROL_WIDTH,
              OptionRowLayout.CONTROL_HEIGHT,
              client.textRenderer,
              editable);
      addEntry(
          new ConfigOptionRow(
              client.textRenderer, option, widget, () -> draft.problemWith(option).isPresent()));
    }
  }

  public abstract static class OptionEntry extends ElementListWidget.Entry<OptionEntry> {}
}
