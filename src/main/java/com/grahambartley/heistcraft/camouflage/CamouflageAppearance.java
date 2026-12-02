package com.grahambartley.heistcraft.camouflage;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;

public final class CamouflageAppearance {

  private static volatile Function<BlockPos, Optional<BlockState>> clientLooks =
      pos -> Optional.empty();

  private CamouflageAppearance() {}

  public static void useClientLooks(final Function<BlockPos, Optional<BlockState>> looks) {
    clientLooks = looks;
  }

  public static Optional<BlockState> at(final BlockRenderView view, final BlockPos pos) {
    return view instanceof ServerWorld world
        ? CamouflageLooks.lookAt(world, pos)
        : clientLooks.apply(pos);
  }
}
