package com.grahambartley.moredoors.lock;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class PickingRoster {

  private Set<UUID> sent = Set.of();

  public Optional<Set<UUID>> changedTo(final Set<UUID> pickers) {
    final Set<UUID> current = pickers == null ? Set.of() : Set.copyOf(pickers);
    if (current.equals(sent)) {
      return Optional.empty();
    }
    sent = current;
    return Optional.of(current);
  }

  public Set<UUID> sent() {
    return sent;
  }

  public void forget() {
    sent = Set.of();
  }
}
