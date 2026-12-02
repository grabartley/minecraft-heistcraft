package com.grahambartley.heistcraft.config.option;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.text.Text;

public sealed interface ConfigChange<S> {

  static <S> ConfigChange<S> accepted(final S value) {
    return new Accepted<>(value);
  }

  static <S> ConfigChange<S> rejected(final Text reason) {
    return new Rejected<>(reason);
  }

  static <S> ConfigChange<S> unless(
      final Optional<String> violationKey, final Supplier<S> accepted) {
    return violationKey
        .<ConfigChange<S>>map(key -> rejected(Text.translatable(key)))
        .orElseGet(() -> accepted(accepted.get()));
  }

  record Accepted<S>(S value) implements ConfigChange<S> {}

  record Rejected<S>(Text reason) implements ConfigChange<S> {}
}
