package com.grahambartley.heistcraft.vault.kit;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class StethoscopeEar {

  public static final int GAP_TICKS = 4;

  private final Map<UUID, Sample> samples = new HashMap<>();

  public boolean hears(final UUID listener, final int sweetSpot, final int angle, final long tick) {
    final Sample last = samples.get(listener);
    final boolean samePuzzle = last != null && last.sweetSpot() == sweetSpot;
    if (samePuzzle && tick - last.tick() < GAP_TICKS) {
      return false;
    }
    samples.put(listener, new Sample(sweetSpot, angle, tick));
    return samePuzzle && offBy(sweetSpot, angle) < offBy(sweetSpot, last.angle());
  }

  public void clear() {
    samples.clear();
  }

  private static int offBy(final int sweetSpot, final int angle) {
    return Math.abs(angle - sweetSpot);
  }

  private record Sample(int sweetSpot, int angle, long tick) {}
}
