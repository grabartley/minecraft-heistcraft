package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.SwitchConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SwitchOptionsTest {

  private static final HeistCraftConfig CUSTOM =
      HeistCraftConfig.DEFAULT.withSwitches(new SwitchConfig(false, 40, false, false));

  private static ConfigOption<HeistCraftConfig> option(final String id) {
    return SwitchOptions.section().option(id).orElseThrow();
  }

  @ParameterizedTest
  @CsvSource({
    "switches.keyholesEnabled,false",
    "switches.keyholePulseTicks,40",
    "switches.keyholeLatchEnabled,false",
    "switches.keyholePickingEnabled,false"
  })
  @DisplayName("each option reads its own value out of the config")
  void readsItsOwnValue(final String id, final String value) {
    assertEquals(value, option(id).displayValue(CUSTOM));
  }

  @ParameterizedTest
  @CsvSource({
    "switches.keyholesEnabled,true",
    "switches.keyholePulseTicks,100",
    "switches.keyholeLatchEnabled,true",
    "switches.keyholePickingEnabled,true"
  })
  @DisplayName("each option writes its own value")
  void writesItsOwnValue(final String id, final String value) {
    OptionWrites.assertWrites(option(id), CUSTOM, value);
  }

  @ParameterizedTest
  @CsvSource({"switches.keyholePulseTicks,19", "switches.keyholePulseTicks,1201"})
  @DisplayName("a value outside the range is refused")
  void refusesOutOfRange(final String id, final String value) {
    assertInstanceOf(ConfigChange.Rejected.class, option(id).propose(CUSTOM, value));
  }
}
