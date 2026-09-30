package com.grahambartley.moredoors.knock;

import java.util.HashMap;
import java.util.Map;

public final class TickCooldowns<K> {

  private final Map<K, Long> started = new HashMap<>();

  public synchronized void start(final K key, final long now) {
    started.put(key, now);
  }

  public synchronized long remaining(final K key, final long now, final int ticks) {
    final Long since = started.get(key);
    if (since == null) {
      return 0;
    }
    final long elapsed = now - since;
    if (elapsed < 0 || elapsed >= ticks) {
      started.remove(key);
      return 0;
    }
    return ticks - elapsed;
  }

  public synchronized boolean tryStart(final K key, final long now, final int ticks) {
    if (remaining(key, now, ticks) > 0) {
      return false;
    }
    start(key, now);
    return true;
  }

  public synchronized void clear() {
    started.clear();
  }
}
