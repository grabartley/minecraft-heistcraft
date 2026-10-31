package com.grahambartley.moredoors.lock;

public record PuzzleStep(PuzzleAttempt attempt, PickFinish finish) {

  public PuzzleStep {
    if (attempt == null || finish == null) {
      throw new IllegalArgumentException("A step moves an attempt and says how it ended");
    }
  }
}
