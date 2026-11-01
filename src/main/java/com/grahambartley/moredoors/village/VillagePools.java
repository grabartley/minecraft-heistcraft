package com.grahambartley.moredoors.village;

import com.grahambartley.moredoors.mixin.StructurePoolAccessor;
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
        new ArrayList<>(access.moreDoors$elementCounts());
    counts.add(Pair.of(element, weight));
    access.moreDoors$setElementCounts(counts);
    for (int copy = 0; copy < weight; copy++) {
      access.moreDoors$elements().add(element);
    }
  }
}
