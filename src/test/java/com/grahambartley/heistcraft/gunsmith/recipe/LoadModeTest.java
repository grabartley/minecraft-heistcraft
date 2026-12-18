package com.grahambartley.heistcraft.gunsmith.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class LoadModeTest {

  @Test
  @DisplayName("toggling swaps pistol and rifle")
  void toggles() {
    assertEquals(LoadMode.RIFLE, LoadMode.PISTOL.toggled());
    assertEquals(LoadMode.PISTOL, LoadMode.RIFLE.toggled());
  }

  @ParameterizedTest
  @EnumSource(LoadMode.class)
  @DisplayName("each mode reads back from its index")
  void byIndexRoundTrips(final LoadMode mode) {
    assertEquals(mode, LoadMode.byIndex(mode.ordinal()));
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, 2, 99})
  @DisplayName("an unknown index falls back to pistol")
  void unknownIndex(final int index) {
    assertEquals(LoadMode.PISTOL, LoadMode.byIndex(index));
  }

  @Test
  @DisplayName("names match the JSON spelling")
  void names() {
    assertEquals("pistol", LoadMode.PISTOL.asString());
    assertEquals("rifle", LoadMode.RIFLE.asString());
  }
}
