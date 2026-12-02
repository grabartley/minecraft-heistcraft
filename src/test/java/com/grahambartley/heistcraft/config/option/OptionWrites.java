package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.heistcraft.config.HeistCraftConfig;

final class OptionWrites {

  private OptionWrites() {}

  @SuppressWarnings("unchecked")
  static void assertWrites(
      final ConfigOption<HeistCraftConfig> option,
      final HeistCraftConfig from,
      final String value) {
    final ConfigChange.Accepted<HeistCraftConfig> accepted =
        assertInstanceOf(ConfigChange.Accepted.class, option.propose(from, value));

    assertEquals(value, option.displayValue(accepted.value()));
  }
}
