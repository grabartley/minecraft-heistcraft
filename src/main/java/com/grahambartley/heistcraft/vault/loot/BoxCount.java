package com.grahambartley.heistcraft.vault.loot;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.util.Identifier;

public record BoxCount(int items, int emeralds, Map<Identifier, Integer> uniques) {

  public BoxCount {
    uniques = Map.copyOf(uniques);
  }

  public Set<Identifier> uniquesMissingFrom(final BoxCount later) {
    return uniques.entrySet().stream()
        .filter(held -> later.uniques.getOrDefault(held.getKey(), 0) < held.getValue())
        .map(Map.Entry::getKey)
        .collect(Collectors.toUnmodifiableSet());
  }
}
