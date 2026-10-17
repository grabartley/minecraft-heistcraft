package com.grahambartley.moredoors;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.SimpleRegistry;

public final class IntrusiveHolders {

  private static final List<Registry<?>> REGISTRIES = List.of(Registries.BLOCK, Registries.ITEM);

  private final Map<Registry<?>, Set<Object>> present;

  private IntrusiveHolders(final Map<Registry<?>, Set<Object>> present) {
    this.present = present;
  }

  public static IntrusiveHolders snapshot() {
    final Map<Registry<?>, Set<Object>> present = new IdentityHashMap<>();
    for (final Registry<?> registry : REGISTRIES) {
      final Set<Object> values = Collections.newSetFromMap(new IdentityHashMap<>());
      values.addAll(holdersOf(registry).keySet());
      present.put(registry, values);
    }
    return new IntrusiveHolders(present);
  }

  public static int count() {
    return REGISTRIES.stream().mapToInt(registry -> holdersOf(registry).size()).sum();
  }

  public void releaseAddedSince() {
    for (final Registry<?> registry : REGISTRIES) {
      final Set<Object> kept = present.get(registry);
      holdersOf(registry).keySet().removeIf(value -> !kept.contains(value));
    }
  }

  private static Map<?, ?> holdersOf(final Registry<?> registry) {
    final Map<?, ?> holders = ((SimpleRegistry<?>) registry).intrusiveValueToEntry;
    return holders == null ? Map.of() : holders;
  }
}
