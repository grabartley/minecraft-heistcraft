package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.attachment.AttachmentHolders;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructures;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TrapdoorBlock;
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
    if (world.getBlockState(anchor).getBlock() instanceof TrapdoorBlock) {
      return List.of(anchor);
    }
    return DoorStructures.at(world, anchor)
        .map(DoorStructure::reservedPositions)
        .orElseGet(() -> List.of(anchor, anchor.up()));
  }

  private static BlockPos lowerHalfOf(final ServerWorld world, final BlockPos pos) {
    final BlockState state = world.getBlockState(pos);
    return state.contains(DoorBlock.HALF) && state.get(DoorBlock.HALF) == DoubleBlockHalf.UPPER
        ? pos.down()
        : pos;
  }
}
