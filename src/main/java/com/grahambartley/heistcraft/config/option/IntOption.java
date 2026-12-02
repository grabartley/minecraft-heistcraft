package com.grahambartley.heistcraft.config.option;

import java.util.function.BiFunction;
import java.util.function.ToIntFunction;
import net.minecraft.text.Text;

public record IntOption<S>(
    String id,
    int min,
    int max,
    ToIntFunction<S> reader,
    BiFunction<S, Integer, ConfigChange<S>> writer)
    implements ConfigOption<S> {

  public static final int UNBOUNDED = Integer.MAX_VALUE;
  public static final String NOT_A_NUMBER_KEY = "heistcraft.config.not_a_number";
  public static final String AT_LEAST_KEY = "heistcraft.config.at_least";
  public static final String BETWEEN_KEY = "heistcraft.config.between";

  public IntOption {
    OptionIds.require(id);
    if (min > max) {
      throw new IllegalArgumentException("Option " + id + " has min " + min + " above max " + max);
    }
  }

  public int read(final S subject) {
    return reader.applyAsInt(subject);
  }

  public boolean isUnbounded() {
    return max == UNBOUNDED;
  }

  public boolean accepts(final int value) {
    return value >= min && value <= max;
  }

  public ConfigChange<S> write(final S subject, final int value) {
    if (!accepts(value)) {
      return ConfigChange.rejected(
          isUnbounded()
              ? Text.translatable(AT_LEAST_KEY, OptionLabels.option(this), min)
              : Text.translatable(BETWEEN_KEY, OptionLabels.option(this), min, max));
    }
    return writer.apply(subject, value);
  }

  @Override
  public String displayValue(final S subject) {
    return Integer.toString(read(subject));
  }

  @Override
  public ConfigChange<S> propose(final S subject, final String value) {
    try {
      return write(subject, Integer.parseInt(value.strip()));
    } catch (final NumberFormatException ex) {
      return ConfigChange.rejected(Text.translatable(NOT_A_NUMBER_KEY, OptionLabels.option(this)));
    }
  }
}
