package com.grahambartley.heistcraft.client.pose;

public record PickPoseKeyframe(int tick, PickPoseFrame pose)
    implements Comparable<PickPoseKeyframe> {

  public PickPoseKeyframe {
    if (tick < 0) {
      throw new IllegalArgumentException("keyframe tick must not be negative: " + tick);
    }
    pose = pose == null ? PickPoseFrame.REST : pose;
  }

  @Override
  public int compareTo(final PickPoseKeyframe other) {
    return Integer.compare(tick, other.tick);
  }
}
