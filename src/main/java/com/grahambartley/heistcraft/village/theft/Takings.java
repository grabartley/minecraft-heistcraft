package com.grahambartley.heistcraft.village.theft;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class Takings<T> {

  private final Map<T, Integer> gone = new HashMap<>();
  private final Map<T, Integer> stolen = new HashMap<>();

  void moved(final Contents<T> before, final Contents<T> after) {
    final Set<T> items = new HashSet<>(before.counts().keySet());
    items.addAll(after.counts().keySet());
    for (final T item : items) {
      gone.merge(item, before.of(item) - after.of(item), Integer::sum);
      stolen.computeIfPresent(item, (same, counted) -> Math.min(counted, gone.get(item)));
    }
  }

  boolean stoleMore(final Contents<T> inHand) {
    boolean more = false;
    for (final Map.Entry<T, Integer> item : gone.entrySet()) {
      final int kept = item.getValue() - inHand.of(item.getKey());
      if (kept > Math.max(0, stolen.getOrDefault(item.getKey(), 0))) {
        stolen.put(item.getKey(), kept);
        more = true;
      }
    }
    return more;
  }
}
