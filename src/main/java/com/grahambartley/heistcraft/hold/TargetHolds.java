package com.grahambartley.heistcraft.hold;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class TargetHolds<T> {

  private final Map<UUID, Hold<T>> holds = new LinkedHashMap<>();

  public record Hold<T>(UUID holder, T target, int ticks, int needed) {

    public boolean done() {
      return ticks >= needed;
    }
  }

  public boolean start(final UUID holder, final T target, final int needed) {
    final Hold<T> current = holds.get(holder);
    if (current != null && current.target().equals(target)) {
      return false;
    }
    holds.put(holder, new Hold<>(holder, target, 0, needed));
    return true;
  }

  public Optional<Hold<T>> stop(final UUID holder) {
    return Optional.ofNullable(holds.remove(holder));
  }

  public Hold<T> advance(final Hold<T> hold) {
    final Hold<T> next = new Hold<>(hold.holder(), hold.target(), hold.ticks() + 1, hold.needed());
    holds.put(hold.holder(), next);
    return next;
  }

  public List<Hold<T>> all() {
    return List.copyOf(holds.values());
  }

  public Optional<Hold<T>> by(final UUID holder) {
    return Optional.ofNullable(holds.get(holder));
  }

  public Optional<Hold<T>> furthestOn(final T target) {
    return holds.values().stream()
        .filter(hold -> hold.target().equals(target))
        .max(Comparator.comparingInt(Hold::ticks));
  }

  public void clear() {
    holds.clear();
  }
}
