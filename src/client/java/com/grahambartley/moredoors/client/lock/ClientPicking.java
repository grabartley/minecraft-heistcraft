package com.grahambartley.moredoors.client.lock;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class ClientPicking {

  private volatile Set<UUID> pickers = Set.of();

  public void receive(final List<UUID> sent) {
    pickers = sent == null ? Set.of() : Set.copyOf(sent);
  }

  public boolean isPicking(final UUID playerId) {
    return playerId != null && pickers.contains(playerId);
  }

  public Set<UUID> pickers() {
    return pickers;
  }

  public void clear() {
    pickers = Set.of();
  }
}
