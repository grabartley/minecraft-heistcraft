package com.grahambartley.heistcraft.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FlashRulesTest {

  private static final Vec3d EYES = new Vec3d(0, 65, 0);
  private static final float SOUTH = 0.0f;
  private static final float NORTH = 180.0f;
  private static final float LEVEL = 0.0f;

  private static Vec3d at(final double yawDegrees, final double pitchDegrees) {
    final double yaw = Math.toRadians(yawDegrees);
    final double pitch = Math.toRadians(pitchDegrees);
    return EYES.add(
        -Math.sin(yaw) * Math.cos(pitch) * 5,
        -Math.sin(pitch) * 5,
        Math.cos(yaw) * Math.cos(pitch) * 5);
  }

  @Test
  @DisplayName("a flash blinds for four seconds within eight blocks, in the sight cone")
  void constants() {
    assertEquals(80, FlashRules.BLIND_TICKS);
    assertEquals(8.0, FlashRules.RADIUS);
    assertEquals(80.0, FlashRules.SIDEWAYS_DEGREES);
    assertEquals(60.0, FlashRules.UP_DOWN_DEGREES);
  }

  @ParameterizedTest(name = "burst at yaw {0} pitch {1} is faced: {2}")
  @CsvSource({
    "0, 0, true",
    "79, 0, true",
    "-79, 0, true",
    "81, 0, false",
    "-81, 0, false",
    "180, 0, false",
    "0, 59, true",
    "0, -59, true",
    "0, 61, false",
    "0, -61, false"
  })
  @DisplayName("the cone is 80 degrees either side and 60 up or down")
  void cone(final double yaw, final double pitch, final boolean faced) {
    assertEquals(faced, FlashRules.faces(SOUTH, LEVEL, EYES, at(yaw, pitch)));
  }

  @Test
  @DisplayName("the cone follows the head across the yaw wrap")
  void wrapsAroundNorth() {
    assertTrue(FlashRules.faces(NORTH, LEVEL, EYES, at(-170, 0)));
    assertTrue(FlashRules.faces(-NORTH, LEVEL, EYES, at(170, 0)));
    assertTrue(FlashRules.faces(NORTH + 720.0f, LEVEL, EYES, at(180, 0)));
    assertFalse(FlashRules.faces(NORTH, LEVEL, EYES, at(0, 0)));
  }

  @Test
  @DisplayName("the cone follows the head looking down")
  void followsPitch() {
    assertTrue(FlashRules.faces(SOUTH, 70.0f, EYES, at(0, 80)));
    assertFalse(FlashRules.faces(SOUTH, -70.0f, EYES, at(0, 0)));
  }

  @Test
  @DisplayName("a burst in the eyes is always faced")
  void inTheEyes() {
    assertTrue(FlashRules.faces(SOUTH, LEVEL, EYES, EYES));
  }

  @Test
  @DisplayName("a burst reaches up to eight blocks and no further")
  void reach() {
    assertTrue(FlashRules.reaches(EYES, EYES.add(8, 0, 0)));
    assertFalse(FlashRules.reaches(EYES, EYES.add(8.01, 0, 0)));
    assertFalse(FlashRules.reaches(EYES, EYES.add(6, 6, 0)));
  }
}
