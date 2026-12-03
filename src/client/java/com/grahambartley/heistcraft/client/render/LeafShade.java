package com.grahambartley.heistcraft.client.render;

import net.minecraft.util.math.Direction;

public final class LeafShade {

  private static final int QUARTER = 90;
  private static final int TURNS = 4;

  private LeafShade() {}

  public static Direction turned(final Direction face, final int degrees) {
    if (face.getAxis().isVertical()) {
      return face;
    }
    Direction turned = face;
    for (int i = Math.floorMod(degrees / QUARTER, TURNS); i > 0; i--) {
      turned = turned.rotateYClockwise();
    }
    return turned;
  }
}
