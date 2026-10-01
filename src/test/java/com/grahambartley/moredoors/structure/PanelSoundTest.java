package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PanelSoundTest {

  @ParameterizedTest
  @CsvSource({"TRAVEL, true", "STOWED, true", "SHUT, false"})
  @DisplayName("only landing shut is heard from the floor")
  void onlyLandingIsHeardFromTheFloor(final PanelSound sound, final boolean fromTheTop) {
    assertEquals(fromTheTop, sound.heardFromTheTop());
  }
}
