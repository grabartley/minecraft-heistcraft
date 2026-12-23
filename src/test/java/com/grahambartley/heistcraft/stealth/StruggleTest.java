package com.grahambartley.heistcraft.stealth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StruggleTest {

  private static final Box ATTACKER = new Box(0.0, 64.0, 0.0, 0.6, 65.8, 0.6);

  @Test
  @DisplayName("the wire finishes on the 40th tick it is held, not before")
  void fortyTicks() {
    final Struggle struggle = new Struggle(null, null, Hand.MAIN_HAND);
    for (int tick = 1; tick < 40; tick++) {
      assertFalse(struggle.finishes(), "tick " + tick);
    }
    assertTrue(struggle.finishes());
  }

  @ParameterizedTest(name = "moved by ({0}, {1}, {2}) the gap is {3}")
  @CsvSource({
    "0, 0, 0, 0",
    "0.6, 0, 0, 0",
    "2.6, 0, 0, 2",
    "-2.6, 0, 0, 2",
    "0, 0, 1.6, 1",
    "0, 3.8, 0, 2",
    "3.6, 0, 4.6, 5",
    "0.3, 0.5, 0.3, 0"
  })
  @DisplayName("reach is measured between the two bodies, not their middles")
  void gap(final double x, final double y, final double z, final double gap) {
    final Box victim = ATTACKER.offset(x, y, z);
    assertEquals(gap, Struggle.gap(ATTACKER, victim), 1.0e-9);
    assertEquals(gap, Struggle.gap(victim, ATTACKER), 1.0e-9);
  }
}
