package com.grahambartley.moredoors.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.moredoors.config.MoreDoorsConfig;

final class OptionWrites {

  private OptionWrites() {}

  @SuppressWarnings("unchecked")
  static void assertWrites(
      final ConfigOption<MoreDoorsConfig> option, final MoreDoorsConfig from, final String value) {
    final ConfigChange.Accepted<MoreDoorsConfig> accepted =
        assertInstanceOf(ConfigChange.Accepted.class, option.propose(from, value));

    assertEquals(value, option.displayValue(accepted.value()));
  }
}
