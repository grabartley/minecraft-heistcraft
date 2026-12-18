package com.grahambartley.heistcraft.plan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CasingClock {

  public static final int CASE_TICKS = 40;

  private final long site;
  private final Map<Integer, Integer> watched = new HashMap<>();

  public CasingClock(final long site) {
    this.site = site;
  }

  public long site() {
    return site;
  }

  public List<Integer> advance(final Set<Integer> inSight) {
    watched.keySet().retainAll(inSight);
    final List<Integer> cased = new ArrayList<>();
    for (final int room : inSight) {
      final int ticks = watched.merge(room, 1, Integer::sum);
      if (ticks == CASE_TICKS) {
        cased.add(room);
      }
    }
    cased.sort(Integer::compare);
    return cased;
  }

  public int ticksOn(final int room) {
    return watched.getOrDefault(room, 0);
  }
}
