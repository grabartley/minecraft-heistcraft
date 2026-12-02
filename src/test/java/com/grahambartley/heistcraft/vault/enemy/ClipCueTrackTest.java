package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ClipCueTrackTest {

  private static final List<TimedCue> KEYS =
      List.of(new TimedCue(0.0f, EnemyCue.FOOTSTEP), new TimedCue(0.5f, EnemyCue.KEY_JINGLE));

  @ParameterizedTest
  @CsvSource({"0.1,0.4,0", "0.4,0.5,1", "0.5,0.6,0", "0.9,0.1,1", "0.4,0.1,2", "-1.0,0.0,1"})
  @DisplayName("a key fires once when the head crosses it, wrapping past the loop point")
  void crossed(final float from, final float to, final int fired) {
    assertEquals(fired, new ClipCueTrack(1.0f, true, KEYS).crossed(from, to).size());
  }

  @ParameterizedTest
  @CsvSource({"true,1.25,0.25", "false,1.25,1.0", "false,0.25,0.25"})
  @DisplayName("a looping head wraps and a one shot head stops at the end")
  void head(final boolean loops, final float seconds, final float head) {
    assertEquals(head, new ClipCueTrack(1.0f, loops, KEYS).head(seconds));
  }
}
