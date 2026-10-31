package com.grahambartley.moredoors.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.moredoors.lock.LockMetal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LockpickingScreenDataTest {

  @Test
  @DisplayName("the screen is told the metal it draws and nothing about the solution")
  void carriesOnlyTheMetal() {
    assertEquals(LockMetal.IRON, new LockpickingScreenData(LockMetal.IRON).metal());
  }

  @Test
  @DisplayName("a screen without a metal is refused")
  void refusesAScreenWithoutAMetal() {
    assertThrows(IllegalArgumentException.class, () -> new LockpickingScreenData(null));
  }
}
