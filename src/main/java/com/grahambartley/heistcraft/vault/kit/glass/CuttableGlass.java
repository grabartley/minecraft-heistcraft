package com.grahambartley.heistcraft.vault.kit.glass;

import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public interface CuttableGlass {

  int ticksToCutGlass(BlockState state);

  boolean cutGlassOpen(
      ServerWorld world, BlockPos pos, BlockState state, ServerPlayerEntity cutter);
}
