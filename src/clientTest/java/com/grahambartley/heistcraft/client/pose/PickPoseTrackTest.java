package com.grahambartley.heistcraft.client.pose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickPoseTrackTest {

  private static final PickPoseFrame LIFTED = frameWithBodyPitch(10.0f);
  private static final PickPoseFrame MIDDLE = frameWithBodyPitch(20.0f);

  private static PickPoseFrame frameWithBodyPitch(final float pitch) {
    return new PickPoseFrame(
        new BonePose(pitch, 0.0f, 0.0f), BonePose.NEUTRAL, BonePose.NEUTRAL, BonePose.NEUTRAL);
  }

  private static PickPoseTrack track() {
    return new PickPoseTrack(
        10,
        PickPoseFrame.REST,
        List.of(
            new PickPoseKeyframe(10, LIFTED),
            new PickPoseKeyframe(0, LIFTED),
            new PickPoseKeyframe(5, MIDDLE)));
  }

  @ParameterizedTest
  @CsvSource({
    "0.0, 10.0",
    "2.5, 15.0",
    "5.0, 20.0",
    "7.5, 15.0",
    "10.0, 10.0",
    "12.5, 15.0",
    "-7.5, 15.0",
    "105.0, 20.0"
  })
  void interpolatesAndWrapsAroundTheLoop(final float tick, final float expectedBodyPitch) {
    assertEquals(expectedBodyPitch, track().poseAt(tick).body().pitch(), 0.001f);
  }

  @Test
  @DisplayName("a track holds its keyframes in tick order")
  void sortsKeyframesByTick() {
    assertEquals(
        List.of(0, 5, 10), track().keyframes().stream().map(PickPoseKeyframe::tick).toList());
  }

  @Test
  @DisplayName("a tick that is not a number falls back to the loop start")
  void aNonFiniteTickFallsBackToTheLoopStart() {
    assertEquals(10.0f, track().poseAt(Float.NaN).body().pitch(), 0.001f);
  }

  @Test
  @DisplayName("a loop that spans no ticks is refused")
  void rejectsALoopThatSpansNoTicks() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new PickPoseTrack(
                0,
                PickPoseFrame.REST,
                List.of(new PickPoseKeyframe(0, LIFTED), new PickPoseKeyframe(0, LIFTED))));
  }

  @Test
  @DisplayName("a track of one keyframe is refused")
  void rejectsASingleKeyframe() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new PickPoseTrack(10, PickPoseFrame.REST, List.of(new PickPoseKeyframe(0, LIFTED))));
  }

  @Test
  @DisplayName("a track that does not start on tick zero is refused")
  void rejectsATrackThatDoesNotStartAtTickZero() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new PickPoseTrack(
                10,
                PickPoseFrame.REST,
                List.of(new PickPoseKeyframe(1, LIFTED), new PickPoseKeyframe(10, LIFTED))));
  }

  @Test
  @DisplayName("a track that does not close on the loop tick is refused")
  void rejectsATrackThatDoesNotCloseOnTheLoopTick() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new PickPoseTrack(
                10,
                PickPoseFrame.REST,
                List.of(new PickPoseKeyframe(0, LIFTED), new PickPoseKeyframe(9, LIFTED))));
  }

  @Test
  @DisplayName("a loop whose ends differ is refused")
  void rejectsASeamWhereTheLoopJumps() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new PickPoseTrack(
                10,
                PickPoseFrame.REST,
                List.of(new PickPoseKeyframe(0, LIFTED), new PickPoseKeyframe(10, MIDDLE))));
  }

  @Test
  @DisplayName("two keyframes on one tick are refused")
  void rejectsTwoKeyframesOnTheSameTick() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new PickPoseTrack(
                10,
                PickPoseFrame.REST,
                List.of(
                    new PickPoseKeyframe(0, LIFTED),
                    new PickPoseKeyframe(5, MIDDLE),
                    new PickPoseKeyframe(5, LIFTED),
                    new PickPoseKeyframe(10, LIFTED))));
  }

  @Test
  @DisplayName("a track with no resting pose rests at the vanilla stance")
  void aMissingRestPoseFallsBackToNeutral() {
    assertEquals(PickPoseFrame.REST, new PickPoseTrack(10, null, track().keyframes()).rest());
  }
}
