package com.grahambartley.heistcraft.hearing;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.Supplier;

final class OncePerTick<T> {

  private final Map<UUID, Found<T>> found = new HashMap<>();

  T get(
      final UUID shooter, final long tick, final Predicate<T> isEnough, final Supplier<T> search) {
    found.values().removeIf(old -> old.tick() != tick);
    final Found<T> known = found.get(shooter);
    if (known != null && isEnough.test(known.value())) {
      return known.value();
    }
    final T value = search.get();
    found.put(shooter, new Found<>(tick, value));
    return value;
  }

  void clear() {
    found.clear();
  }

  private record Found<T>(long tick, T value) {}
}
