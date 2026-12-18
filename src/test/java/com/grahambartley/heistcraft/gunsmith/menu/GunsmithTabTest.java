package com.grahambartley.heistcraft.gunsmith.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class GunsmithTabTest {

  @Test
  @DisplayName("the tabs run Assemble, Load, Modify, as the PRD orders them")
  void order() {
    assertEquals(
        java.util.List.of(GunsmithTab.ASSEMBLE, GunsmithTab.LOAD, GunsmithTab.MODIFY),
        java.util.List.of(GunsmithTab.values()));
  }

  @ParameterizedTest
  @EnumSource(GunsmithTab.class)
  @DisplayName("each tab reads back from its index and has its own name key")
  void byIndex(final GunsmithTab tab) {
    assertEquals(tab, GunsmithTab.byIndex(tab.ordinal()));
    assertEquals("container.heistcraft.gunsmith_bench." + tab.id(), tab.translationKey());
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, 3, 50})
  @DisplayName("an unknown index falls back to Assemble")
  void unknown(final int index) {
    assertEquals(GunsmithTab.ASSEMBLE, GunsmithTab.byIndex(index));
  }
}
