package com.grahambartley.heistcraft.vault.result;

public enum HeistOutcome {
  GOT_AWAY,
  CLEANED_OUT,
  NOT_A_SCRATCH,
  PERFECT_JOB;

  public static HeistOutcome of(final boolean allTheLoot, final boolean cleanRun) {
    if (allTheLoot && cleanRun) {
      return PERFECT_JOB;
    }
    if (cleanRun) {
      return NOT_A_SCRATCH;
    }
    return allTheLoot ? CLEANED_OUT : GOT_AWAY;
  }
}
