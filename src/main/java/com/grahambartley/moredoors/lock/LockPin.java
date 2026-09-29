package com.grahambartley.moredoors.lock;

public record LockPin(int shearLine, int lightest, int heaviest) {

  public LockPin {
    if (shearLine < PuzzleDifficulty.SHEAR_LOWEST || shearLine > PuzzleDifficulty.SHEAR_HIGHEST) {
      throw new IllegalArgumentException("A pin's shear line sits inside its travel: " + shearLine);
    }
    if (lightest < 1 || heaviest < lightest || heaviest > PuzzleDifficulty.MOST_TENSION) {
      throw new IllegalArgumentException(
          "A pin binds under some tension the wrench can give: " + lightest + "-" + heaviest);
    }
  }

  public boolean seizesUnder(final int tension) {
    return tension > heaviest;
  }

  public boolean slipsUnder(final int tension) {
    return tension < lightest;
  }
}
