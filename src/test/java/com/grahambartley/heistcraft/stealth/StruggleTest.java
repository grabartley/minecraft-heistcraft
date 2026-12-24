package com.grahambartley.heistcraft.stealth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.Hand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StruggleTest {

  @Test
  @DisplayName("the wire finishes on the 40th tick it is held, not before")
  void fortyTicks() {
    final Struggle struggle = new Struggle(null, null, Hand.MAIN_HAND);
    for (int tick = 1; tick < 40; tick++) {
      assertFalse(struggle.finishes(), "tick " + tick);
    }
    assertTrue(struggle.finishes());
  }
}
