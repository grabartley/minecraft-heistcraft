package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.heistcraft.config.GateLeverConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GateLeverOptionsTest {

  private static final HeistCraftConfig CUSTOM =
      HeistCraftConfig.DEFAULT.withGateLevers(new GateLeverConfig(false, 24));

  private static ConfigOption<HeistCraftConfig> option(final String id) {
    return GateLeverOptions.section().option(id).orElseThrow();
  }

  @ParameterizedTest
  @CsvSource({"gateLevers.gateLeversEnabled,false", "gateLevers.gateLeverRange,24"})
  @DisplayName("each option reads its own value out of the config")
  void readsItsOwnValue(final String id, final String value) {
    assertEquals(value, option(id).displayValue(CUSTOM));
  }

  @ParameterizedTest
  @CsvSource({"gateLevers.gateLeversEnabled,true", "gateLevers.gateLeverRange,16"})
  @DisplayName("each option writes its own value")
  void writesItsOwnValue(final String id, final String value) {
    OptionWrites.assertWrites(option(id), CUSTOM, value);
  }

  @ParameterizedTest
  @CsvSource({"gateLevers.gateLeverRange,0", "gateLevers.gateLeverRange,65"})
  @DisplayName("a value outside the range is refused")
  void refusesOutOfRange(final String id, final String value) {
    assertInstanceOf(ConfigChange.Rejected.class, option(id).propose(CUSTOM, value));
  }
}
