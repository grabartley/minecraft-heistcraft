package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WantedConfigTest {

  @ParameterizedTest
  @CsvSource({"true,true,true", "true,false,false", "false,true,false", "false,false,false"})
  @DisplayName("bounty parties are sent only while both switches are on")
  void partiesNeedBothSwitches(final boolean wanted, final boolean parties, final boolean sent) {
    assertEquals(sent, new WantedConfig(wanted, parties, 2, 20).sendsBountyParties());
  }
}
