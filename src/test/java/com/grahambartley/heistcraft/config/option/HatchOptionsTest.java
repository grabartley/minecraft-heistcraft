package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.heistcraft.config.HatchConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HatchOptionsTest {

  private static final ConfigOption<HeistCraftConfig> OPTION =
      HatchOptions.section().option(HatchOptions.TRAPDOOR_LOCKS_ENABLED).orElseThrow();

  @Test
  @DisplayName("the option reads its value out of the config")
  void readsItsValue() {
    assertEquals(
        "false",
        OPTION.displayValue(
            HeistCraftConfig.DEFAULT.withHatches(
                HatchConfig.DEFAULT.withTrapdoorLocksEnabled(false))));
  }

  @ParameterizedTest
  @ValueSource(strings = {"true", "false"})
  @DisplayName("the option writes its value")
  @SuppressWarnings("unchecked")
  void writesItsValue(final String value) {
    final ConfigChange<HeistCraftConfig> change = OPTION.propose(HeistCraftConfig.DEFAULT, value);

    assertEquals(
        value,
        OPTION.displayValue(
            ((ConfigChange.Accepted<HeistCraftConfig>)
                    assertInstanceOf(ConfigChange.Accepted.class, change))
                .value()));
  }

  @Test
  @DisplayName("the size bounds cannot cross")
  void refusesCrossedBounds() {
    assertInstanceOf(
        ConfigChange.Rejected.class,
        HatchOptions.section()
            .option(HatchOptions.MIN_HATCH_SIZE)
            .orElseThrow()
            .propose(HeistCraftConfig.DEFAULT, "6"));
    assertInstanceOf(
        ConfigChange.Rejected.class,
        HatchOptions.section()
            .option(HatchOptions.MAX_HATCH_SIZE)
            .orElseThrow()
            .propose(HeistCraftConfig.DEFAULT.withHatches(new HatchConfig(3, 5, true, true)), "2"));
  }
}
