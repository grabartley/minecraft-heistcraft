package com.grahambartley.heistcraft.vault.world;

import java.util.List;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.chunk.placement.StructurePlacement.ExclusionZone;
import net.minecraft.world.gen.chunk.placement.StructurePlacementCalculator;
import net.minecraft.world.gen.structure.Structure.Context;

final class VaultClearance {

  private VaultClearance() {}

  static boolean isClearOf(final List<ExclusionZone> zones, final Context context) {
    if (zones.isEmpty()) {
      return true;
    }
    final StructurePlacementCalculator calculator =
        context
            .chunkGenerator()
            .createStructurePlacementCalculator(
                context.dynamicRegistryManager().getWrapperOrThrow(RegistryKeys.STRUCTURE_SET),
                context.noiseConfig(),
                context.seed());
    return isClearOf(zones, calculator, context.chunkPos());
  }

  static boolean isClearOf(
      final List<ExclusionZone> zones,
      final StructurePlacementCalculator calculator,
      final ChunkPos chunk) {
    return zones.stream()
        .noneMatch(
            zone -> calculator.canGenerate(zone.otherSet(), chunk.x, chunk.z, zone.chunkCount()));
  }
}
