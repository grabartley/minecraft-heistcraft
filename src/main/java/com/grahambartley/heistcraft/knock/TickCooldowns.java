package com.grahambartley.heistcraft.knock;

import java.util.HashMap;
import java.util.Map;

public final class TickCooldowns<K> {

  private final Map<K, Long> started = new HashMap<>();

  public synchronized void start(final K key, final long now, final int ticks) {
    forgetFinished(now, ticks);
    started.put(key, now);
  }

  public synchronized long remaining(final K key, final long now, final int ticks) {
    final Long since = started.get(key);
    if (since == null) {
      return 0;
    }
    if (finished(since, now, ticks)) {
      started.remove(key);
      return 0;
    }
    return ticks - (now - since);
  }

  public synchronized boolean tryStart(final K key, final long now, final int ticks) {
    if (remaining(key, now, ticks) > 0) {
      return false;
    }
    start(key, now, ticks);
    return true;
  }

  public synchronized int running() {
    return started.size();
  }

  private void forgetFinished(final long now, final int ticks) {
    started.values().removeIf(since -> finished(since, now, ticks));
  }

  private static boolean finished(final long since, final long now, final int ticks) {
    final long elapsed = now - since;
    return elapsed < 0 || elapsed >= ticks;
  }
}
