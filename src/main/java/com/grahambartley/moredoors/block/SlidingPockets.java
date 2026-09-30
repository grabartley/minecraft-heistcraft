package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.frame.DoorOrientation;
import com.grahambartley.moredoors.structure.DoorHinges;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;

public final class SlidingPockets {

  private SlidingPockets() {}

  public static Direction pocketDirection(final BlockState state) {
    return pocketDirection(state.get(DoorBlock.FACING), state.get(DoorBlock.HINGE));
  }

  public static Direction pocketDirection(final Direction facing, final DoorHinge hinge) {
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    return hinge == DoorHinges.hingedAtFirstColumn(facing)
        ? widthDirection.getOpposite()
        : widthDirection;
  }
}
