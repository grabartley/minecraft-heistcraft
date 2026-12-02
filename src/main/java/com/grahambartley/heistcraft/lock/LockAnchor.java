package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.attachment.AttachmentHolders;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructures;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class LockAnchor {

  private LockAnchor() {}

  public static Optional<BlockPos> of(final ServerWorld world, final BlockPos pos) {
    if (world == null
        || pos == null
        || !AttachmentHolders.holds(world.getBlockState(pos).getBlock())) {
      return Optional.empty();
    }
    return DoorStructures.at(world, pos)
        .map(DoorStructure::origin)
        .or(() -> Optional.of(lowerHalfOf(world, pos)));
  }

  public static List<BlockPos> cellsOf(final ServerWorld world, final BlockPos anchor) {
    if (world == null || anchor == null) {
      return List.of();
    }
    return DoorStructures.at(world, anchor)
        .map(DoorStructure::reservedPositions)
        .orElseGet(
            () ->
                world.getBlockState(anchor).contains(DoorBlock.HALF)
                    ? List.of(anchor, anchor.up())
                    : List.of(anchor));
  }

  private static BlockPos lowerHalfOf(final ServerWorld world, final BlockPos pos) {
    final BlockState state = world.getBlockState(pos);
    return state.contains(DoorBlock.HALF) && state.get(DoorBlock.HALF) == DoubleBlockHalf.UPPER
        ? pos.down()
        : pos;
  }
}
