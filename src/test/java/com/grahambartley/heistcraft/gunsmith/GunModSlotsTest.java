package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.gunsmith.menu.GunsmithLayout;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GunModSlotsTest {

  @Test
  @DisplayName("the seven slots of the PRD, each with a place on the Modify tab")
  void allSlots() {
    assertEquals(
        List.of("muzzle", "optic", "underbarrel", "magazine", "barrel", "stock", "finish"),
        GunModSlots.ALL);
    assertEquals(Set.copyOf(GunModSlots.ALL), GunsmithLayout.MOD_SLOTS.keySet());
  }
}
