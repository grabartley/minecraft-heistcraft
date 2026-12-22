package com.grahambartley.heistcraft.network;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SyncLedger<T> {

  private final Map<UUID, T> sent = new HashMap<>();

  public boolean isNews(final UUID viewer, final T payload) {
    return !payload.equals(sent.get(viewer));
  }

  public void sent(final UUID viewer, final T payload) {
    sent.put(viewer, payload);
  }

  public void forget(final UUID viewer) {
    sent.remove(viewer);
  }

  public void clear() {
    sent.clear();
  }
}
