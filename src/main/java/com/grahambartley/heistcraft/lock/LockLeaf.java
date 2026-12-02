package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.block.PartingDoorBlock;
import com.grahambartley.heistcraft.block.SaloonDoorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

public final class LockLeaf {

  public static final int LONGEST_SCAN = 64;

  private LockLeaf() {}

  public static int widthAt(final BlockView world, final BlockPos anchor) {
    if (world == null || anchor == null) {
      return 0;
    }
    final BlockState state = world.getBlockState(anchor);
    if (!(state.getBlock() instanceof DoorBlock) || state.getBlock() instanceof SaloonDoorBlock) {
      return 0;
    }
    final Direction opening =
        LockPlacement.openingDirection(state.get(DoorBlock.FACING), state.get(DoorBlock.HINGE));
    int width = 1;
    while (width < LONGEST_SCAN
        && continuesLeaf(state, world.getBlockState(anchor.offset(opening, width)))) {
      width++;
    }
    return width;
  }

  static boolean continuesLeaf(final BlockState leaf, final BlockState next) {
    return next.getBlock() == leaf.getBlock()
        && next.get(DoorBlock.FACING) == leaf.get(DoorBlock.FACING)
        && (next.get(DoorBlock.HINGE) == leaf.get(DoorBlock.HINGE)
            || leaf.getBlock() instanceof PartingDoorBlock)
        && next.get(DoorBlock.HALF) == leaf.get(DoorBlock.HALF);
  }
}
