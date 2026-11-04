package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.structure.DoorSwing;
import com.grahambartley.moredoors.structure.DoorTravelTime;
import com.grahambartley.moredoors.structure.LeafHinge;
import com.grahambartley.moredoors.structure.SwingCell;
import com.grahambartley.moredoors.structure.SwingLeaf;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class SaloonSwings {

  public static final float OPEN_DEGREES = 45.0f;
  private static final Vec3d CENTRE = new Vec3d(0.5, 0.0, 0.5);
  private static final float MODEL_TURN_FROM_EAST = 90.0f;
  private static final float WHOLE_TURN = 360.0f;
  private static final int HEIGHT = 2;

  private SaloonSwings() {}

  public static DoorSwing between(
      final BlockState lower,
      final BlockPos lowerPos,
      final SaloonSwing from,
      final SaloonSwing to,
      final long tick) {
    final DoorHinge hinge = lower.get(DoorBlock.HINGE);
    final BlockState resting =
        lower.with(SaloonDoorBlock.SWING, SaloonSwing.RESTING).with(DoorBlock.OPEN, false);
    final List<SwingCell> cells =
        List.of(
            new SwingCell(lowerPos, lowerPos, resting.with(DoorBlock.HALF, DoubleBlockHalf.LOWER)),
            new SwingCell(
                lowerPos.up(), lowerPos.up(), resting.with(DoorBlock.HALF, DoubleBlockHalf.UPPER)));
    return new DoorSwing(
        lowerPos,
        tick,
        List.of(
            new SwingLeaf(
                pivot(lower.get(DoorBlock.FACING), hinge),
                Direction.Axis.Y,
                degrees(hinge, from),
                degrees(hinge, to),
                DoorTravelTime.swingTicks(1, HEIGHT),
                cells)));
  }

  public static float degrees(final DoorHinge hinge, final SaloonSwing swing) {
    final float forward = hinge == DoorHinge.LEFT ? OPEN_DEGREES : -OPEN_DEGREES;
    return switch (swing) {
      case RESTING -> 0.0f;
      case FORWARD -> forward;
      case BACK -> -forward;
    };
  }

  public static Vec3d pivot(final Direction facing, final DoorHinge hinge) {
    final Vec3d inModel = new Vec3d(0.5, 0.0, hinge == DoorHinge.LEFT ? 0.0 : 1.0);
    final float modelTurn = (facing.asRotation() + MODEL_TURN_FROM_EAST) % WHOLE_TURN;
    return LeafHinge.turned(inModel.subtract(CENTRE), Direction.Axis.Y, -modelTurn).add(CENTRE);
  }
}
