package com.grahambartley.moredoors.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.SwitchConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SwitchOptionsTest {

  private static final MoreDoorsConfig CUSTOM =
      MoreDoorsConfig.DEFAULT.withSwitches(new SwitchConfig(false, 40, false, false));

  private static ConfigOption<MoreDoorsConfig> option(final String id) {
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
  @SuppressWarnings("unchecked")
  void writesItsOwnValue(final String id, final String value) {
    final ConfigChange<MoreDoorsConfig> change = option(id).propose(CUSTOM, value);

    assertEquals(
        value,
        option(id)
            .displayValue(
                ((ConfigChange.Accepted<MoreDoorsConfig>)
                        assertInstanceOf(ConfigChange.Accepted.class, change))
                    .value()));
  }

  @ParameterizedTest
  @CsvSource({"switches.keyholePulseTicks,19", "switches.keyholePulseTicks,1201"})
  @DisplayName("a value outside the range is refused")
  void refusesOutOfRange(final String id, final String value) {
    assertInstanceOf(ConfigChange.Rejected.class, option(id).propose(CUSTOM, value));
  }
}
