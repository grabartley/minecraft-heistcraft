package com.grahambartley.moredoors.config.option;

import net.minecraft.text.Text;

public sealed interface ConfigChange<S> {

  static <S> ConfigChange<S> accepted(final S value) {
    return new Accepted<>(value);
  }

  static <S> ConfigChange<S> rejected(final Text reason) {
    return new Rejected<>(reason);
  }

  record Accepted<S>(S value) implements ConfigChange<S> {}

  record Rejected<S>(Text reason) implements ConfigChange<S> {}
}
