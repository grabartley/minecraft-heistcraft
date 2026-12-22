package com.grahambartley.heistcraft.config.option;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.text.Text;

public record ChoiceOption<S>(
    String id,
    OptionTexts texts,
    List<String> choices,
    Function<S, String> reader,
    BiFunction<S, String, S> writer)
    implements ConfigOption<S> {

  public static final String NOT_A_CHOICE_KEY = "heistcraft.config.not_a_choice";

  public ChoiceOption {
    OptionIds.require(id);
    choices = List.copyOf(choices);
    if (choices.isEmpty()) {
      throw new IllegalArgumentException("Option " + id + " has nothing to choose from");
    }
  }

  public ChoiceOption(
      final String id,
      final List<String> choices,
      final Function<S, String> reader,
      final BiFunction<S, String, S> writer) {
    this(id, OptionTexts.of(id), choices, reader, writer);
  }

  public String read(final S subject) {
    return reader.apply(subject);
  }

  @Override
  public String displayValue(final S subject) {
    return read(subject);
  }

  @Override
  public ConfigChange<S> propose(final S subject, final String value) {
    if (choices.contains(value)) {
      return ConfigChange.accepted(writer.apply(subject, value));
    }
    return ConfigChange.rejected(
        Text.translatable(NOT_A_CHOICE_KEY, OptionLabels.option(this), String.join(", ", choices)));
  }
}
