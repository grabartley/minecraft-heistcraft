package com.grahambartley.heistcraft.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class FrameDetectionTest {

  private static final Opening OPENING = new Opening(new BlockPos(1, 2, 3), Direction.NORTH, 2, 3);

  @Test
  @DisplayName("a detected opening is carried through as itself")
  void aDetectedOpeningIsCarriedThrough() {
    final FrameDetection detection = new FrameDetection.Detected(OPENING);

    assertEquals(OPENING, assertInstanceOf(FrameDetection.Detected.class, detection).opening());
  }

  @ParameterizedTest
  @EnumSource(RefusalReason.class)
  @DisplayName("a refusal carries the reason it was refused for")
  void aRefusalCarriesItsReason(final RefusalReason reason) {
    final FrameDetection detection = new FrameDetection.Refused(reason);

    assertEquals(reason, assertInstanceOf(FrameDetection.Refused.class, detection).reason());
  }

  @Test
  @DisplayName("two refusals for the same reason compare equal, so tests can assert on them")
  void refusalsForTheSameReasonAreEqual() {
    assertEquals(
        new FrameDetection.Refused(RefusalReason.NOT_AN_OPENING),
        new FrameDetection.Refused(RefusalReason.NOT_AN_OPENING));
    assertEquals(new FrameDetection.Detected(OPENING), new FrameDetection.Detected(OPENING));
  }
}
