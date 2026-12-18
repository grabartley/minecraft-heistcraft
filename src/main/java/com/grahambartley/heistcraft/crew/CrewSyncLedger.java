package com.grahambartley.heistcraft.crew;

import com.grahambartley.heistcraft.network.CrewSyncPayload;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class CrewSyncLedger {

  private final Map<UUID, CrewSyncPayload> sent = new HashMap<>();

  public boolean isNews(final UUID viewer, final CrewSyncPayload payload) {
    return !payload.equals(sent.get(viewer));
  }

  public void sent(final UUID viewer, final CrewSyncPayload payload) {
    sent.put(viewer, payload);
  }

  public void forget(final UUID viewer) {
    sent.remove(viewer);
  }

  public void clear() {
    sent.clear();
  }
}
