package com.grahambartley.heistcraft.structure;

import com.grahambartley.heistcraft.frame.Opening;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class SlidingDoorLayout {

  private SlidingDoorLayout() {}

  public static DoorStructure plan(
      final ServerWorld world, final Opening opening, final BlockPos clicked) {
    final List<DoorMotion> preferred =
        preferredMotions(columnOf(opening, clicked), opening.width());
    for (final DoorMotion motion : preferred) {
      final DoorStructure candidate = structureFor(opening, motion);
      if (hasWallFor(world, candidate)) {
        return candidate;
      }
    }
    return structureFor(opening, preferred.get(0));
  }

  public static List<DoorMotion> preferredMotions(final int clickedColumn, final int width) {
    return clickedColumn * 2 > width - 1
        ? List.of(DoorMotion.SLIDE_TOWARD_LAST, DoorMotion.SLIDE_TOWARD_FIRST)
        : List.of(DoorMotion.SLIDE_TOWARD_FIRST, DoorMotion.SLIDE_TOWARD_LAST);
  }

  public static DoorStructure structureFor(final Opening opening, final DoorMotion motion) {
    return new DoorStructure(
        opening.origin(),
        opening.facing(),
        opening.width(),
        opening.height(),
        opening.width(),
        motion);
  }

  public static boolean hasWallFor(final ServerWorld world, final DoorStructure structure) {
    for (final BlockPos pos : structure.pocketPositions()) {
      final BlockState state = world.getBlockState(pos);
      if (!state.isSolidBlock(world, pos) || state.getBlock() instanceof DoorBlock) {
        return false;
      }
    }
    return true;
  }

  private static int columnOf(final Opening opening, final BlockPos clicked) {
    final Direction widthDirection = opening.widthDirection();
    final BlockPos along = clicked.subtract(opening.origin());
    return along.getX() * widthDirection.getOffsetX() + along.getZ() * widthDirection.getOffsetZ();
  }
}
