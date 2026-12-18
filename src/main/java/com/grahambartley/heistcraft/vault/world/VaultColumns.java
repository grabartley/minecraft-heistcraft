package com.grahambartley.heistcraft.vault.world;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.ColumnPos;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.world.gen.structure.Structure;

@FunctionalInterface
public interface VaultColumns {

  BlockState at(int x, int y, int z);

  default VaultStepPlan.Cell cell(final int x, final int y, final int z) {
    final BlockState state = at(x, y, z);
    if (!state.getFluidState().isEmpty()) {
      return VaultStepPlan.Cell.FLUID;
    }
    return state.isAir() ? VaultStepPlan.Cell.OPEN : VaultStepPlan.Cell.SOLID;
  }

  static VaultColumns of(final Structure.Context context) {
    return of(context.chunkGenerator(), context.world(), context.noiseConfig());
  }

  static VaultColumns of(
      final ChunkGenerator generator, final HeightLimitView world, final NoiseConfig noise) {
    final Long2ObjectOpenHashMap<VerticalBlockSample> columns = new Long2ObjectOpenHashMap<>();
    return (x, y, z) ->
        columns
            .computeIfAbsent(
                ColumnPos.pack(x, z), key -> generator.getColumnSample(x, z, world, noise))
            .getState(y);
  }
}
