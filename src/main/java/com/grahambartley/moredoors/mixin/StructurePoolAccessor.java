package com.grahambartley.moredoors.mixin;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(StructurePool.class)
public interface StructurePoolAccessor {

  @Accessor("elements")
  ObjectArrayList<StructurePoolElement> moreDoors$elements();

  @Accessor("elementCounts")
  List<Pair<StructurePoolElement, Integer>> moreDoors$elementCounts();

  @Mutable
  @Accessor("elementCounts")
  void moreDoors$setElementCounts(List<Pair<StructurePoolElement, Integer>> counts);
}
