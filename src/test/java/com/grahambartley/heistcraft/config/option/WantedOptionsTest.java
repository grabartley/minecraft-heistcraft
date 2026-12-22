package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.WantedConfig;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WantedOptionsTest {

  private static final HeistCraftConfig CUSTOM =
      HeistCraftConfig.DEFAULT.withWanted(new WantedConfig(false, false, 9, 45));

  private static ConfigOption<HeistCraftConfig> option(final String id) {
    return WantedOptions.section().option(id).orElseThrow();
  }

  @ParameterizedTest
  @CsvSource({
    "wanted.wantedEnabled,false",
    "wanted.bountyPartiesEnabled,false",
    "wanted.wantedDecayDays,9",
    "wanted.bountyIntervalMinutes,45"
  })
  @DisplayName("each option reads its own value out of the config")
  void readsItsOwnValue(final String id, final String value) {
    assertEquals(value, option(id).displayValue(CUSTOM));
  }

  @ParameterizedTest
  @CsvSource({
    "wanted.wantedEnabled,true",
    "wanted.bountyPartiesEnabled,true",
    "wanted.wantedDecayDays,2",
    "wanted.bountyIntervalMinutes,20"
  })
  @DisplayName("each option defaults to what the settings table says")
  void defaultsAsTheTableSays(final String id, final String value) {
    assertEquals(value, option(id).displayValue(HeistCraftConfig.DEFAULT));
  }

  @ParameterizedTest
  @CsvSource({
    "wanted.wantedEnabled,true",
    "wanted.bountyPartiesEnabled,true",
    "wanted.wantedDecayDays,30",
    "wanted.bountyIntervalMinutes,5"
  })
  @DisplayName("each option writes its own value")
  void writesItsOwnValue(final String id, final String value) {
    OptionWrites.assertWrites(option(id), CUSTOM, value);
  }

  @ParameterizedTest
  @CsvSource({
    "wanted.wantedDecayDays,0",
    "wanted.wantedDecayDays,31",
    "wanted.bountyIntervalMinutes,4",
    "wanted.bountyIntervalMinutes,121"
  })
  @DisplayName("a value outside the range is refused")
  void refusesOutOfRange(final String id, final String value) {
    assertInstanceOf(ConfigChange.Rejected.class, option(id).propose(CUSTOM, value));
  }

  @Test
  @DisplayName("the section is the wanted section and holds its four options in order")
  void sectionIsWanted() {
    assertEquals("wanted", WantedOptions.section().id());
    assertEquals(
        List.of(
            "wanted.wantedEnabled",
            "wanted.bountyPartiesEnabled",
            "wanted.wantedDecayDays",
            "wanted.bountyIntervalMinutes"),
        WantedOptions.options().stream().map(ConfigOption::id).toList());
  }
}
