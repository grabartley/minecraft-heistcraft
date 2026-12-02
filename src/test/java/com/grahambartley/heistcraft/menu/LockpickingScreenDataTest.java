package com.grahambartley.heistcraft.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.lock.LockMetal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LockpickingScreenDataTest {

  @Test
  @DisplayName("the screen is told the metal it draws and the strain its bar starts at")
  void carriesTheMetalAndStartingStrain() {
    final LockpickingScreenData data = new LockpickingScreenData(LockMetal.IRON, 0.25f);

    assertEquals(LockMetal.IRON, data.metal());
    assertEquals(0.25f, data.strain());
  }

  @ParameterizedTest
  @CsvSource({"-0.5,0.0", "1.5,1.0", "0.5,0.5"})
  @DisplayName("a starting strain is kept inside what the bar can show")
  void clampsTheStartingStrain(final float given, final float kept) {
    assertEquals(kept, new LockpickingScreenData(LockMetal.IRON, given).strain());
  }

  @Test
  @DisplayName("a screen without a metal is refused")
  void refusesAScreenWithoutAMetal() {
    assertThrows(IllegalArgumentException.class, () -> new LockpickingScreenData(null, 0.0f));
  }
}
