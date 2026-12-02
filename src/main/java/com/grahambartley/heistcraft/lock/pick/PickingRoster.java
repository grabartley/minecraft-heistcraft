package com.grahambartley.heistcraft.lock.pick;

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

  public void forget() {
    sent = Set.of();
  }
}
