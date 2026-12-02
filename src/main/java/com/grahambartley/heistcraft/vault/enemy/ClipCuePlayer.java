package com.grahambartley.heistcraft.vault.enemy;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ClipCuePlayer {

  private static final float BEFORE_THE_FIRST_KEY = -1.0f;
  private static final float TICKS_PER_SECOND = 20.0f;
  private static final float MILLIS_PER_SECOND = 1000.0f;

  private final Map<EnemyClip, ClipCueTrack> tracks;
  private final Map<EnemyClip, Float> heads = new EnumMap<>(EnemyClip.class);

  public ClipCuePlayer(final Map<EnemyClip, ClipCueTrack> tracks) {
    this.tracks = tracks;
  }

  public List<EnemyCue> tick(
      final Map<EnemyClip, Integer> running, final float limbPosition, final EnemyStride stride) {
    heads.keySet().retainAll(running.keySet());
    final List<EnemyCue> fired = new ArrayList<>();
    running.forEach(
        (clip, ticks) -> {
          final ClipCueTrack track = tracks.get(clip);
          if (track != null) {
            final float seconds =
                clip.followsFeet()
                    ? StrideClock.millis(limbPosition, stride.limbs(clip), track.length())
                        / MILLIS_PER_SECOND
                    : ticks / TICKS_PER_SECOND;
            fired.addAll(advance(clip, track, track.head(seconds)));
          }
        });
    return fired;
  }

  private List<EnemyCue> advance(final EnemyClip clip, final ClipCueTrack track, final float head) {
    final Float from = heads.put(clip, head);
    if (from != null) {
      return track.crossed(from, head);
    }
    return clip.followsFeet() ? List.of() : track.crossed(BEFORE_THE_FIRST_KEY, head);
  }
}
