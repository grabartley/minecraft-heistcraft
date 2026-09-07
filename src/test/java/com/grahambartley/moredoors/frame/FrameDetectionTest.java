package com.grahambartley.moredoors.frame;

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
    final FrameDetection detection = FrameDetection.detected(OPENING);

    assertEquals(OPENING, assertInstanceOf(FrameDetection.Detected.class, detection).opening());
  }

  @ParameterizedTest
  @EnumSource(RefusalReason.class)
  @DisplayName("a refusal carries the reason it was refused for")
  void aRefusalCarriesItsReason(final RefusalReason reason) {
    final FrameDetection detection = FrameDetection.refused(reason);

    assertEquals(reason, assertInstanceOf(FrameDetection.Refused.class, detection).reason());
  }

  @Test
  @DisplayName("a detection is never both an opening and a refusal")
  void aDetectionIsOneOrTheOther() {
    assertInstanceOf(FrameDetection.Detected.class, FrameDetection.detected(OPENING));
    assertInstanceOf(
        FrameDetection.Refused.class, FrameDetection.refused(RefusalReason.OPENING_TOO_SMALL));
  }

  @Test
  @DisplayName("two refusals for the same reason compare equal, so tests can assert on them")
  void refusalsForTheSameReasonAreEqual() {
    assertEquals(
        FrameDetection.refused(RefusalReason.NOT_AN_OPENING),
        FrameDetection.refused(RefusalReason.NOT_AN_OPENING));
    assertEquals(FrameDetection.detected(OPENING), FrameDetection.detected(OPENING));
  }
}
