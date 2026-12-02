package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.lock.LockMetal;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public record HeistTally(Set<LockMetal> levels, boolean fell) {

  public static final HeistTally NEW = new HeistTally(Set.of(), false);

  public static final Codec<HeistTally> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.stringResolver(LockMetal::name, LockMetal::valueOf)
                          .listOf()
                          .fieldOf("levels")
                          .forGetter(tally -> List.copyOf(tally.levels())),
                      Codec.BOOL.fieldOf("fell").forGetter(HeistTally::fell))
                  .apply(instance, (levels, fell) -> new HeistTally(Set.copyOf(levels), fell)));

  public HeistTally looted(final LockMetal level) {
    final Set<LockMetal> grown = EnumSet.of(level);
    grown.addAll(levels);
    return new HeistTally(Set.copyOf(grown), fell);
  }

  public HeistTally fallen() {
    return new HeistTally(levels, true);
  }

  public boolean hasLooted(final Collection<LockMetal> every) {
    return levels.containsAll(every);
  }
}
