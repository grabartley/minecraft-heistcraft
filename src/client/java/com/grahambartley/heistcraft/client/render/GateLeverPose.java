package com.grahambartley.heistcraft.client.render;

import net.minecraft.block.enums.BlockFace;
import net.minecraft.util.math.Direction;

public final class GateLeverPose {

  private static final int QUARTER = 90;

  private GateLeverPose() {}

  public static int xDegrees(final BlockFace face) {
    return switch (face) {
      case FLOOR -> 0;
      case WALL -> QUARTER;
      case CEILING -> 2 * QUARTER;
    };
  }

  public static int yDegrees(final BlockFace face, final Direction facing) {
    final Direction turned = face == BlockFace.CEILING ? facing.getOpposite() : facing;
    return Math.floorMod(turned.getHorizontal() * QUARTER + 2 * QUARTER, 4 * QUARTER);
  }
}
