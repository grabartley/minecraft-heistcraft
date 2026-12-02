package com.grahambartley.heistcraft.client.pose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickPoseTracksTest {

  private static final float SMALLEST_SWING_THE_POSE_IS_DESIGNED_AROUND = 18.0f;

  @Test
  @DisplayName("the shipped pose loops without a seam")
  void theShippedPoseLoopsSeamlessly() {
    final List<PickPoseKeyframe> keyframes = PickPoseTracks.lockpickPose().keyframes();

    assertEquals(keyframes.get(0).pose(), keyframes.get(keyframes.size() - 1).pose());
  }

  @Test
  @DisplayName("the shipped pose rests at the vanilla stance and works away from it")
  void theShippedPoseBlendsOutOfTheVanillaStance() {
    final PickPoseTrack track = PickPoseTracks.lockpickPose();

    assertEquals(PickPoseFrame.REST, track.rest());
    assertNotEquals(PickPoseFrame.REST, track.poseAt(0.0f));
  }

  @Test
  @DisplayName("the shipped picking arm swings far enough to read at a distance")
  void theShippedPickingArmMovesEnoughToReadAtADistance() {
    final PickPoseTrack track = PickPoseTracks.lockpickPose();
    float lowest = Float.MAX_VALUE;
    float highest = -Float.MAX_VALUE;
    for (int tick = 0; tick <= track.loopTicks(); tick++) {
      final float pitch = track.poseAt(tick).rightArm().pitch();
      lowest = Math.min(lowest, pitch);
      highest = Math.max(highest, pitch);
    }

    assertTrue(
        highest - lowest >= SMALLEST_SWING_THE_POSE_IS_DESIGNED_AROUND,
        "the picking arm only swings " + (highest - lowest) + " degrees across the loop");
  }

  @Test
  @DisplayName("the shipped pose keeps both arms on the lock and the head down")
  void theShippedPoseKeepsThePickingArmForwardThroughout() {
    final PickPoseTrack track = PickPoseTracks.lockpickPose();
    for (int tick = 0; tick <= track.loopTicks(); tick++) {
      final PickPoseFrame frame = track.poseAt(tick);
      assertTrue(frame.rightArm().pitch() < -35.0f, "right arm dropped at tick " + tick);
      assertTrue(
          frame.rightArm().pitch() > -75.0f, "right arm reached above the lock at tick " + tick);
      assertTrue(frame.leftArm().pitch() < -35.0f, "left arm dropped at tick " + tick);
      assertTrue(
          frame.leftArm().pitch() > -75.0f, "left arm reached above the lock at tick " + tick);
      assertTrue(frame.head().pitch() > 25.0f, "head looked away from the lock at tick " + tick);
    }
  }

  @Test
  @DisplayName("a bone the source leaves out is left alone")
  void parsesBonesThatTheSourceLeavesOut() {
    final PickPoseTrack track =
        PickPoseTracks.parse(
            new StringReader(
                """
                {
                  "loop_ticks": 4,
                  "keyframes": [
                    { "tick": 0, "body": { "pitch": 1.0, "yaw": 0.0, "roll": 0.0 } },
                    { "tick": 4, "body": { "pitch": 1.0, "yaw": 0.0, "roll": 0.0 } }
                  ]
                }
                """));

    assertEquals(BonePose.NEUTRAL, track.poseAt(0.0f).rightArm());
    assertEquals(PickPoseFrame.REST, track.rest());
  }

  @Test
  @DisplayName("a source whose loop seams is refused")
  void refusesASourceWhoseLoopSeams() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            PickPoseTracks.parse(
                new StringReader(
                    """
                    {
                      "loop_ticks": 4,
                      "keyframes": [
                        { "tick": 0, "body": { "pitch": 1.0, "yaw": 0.0, "roll": 0.0 } },
                        { "tick": 4, "body": { "pitch": 9.0, "yaw": 0.0, "roll": 0.0 } }
                      ]
                    }
                    """)));
  }

  @Test
  @DisplayName("a missing field is named in the refusal")
  void namesTheFieldASourceLeavesOut() {
    final IllegalArgumentException failure =
        assertThrows(
            IllegalArgumentException.class,
            () -> PickPoseTracks.parse(new StringReader("{ \"loop_ticks\": 4 }")));

    assertTrue(failure.getMessage().contains("keyframes"), failure.getMessage());
  }

  @Test
  @DisplayName("a missing bone angle is named in the refusal")
  void namesTheBoneAngleASourceLeavesOut() {
    final IllegalArgumentException failure =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                PickPoseTracks.parse(
                    new StringReader(
                        """
                        {
                          "loop_ticks": 4,
                          "keyframes": [ { "tick": 0, "body": { "pitch": 1.0 } } ]
                        }
                        """)));

    assertTrue(failure.getMessage().contains("yaw"), failure.getMessage());
  }

  @Test
  @DisplayName("a source that is not an object is refused")
  void refusesASourceThatIsNotAnObject() {
    assertThrows(
        IllegalArgumentException.class, () -> PickPoseTracks.parse(new StringReader("[]")));
  }

  @Test
  @DisplayName("a field that is not a number is refused")
  void refusesASourceWhoseFieldIsNotANumber() {
    final IllegalArgumentException failure =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                PickPoseTracks.parse(
                    new StringReader("{ \"loop_ticks\": {}, \"keyframes\": [] }")));

    assertTrue(failure.getMessage().contains("number"), failure.getMessage());
  }

  @Test
  @DisplayName("a source that is not json is refused")
  void refusesASourceThatIsNotJson() {
    assertThrows(
        IllegalArgumentException.class, () -> PickPoseTracks.parse(new StringReader("{ oh dear")));
  }

  @Test
  @DisplayName("a tick between two ticks is refused rather than truncated")
  void refusesAFractionalTick() {
    final IllegalArgumentException failure =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                PickPoseTracks.parse(
                    new StringReader("{ \"loop_ticks\": 32.9, \"keyframes\": [] }")));

    assertTrue(failure.getMessage().contains("whole number"), failure.getMessage());
  }
}
