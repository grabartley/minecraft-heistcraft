package com.grahambartley.heistcraft.downed;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class ReviveHolds {

  public static final int TICKS = 60;

  private final Map<UUID, Hold> holds = new LinkedHashMap<>();

  public record Hold(UUID reviver, UUID target, int ticks) {

    public boolean done() {
      return ticks >= TICKS;
    }
  }

  public boolean start(final UUID reviver, final UUID target) {
    final Hold current = holds.get(reviver);
    if (current != null && current.target().equals(target)) {
      return false;
    }
    holds.put(reviver, new Hold(reviver, target, 0));
    return true;
  }

  public Optional<Hold> stop(final UUID reviver) {
    return Optional.ofNullable(holds.remove(reviver));
  }

  public Hold advance(final Hold hold) {
    final Hold next = new Hold(hold.reviver(), hold.target(), hold.ticks() + 1);
    holds.put(hold.reviver(), next);
    return next;
  }

  public List<Hold> all() {
    return List.copyOf(holds.values());
  }

  public Optional<Hold> by(final UUID reviver) {
    return Optional.ofNullable(holds.get(reviver));
  }

  public Optional<Hold> closestToReviving(final UUID target) {
    return holds.values().stream()
        .filter(hold -> hold.target().equals(target))
        .max(Comparator.comparingInt(Hold::ticks));
  }

  public void clear() {
    holds.clear();
  }
}
