package com.grahambartley.heistcraft.vault.kit.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CaltropsFieldTest {

  private static final Vec3d GROUND = new Vec3d(10.5, 64.0, -3.5);

  @Test
  @DisplayName("caltrops cover 3 by 3 blocks around where they land")
  void threeByThree() {
    final Box field = CaltropsField.around(GROUND);
    assertEquals(3.0, field.getLengthX());
    assertEquals(3.0, field.getLengthZ());
  }

  @ParameterizedTest
  @CsvSource({"0.0,0.0,true", "1.4,-1.4,true", "1.6,0.0,false", "0.0,-1.6,false"})
  @DisplayName("only feet inside the 3 by 3 field step on them")
  void inside(final double dx, final double dz, final boolean stepped) {
    assertEquals(
        stepped,
        CaltropsField.steppedOn(CaltropsField.around(GROUND), GROUND.add(dx, 0.0, dz), true));
  }

  @Test
  @DisplayName("a creature in the air or a block above does not step on them")
  void airborne() {
    final Box field = CaltropsField.around(GROUND);
    assertFalse(CaltropsField.steppedOn(field, GROUND, false));
    assertFalse(CaltropsField.steppedOn(field, GROUND.add(0.0, 1.0, 0.0), true));
  }

  @Test
  @DisplayName("they last 60 seconds and give Slowness II for 3 seconds, as KIT-7 says")
  void timings() {
    assertEquals(1200, CaltropsField.LIFETIME_TICKS);
    assertEquals(60, CaltropsField.SLOWNESS_TICKS);
    assertEquals(1, CaltropsField.SLOWNESS_AMPLIFIER);
    assertTrue(CaltropsField.steppedOn(CaltropsField.around(GROUND), GROUND, true));
  }
}
