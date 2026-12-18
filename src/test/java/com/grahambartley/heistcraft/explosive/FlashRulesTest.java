package com.grahambartley.heistcraft.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FlashRulesTest {

  private static final Vec3d EYES = new Vec3d(0, 65, 0);
  private static final Vec3d NORTH = new Vec3d(0, 0, -1);

  @Test
  @DisplayName("a flash blinds for four seconds within eight blocks")
  void constants() {
    assertEquals(80, FlashRules.BLIND_TICKS);
    assertEquals(8.0, FlashRules.RADIUS);
  }

  @Test
  @DisplayName("a burst straight ahead is faced")
  void straightAhead() {
    assertTrue(FlashRules.faces(NORTH, EYES, EYES.add(0, 0, -5)));
  }

  @Test
  @DisplayName("a burst within sixty degrees of the look is faced and one past it is not")
  void coneEdge() {
    final double inside = Math.toRadians(59);
    final double outside = Math.toRadians(61);
    assertTrue(
        FlashRules.faces(NORTH, EYES, EYES.add(Math.sin(inside) * 5, 0, -Math.cos(inside) * 5)));
    assertFalse(
        FlashRules.faces(NORTH, EYES, EYES.add(Math.sin(outside) * 5, 0, -Math.cos(outside) * 5)));
  }

  @Test
  @DisplayName("a burst behind is not faced")
  void behind() {
    assertFalse(FlashRules.faces(NORTH, EYES, EYES.add(0, 0, 5)));
  }

  @Test
  @DisplayName("the look need not be a unit vector")
  void lookLengthDoesNotMatter() {
    assertTrue(FlashRules.faces(NORTH.multiply(7), EYES, EYES.add(0, 0, -5)));
  }

  @Test
  @DisplayName("a burst in the eyes is always faced")
  void inTheEyes() {
    assertTrue(FlashRules.faces(NORTH, EYES, EYES));
  }

  @Test
  @DisplayName("a burst reaches up to eight blocks and no further")
  void reach() {
    assertTrue(FlashRules.reaches(EYES, EYES.add(8, 0, 0)));
    assertFalse(FlashRules.reaches(EYES, EYES.add(8.01, 0, 0)));
    assertFalse(FlashRules.reaches(EYES, EYES.add(6, 6, 0)));
  }
}
