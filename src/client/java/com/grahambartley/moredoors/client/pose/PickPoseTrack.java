package com.grahambartley.moredoors.client.pose;

import java.util.ArrayList;
import java.util.List;

public final class PickPoseTrack {

  private final int loopTicks;
  private final PickPoseFrame rest;
  private final List<PickPoseKeyframe> keyframes;

  public PickPoseTrack(
      final int loopTicks, final PickPoseFrame rest, final List<PickPoseKeyframe> keyframes) {
    if (loopTicks <= 0) {
      throw new IllegalArgumentException("loop must span at least one tick: " + loopTicks);
    }
    if (keyframes == null || keyframes.size() < 2) {
      throw new IllegalArgumentException("a track needs at least two keyframes");
    }
    final List<PickPoseKeyframe> sorted = new ArrayList<>(keyframes);
    sorted.sort(PickPoseKeyframe::compareTo);
    for (int index = 1; index < sorted.size(); index++) {
      if (sorted.get(index).tick() == sorted.get(index - 1).tick()) {
        throw new IllegalArgumentException("two keyframes share tick " + sorted.get(index).tick());
      }
    }
    final PickPoseKeyframe first = sorted.get(0);
    final PickPoseKeyframe last = sorted.get(sorted.size() - 1);
    if (first.tick() != 0) {
      throw new IllegalArgumentException("the first keyframe must sit on tick 0");
    }
    if (last.tick() != loopTicks) {
      throw new IllegalArgumentException(
          "the last keyframe must close the loop on tick " + loopTicks);
    }
    if (!last.pose().equals(first.pose())) {
      throw new IllegalArgumentException("the loop seams badly: first and last poses differ");
    }
    this.loopTicks = loopTicks;
    this.rest = rest == null ? PickPoseFrame.REST : rest;
    this.keyframes = List.copyOf(sorted);
  }

  public int loopTicks() {
    return loopTicks;
  }

  public PickPoseFrame rest() {
    return rest;
  }

  public List<PickPoseKeyframe> keyframes() {
    return keyframes;
  }

  public PickPoseFrame poseAt(final float tick) {
    final float wrapped = wrap(tick);
    for (int index = 1; index < keyframes.size(); index++) {
      final PickPoseKeyframe next = keyframes.get(index);
      if (wrapped <= next.tick()) {
        final PickPoseKeyframe previous = keyframes.get(index - 1);
        final float span = next.tick() - previous.tick();
        final float progress = span == 0.0f ? 0.0f : (wrapped - previous.tick()) / span;
        return previous.pose().lerpTo(next.pose(), progress);
      }
    }
    return keyframes.get(keyframes.size() - 1).pose();
  }

  private float wrap(final float tick) {
    if (!Float.isFinite(tick)) {
      return 0.0f;
    }
    final float wrapped = tick % loopTicks;
    return wrapped < 0.0f ? wrapped + loopTicks : wrapped;
  }
}
