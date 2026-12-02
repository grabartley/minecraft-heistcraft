package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CamouflageOptionsTest {

  @ParameterizedTest
  @ValueSource(
      strings = {
        "camouflage.camouflageHidesLock",
        "camouflage.camouflagePickByHand",
        "camouflage.camouflageCopiesTinted"
      })
  @DisplayName("each option writes and reads its own value")
  @SuppressWarnings("unchecked")
  void writesAndReads(final String id) {
    final ConfigOption<HeistCraftConfig> option =
        CamouflageOptions.section().option(id).orElseThrow();

    final ConfigChange<HeistCraftConfig> change = option.propose(HeistCraftConfig.DEFAULT, "false");

    assertEquals(
        "false",
        option.displayValue(
            ((ConfigChange.Accepted<HeistCraftConfig>)
                    assertInstanceOf(ConfigChange.Accepted.class, change))
                .value()));
  }
}
