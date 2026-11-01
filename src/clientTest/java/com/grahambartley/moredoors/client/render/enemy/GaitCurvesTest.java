package com.grahambartley.moredoors.client.render.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GaitCurvesTest {

  private static final float CLOSE = 0.0001f;

  @ParameterizedTest
  @ValueSource(floats = {0.0f, 1.0f, 3.5f, 9.0f})
  void aStandingMobDoesNotStride(final float limbAngle) {
    assertEquals(0.0f, GaitCurves.stride(limbAngle, 0.0f), CLOSE);
    assertEquals(0.0f, GaitCurves.armStride(limbAngle, 0.0f), CLOSE);
  }

  @Test
  void anOverheadSwingStartsAndEndsAtRest() {
    assertEquals(0.0f, GaitCurves.overhead(0.0f), CLOSE);
    assertEquals(0.0f, GaitCurves.overhead(1.0f), CLOSE);
    assertTrue(GaitCurves.overhead(0.5f) < -2.0f, "The arm rises at mid swing");
  }

  @Test
  void aBobStaysWithinItsHeight() {
    for (float age = 0.0f; age < 200.0f; age += 1.0f) {
      assertTrue(Math.abs(GaitCurves.bob(age)) <= 1.2f + CLOSE);
    }
  }
}
