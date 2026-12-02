package com.grahambartley.heistcraft.client.pose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BonePoseTest {

  private static final BonePose START = new BonePose(-80.0f, -10.0f, 0.0f);
  private static final BonePose END = new BonePose(-60.0f, 10.0f, 8.0f);

  @ParameterizedTest
  @CsvSource({
    "0.0, -80.0, -10.0, 0.0",
    "0.5, -70.0, 0.0, 4.0",
    "1.0, -60.0, 10.0, 8.0",
    "-2.0, -80.0, -10.0, 0.0",
    "4.0, -60.0, 10.0, 8.0"
  })
  void lerpsAndClampsProgress(
      final float progress, final float pitch, final float yaw, final float roll) {
    final BonePose result = START.lerpTo(END, progress);

    assertEquals(pitch, result.pitch(), 0.001f);
    assertEquals(yaw, result.yaw(), 0.001f);
    assertEquals(roll, result.roll(), 0.001f);
  }

  @Test
  @DisplayName("the neutral pose leaves every angle alone")
  void neutralIsAllZero() {
    assertEquals(new BonePose(0.0f, 0.0f, 0.0f), BonePose.NEUTRAL);
  }
}
