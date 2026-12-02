package com.grahambartley.heistcraft.client.render.enemy;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GaitCurvesTest {

  private static final float CLOSE = 0.0001f;

  @Test
  void aBobStaysWithinItsHeight() {
    for (float age = 0.0f; age < 200.0f; age += 1.0f) {
      assertTrue(Math.abs(GaitCurves.bob(age)) <= 1.2f + CLOSE);
    }
  }
}
