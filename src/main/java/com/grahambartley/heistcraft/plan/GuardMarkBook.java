package com.grahambartley.heistcraft.plan;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;

public final class GuardMarkBook {

  private final Map<UUID, GuardMark> marks = new HashMap<>();

  public void mark(final UUID guard, final GuardMark mark) {
    marks.put(guard, mark);
  }

  public void prune(final long now, final Predicate<GuardMark> present) {
    marks.values().removeIf(mark -> mark.expiresAt() <= now || !present.test(mark));
  }

  public Set<Integer> seenBy(final RegistryKey<World> dimension, final Set<UUID> allies) {
    return marks.values().stream()
        .filter(mark -> mark.dimension().equals(dimension) && allies.contains(mark.marker()))
        .map(GuardMark::entityId)
        .collect(Collectors.toUnmodifiableSet());
  }

  public boolean isEmpty() {
    return marks.isEmpty();
  }

  public void clear() {
    marks.clear();
  }
}
