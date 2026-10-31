package com.grahambartley.moredoors.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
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
    final ConfigOption<MoreDoorsConfig> option =
        CamouflageOptions.section().option(id).orElseThrow();

    final ConfigChange<MoreDoorsConfig> change = option.propose(MoreDoorsConfig.DEFAULT, "false");

    assertEquals(
        "false",
        option.displayValue(
            ((ConfigChange.Accepted<MoreDoorsConfig>)
                    assertInstanceOf(ConfigChange.Accepted.class, change))
                .value()));
  }
}
