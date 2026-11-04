package com.grahambartley.moredoors.client.render;

import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;

public final class CellRebuilds {

  private CellRebuilds() {}

  public static void rebuild(final ClientWorld world, final Set<BlockPos> cells) {
    if (world == null) {
      return;
    }
    for (final BlockPos cell : cells) {
      final BlockState state = world.getBlockState(cell);
      world.updateListeners(cell, state, state, Block.NOTIFY_ALL);
    }
  }
}
