package com.grahambartley.heistcraft.config.option;

import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.text.Text;

public record BooleanOption<S>(String id, Predicate<S> reader, BiFunction<S, Boolean, S> writer)
    implements ConfigOption<S> {

  public static final String NOT_A_FLAG_KEY = "heistcraft.config.not_a_flag";

  public BooleanOption {
    OptionIds.require(id);
  }

  public boolean read(final S subject) {
    return reader.test(subject);
  }

  public S write(final S subject, final boolean value) {
    return writer.apply(subject, value);
  }

  @Override
  public String displayValue(final S subject) {
    return Boolean.toString(read(subject));
  }

  @Override
  public ConfigChange<S> propose(final S subject, final String value) {
    if (Boolean.toString(true).equals(value) || Boolean.toString(false).equals(value)) {
      return ConfigChange.accepted(write(subject, Boolean.parseBoolean(value)));
    }
    return ConfigChange.rejected(Text.translatable(NOT_A_FLAG_KEY, OptionLabels.option(this)));
  }
}
