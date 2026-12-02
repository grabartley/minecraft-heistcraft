package com.grahambartley.heistcraft.vault.enemy;

import java.util.List;

public record ClipCueTrack(float length, boolean loops, List<TimedCue> cues) {

  public float head(final float seconds) {
    return loops ? seconds % length : Math.min(seconds, length);
  }

  public List<EnemyCue> crossed(final float from, final float to) {
    return cues.stream()
        .filter(cue -> isCrossed(cue.seconds(), from, to))
        .map(TimedCue::cue)
        .toList();
  }

  private static boolean isCrossed(final float seconds, final float from, final float to) {
    return to >= from ? seconds > from && seconds <= to : seconds > from || seconds <= to;
  }
}
