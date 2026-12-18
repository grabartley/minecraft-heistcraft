package com.grahambartley.heistcraft.vault.world;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.ColumnPos;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.structure.Structure;

@FunctionalInterface
public interface VaultBlocks {

  BlockState at(int x, int y, int z);

  default VaultSiting.Solid solid() {
    return (x, y, z) -> {
      final BlockState state = at(x, y, z);
      return !state.isAir() && state.getFluidState().isEmpty();
    };
  }

  static VaultBlocks of(final Structure.Context context) {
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
