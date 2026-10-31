package com.grahambartley.moredoors.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.moredoors.config.HatchConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HatchOptionsTest {

  private static final ConfigOption<MoreDoorsConfig> OPTION =
      HatchOptions.section().option(HatchOptions.TRAPDOOR_LOCKS_ENABLED).orElseThrow();

  @Test
  @DisplayName("the option reads its value out of the config")
  void readsItsValue() {
    assertEquals(
        "false", OPTION.displayValue(MoreDoorsConfig.DEFAULT.withHatches(new HatchConfig(false))));
  }

  @ParameterizedTest
  @ValueSource(strings = {"true", "false"})
  @DisplayName("the option writes its value")
  @SuppressWarnings("unchecked")
  void writesItsValue(final String value) {
    final ConfigChange<MoreDoorsConfig> change = OPTION.propose(MoreDoorsConfig.DEFAULT, value);

    assertEquals(
        value,
        OPTION.displayValue(
            ((ConfigChange.Accepted<MoreDoorsConfig>)
                    assertInstanceOf(ConfigChange.Accepted.class, change))
                .value()));
  }
}
