package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WantedConfigTest {

  @Test
  @DisplayName("wanted levels and bounty parties are on, falling every 2 days and hunting every 20")
  void defaults() {
    assertEquals(new WantedConfig(true, true, 2, 20), WantedConfig.DEFAULT);
  }

  @ParameterizedTest
  @CsvSource({"0,1", "1,1", "14,14", "30,30", "31,30"})
  @DisplayName("the days a level takes to fall are held between 1 and 30")
  void decayDaysAreHeld(final int given, final int kept) {
    assertEquals(kept, WantedConfig.DEFAULT.withWantedDecayDays(given).wantedDecayDays());
  }

  @ParameterizedTest
  @CsvSource({"4,5", "5,5", "60,60", "120,120", "121,120"})
  @DisplayName("the minutes between bounty parties are held between 5 and 120")
  void intervalIsHeld(final int given, final int kept) {
    assertEquals(
        kept, WantedConfig.DEFAULT.withBountyIntervalMinutes(given).bountyIntervalMinutes());
  }

  @ParameterizedTest
  @CsvSource({"true,true,true", "true,false,false", "false,true,false", "false,false,false"})
  @DisplayName("bounty parties are sent only while both switches are on")
  void partiesNeedBothSwitches(final boolean wanted, final boolean parties, final boolean sent) {
    assertEquals(sent, new WantedConfig(wanted, parties, 2, 20).sendsBountyParties());
  }

  @Test
  @DisplayName("each wither changes only its own field")
  void withersKeepTheOtherFields() {
    final WantedConfig custom = new WantedConfig(false, false, 9, 45);

    assertEquals(new WantedConfig(true, false, 9, 45), custom.withWantedEnabled(true));
    assertEquals(new WantedConfig(false, true, 9, 45), custom.withBountyPartiesEnabled(true));
    assertEquals(new WantedConfig(false, false, 3, 45), custom.withWantedDecayDays(3));
    assertEquals(new WantedConfig(false, false, 9, 30), custom.withBountyIntervalMinutes(30));
  }
}
