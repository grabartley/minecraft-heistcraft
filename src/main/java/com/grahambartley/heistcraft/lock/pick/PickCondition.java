package com.grahambartley.heistcraft.lock.pick;

public record PickCondition(int left, int total) {

  public PickCondition {
    if (total < 1 || left < 0 || left > total) {
      throw new IllegalArgumentException("A pick has " + left + " of " + total + " left");
    }
  }

  public float fraction() {
    return (float) left / total;
  }

  public boolean isWorn() {
    return left < total;
  }
}
