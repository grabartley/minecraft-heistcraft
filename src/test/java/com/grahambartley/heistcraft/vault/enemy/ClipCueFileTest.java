package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ClipCueFileTest {

  @Test
  @DisplayName("a track takes its length and loop from the clip and its keys from the cue file")
  void parses() {
    final Map<EnemyClip, ClipCueTrack> tracks =
        ClipCueFile.parse(
            new StringReader(
                """
                {"animations": {"walk": {"loop": true, "animation_length": 0.6},
                 "death": {"loop": "hold_on_last_frame", "animation_length": 1}}}
                """),
            new StringReader(
                """
                {"walk": {"0.3": ["footstep", "paper_rustle"]},
                 "death": {"0.0": ["paper_scatter"]}}
                """));
    assertEquals(
        new ClipCueTrack(
            0.6f,
            true,
            List.of(
                new TimedCue(0.3f, EnemyCue.FOOTSTEP), new TimedCue(0.3f, EnemyCue.PAPER_RUSTLE))),
        tracks.get(EnemyClip.WALK));
    assertFalse(tracks.get(EnemyClip.DEATH).loops());
  }

  @ParameterizedTest
  @ValueSource(strings = {"clerk", "turnkey", "auditor", "bailiff", "bellringer"})
  @DisplayName("every shipped cue sits inside its clip")
  void shippedTracks(final String enemy) {
    final Map<EnemyClip, ClipCueTrack> tracks = ClipCueFile.of(enemy);
    assertTrue(tracks.containsKey(EnemyClip.WALK));
    tracks
        .values()
        .forEach(
            track ->
                assertTrue(track.cues().stream().allMatch(cue -> cue.seconds() < track.length())));
  }
}
