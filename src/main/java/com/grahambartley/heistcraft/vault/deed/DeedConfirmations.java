package com.grahambartley.heistcraft.vault.deed;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class DeedConfirmations {

  public static final long WINDOW_TICKS = 200L;

  private final Map<UUID, Waiting> waiting = new HashMap<>();

  public boolean isConfirming(final UUID player, final long site, final long now) {
    final Waiting asked = waiting.get(player);
    return asked != null && asked.site() == site && now <= asked.until();
  }

  public void ask(final UUID player, final long site, final long now) {
    waiting.put(player, new Waiting(site, now + WINDOW_TICKS));
  }

  public void forget(final UUID player) {
    waiting.remove(player);
  }

  public void clear() {
    waiting.clear();
  }

  private record Waiting(long site, long until) {}
}
