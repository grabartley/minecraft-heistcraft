package com.grahambartley.moredoors.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.moredoors.config.AdvancementConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class AdvancementOptionsTest {

  private static final MoreDoorsConfig CUSTOM =
      MoreDoorsConfig.DEFAULT.withAdvancements(new AdvancementConfig(7, 13));

  private static ConfigOption<MoreDoorsConfig> option(final String id) {
    return AdvancementOptions.section().option(id).orElseThrow();
  }

  @ParameterizedTest
  @CsvSource({"advancements.advancementGoalXp,7", "advancements.advancementChallengeXp,13"})
  @DisplayName("each option reads its own amount out of the config")
  void readsItsOwnValue(final String id, final String value) {
    assertEquals(value, option(id).displayValue(CUSTOM));
  }

  @ParameterizedTest
  @CsvSource({
    "advancements.advancementGoalXp,0",
    "advancements.advancementGoalXp,1000",
    "advancements.advancementChallengeXp,0",
    "advancements.advancementChallengeXp,1000"
  })
  @DisplayName("each option writes its own amount, including 0")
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
  @ValueSource(strings = {"-1", "1001", "lots"})
  @DisplayName("an amount outside the range is refused")
  void refusesOutOfRange(final String value) {
    assertInstanceOf(
        ConfigChange.Rejected.class, option(AdvancementOptions.GOAL_XP).propose(CUSTOM, value));
  }
}
