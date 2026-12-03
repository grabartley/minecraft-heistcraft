package com.grahambartley.heistcraft.client.render;

import net.minecraft.util.math.Direction;

public final class LeafShade {

  private static final int QUARTER = 90;
  private static final int TURNS = 4;

  public static final int WHITE = 0xFFFFFF;
  public static final int RED = 16;
  public static final int GREEN = 8;
  public static final int BLUE = 0;
  private static final float FULL = 255.0f;

  private LeafShade() {}

  public static float channel(final int colour, final int shift) {
    return ((colour >> shift) & 0xFF) / FULL;
  }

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
