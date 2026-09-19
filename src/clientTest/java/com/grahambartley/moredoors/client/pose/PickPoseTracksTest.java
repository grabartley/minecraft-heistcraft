package com.grahambartley.moredoors.client.pose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.util.List;
import org.junit.jupiter.api.Test;

class PickPoseTracksTest {

  private static final float SMALLEST_SWING_THE_POSE_IS_DESIGNED_AROUND = 18.0f;

  @Test
  void theShippedPoseLoopsSeamlessly() {
    final List<PickPoseKeyframe> keyframes = PickPoseTracks.lockpickPose().keyframes();

    assertEquals(keyframes.get(0).pose(), keyframes.get(keyframes.size() - 1).pose());
  }

  @Test
  void theShippedPoseBlendsOutOfTheVanillaStance() {
    final PickPoseTrack track = PickPoseTracks.lockpickPose();

    assertEquals(PickPoseFrame.REST, track.rest());
    assertNotEquals(PickPoseFrame.REST, track.poseAt(0.0f));
  }

  @Test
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
  void theShippedPoseKeepsThePickingArmForwardThroughout() {
    final PickPoseTrack track = PickPoseTracks.lockpickPose();
    for (int tick = 0; tick <= track.loopTicks(); tick++) {
      final PickPoseFrame frame = track.poseAt(tick);
      assertTrue(frame.rightArm().pitch() < -60.0f, "right arm dropped at tick " + tick);
      assertTrue(frame.leftArm().pitch() < -60.0f, "left arm dropped at tick " + tick);
      assertTrue(frame.head().pitch() > 15.0f, "head looked away from the lock at tick " + tick);
    }
  }

  @Test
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
  void namesTheFieldASourceLeavesOut() {
    final IllegalArgumentException failure =
        assertThrows(
            IllegalArgumentException.class,
            () -> PickPoseTracks.parse(new StringReader("{ \"loop_ticks\": 4 }")));

    assertTrue(failure.getMessage().contains("keyframes"), failure.getMessage());
  }

  @Test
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
  void refusesASourceThatIsNotAnObject() {
    assertThrows(
        IllegalArgumentException.class, () -> PickPoseTracks.parse(new StringReader("[]")));
  }

  @Test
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
  void refusesASourceThatIsNotJson() {
    assertThrows(
        IllegalArgumentException.class, () -> PickPoseTracks.parse(new StringReader("{ oh dear")));
  }
}
