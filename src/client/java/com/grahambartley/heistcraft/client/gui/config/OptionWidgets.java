package com.grahambartley.heistcraft.client.gui.config;

import com.grahambartley.heistcraft.config.option.BooleanOption;
import com.grahambartley.heistcraft.config.option.ChoiceOption;
import com.grahambartley.heistcraft.config.option.ConfigOption;
import com.grahambartley.heistcraft.config.option.IntOption;
import com.grahambartley.heistcraft.config.option.OptionLabels;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;

public final class OptionWidgets {

  public static final int LONGEST_NUMBER = Integer.toString(IntOption.UNBOUNDED).length() - 1;

  private OptionWidgets() {}

  public static boolean isNumberText(final String text) {
    return text.chars().allMatch(Character::isDigit);
  }

  public static boolean slides(final IntOption<?> option) {
    return !option.isUnbounded();
  }

  public static <S> ClickableWidget create(
      final ConfigOption<S> option,
      final ConfigDraft<S> draft,
      final int width,
      final int height,
      final TextRenderer textRenderer,
      final boolean editable) {
    final ClickableWidget widget =
        switch (option) {
          case BooleanOption<S> booleanOption -> toggle(booleanOption, draft, width, height);
          case IntOption<S> intOption ->
              slides(intOption)
                  ? intSlider(intOption, draft, width, height)
                  : intField(intOption, draft, width, height, textRenderer);
          case ChoiceOption<S> choiceOption -> cycle(choiceOption, draft, width, height);
        };
    if (widget instanceof TextFieldWidget field) {
      field.setEditable(editable);
    }
    widget.active = editable;
    return widget;
  }

  private static <S> ClickableWidget toggle(
      final BooleanOption<S> option,
      final ConfigDraft<S> draft,
      final int width,
      final int height) {
    return CyclingButtonWidget.onOffBuilder(Boolean.parseBoolean(draft.valueOf(option)))
        .omitKeyText()
        .build(
            0,
            0,
            width,
            height,
            OptionLabels.option(option),
            (button, value) -> draft.set(option, Boolean.toString(value)));
  }

  private static <S> ClickableWidget cycle(
      final ChoiceOption<S> option, final ConfigDraft<S> draft, final int width, final int height) {
    return CyclingButtonWidget.<String>builder(choice -> OptionLabels.choice(option, choice))
        .values(option.choices())
        .initially(draft.valueOf(option))
        .omitKeyText()
        .build(
            0,
            0,
            width,
            height,
            OptionLabels.option(option),
            (button, value) -> draft.set(option, value));
  }

  private static <S> ClickableWidget intSlider(
      final IntOption<S> option, final ConfigDraft<S> draft, final int width, final int height) {
    return new ConfigSliderWidget(
        width,
        height,
        OptionLabels.option(option),
        OptionScale.of(option),
        Integer.parseInt(draft.valueOf(option)),
        value -> Integer.toString((int) Math.round(value)),
        value -> draft.set(option, Integer.toString((int) Math.round(value))));
  }

  private static <S> ClickableWidget intField(
      final IntOption<S> option,
      final ConfigDraft<S> draft,
      final int width,
      final int height,
      final TextRenderer textRenderer) {
    final TextFieldWidget field =
        new TextFieldWidget(textRenderer, 0, 0, width, height, OptionLabels.option(option));
    field.setMaxLength(LONGEST_NUMBER);
    field.setText(draft.valueOf(option));
    field.setTextPredicate(OptionWidgets::isNumberText);
    field.setChangedListener(text -> draft.set(option, text));
    return field;
  }
}
