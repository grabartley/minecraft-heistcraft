package com.grahambartley.heistcraft.vault.world;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.ColumnPos;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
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
    final Long2ObjectOpenHashMap<VerticalBlockSample> columns = new Long2ObjectOpenHashMap<>();
    return (x, y, z) ->
        columns
            .computeIfAbsent(
                ColumnPos.pack(x, z),
                key ->
                    context
                        .chunkGenerator()
                        .getColumnSample(x, z, context.world(), context.noiseConfig()))
            .getState(y);
  }
}
