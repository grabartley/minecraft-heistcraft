package com.grahambartley.moredoors.lock;

public record PuzzleStep(PuzzleAttempt attempt, PickEvent event) {

  public PuzzleStep {
    if (attempt == null || event == null) {
      throw new IllegalArgumentException("A step moves an attempt and says what happened");
    }
  }
}
