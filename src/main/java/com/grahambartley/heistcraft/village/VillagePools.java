package com.grahambartley.heistcraft.village;

import com.grahambartley.heistcraft.mixin.StructurePoolAccessor;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;

public final class VillagePools {

  private VillagePools() {}

  public static void add(
      final StructurePool pool, final StructurePoolElement element, final int weight) {
    final StructurePoolAccessor access = (StructurePoolAccessor) pool;
    final List<Pair<StructurePoolElement, Integer>> counts =
        new ArrayList<>(access.heistCraft$elementCounts());
    counts.add(Pair.of(element, weight));
    access.heistCraft$setElementCounts(counts);
    for (int copy = 0; copy < weight; copy++) {
      access.heistCraft$elements().add(element);
    }
  }
}
