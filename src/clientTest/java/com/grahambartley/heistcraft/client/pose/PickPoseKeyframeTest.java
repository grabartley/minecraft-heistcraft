package com.grahambartley.heistcraft.client.pose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickPoseKeyframeTest {

  @Test
  @DisplayName("a keyframe before the loop starts is refused")
  void rejectsANegativeTick() {
    assertThrows(
        IllegalArgumentException.class, () -> new PickPoseKeyframe(-1, PickPoseFrame.REST));
  }

  @Test
  @DisplayName("a keyframe with no pose rests")
  void aMissingPoseFallsBackToRest() {
    assertEquals(PickPoseFrame.REST, new PickPoseKeyframe(0, null).pose());
  }

  @Test
  @DisplayName("keyframes order by tick")
  void ordersByTick() {
    final PickPoseKeyframe earlier = new PickPoseKeyframe(2, PickPoseFrame.REST);
    final PickPoseKeyframe later = new PickPoseKeyframe(9, PickPoseFrame.REST);

    assertTrue(earlier.compareTo(later) < 0);
    assertTrue(later.compareTo(earlier) > 0);
    assertEquals(0, earlier.compareTo(new PickPoseKeyframe(2, PickPoseFrame.REST)));
  }
}
