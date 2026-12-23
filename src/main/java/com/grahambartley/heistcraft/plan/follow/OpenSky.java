package com.grahambartley.heistcraft.plan.follow;

import java.util.function.IntBinaryOperator;
import java.util.stream.IntStream;
import net.minecraft.util.math.BlockPos;

final class OpenSky {

  private static final int HEADROOM = 2;
  private static final int REACH = 2;
  private static final int WIDTH = REACH * 2 + 1;
  private static final int MOST_IN_A_SHAFT = 8;

  private OpenSky() {}

  static boolean above(final BlockPos pos, final IntBinaryOperator top) {
    return open(pos, 0, 0, top)
        && IntStream.range(0, WIDTH * WIDTH)
                .filter(cell -> open(pos, cell % WIDTH - REACH, cell / WIDTH - REACH, top))
                .count()
            > MOST_IN_A_SHAFT;
  }

  private static boolean open(
      final BlockPos pos, final int dx, final int dz, final IntBinaryOperator top) {
    return top.applyAsInt(pos.getX() + dx, pos.getZ() + dz) <= pos.getY() + HEADROOM;
  }
}
