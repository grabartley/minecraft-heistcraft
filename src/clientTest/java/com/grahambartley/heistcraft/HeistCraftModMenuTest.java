package com.grahambartley.heistcraft;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HeistCraftModMenuTest {

  @Test
  @DisplayName("Mod Menu is offered a settings screen, so it shows a configure button")
  void offersASettingsScreen() {
    assertNotNull(new HeistCraftModMenu().getModConfigScreenFactory());
  }
}
