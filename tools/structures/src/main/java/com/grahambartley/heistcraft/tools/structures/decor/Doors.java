package com.grahambartley.heistcraft.tools.structures.decor;

import com.grahambartley.heistcraft.tools.structures.template.BlockState;
import com.grahambartley.heistcraft.tools.structures.template.Template;

public final class Doors {

  private Doors() {}

  public static void door(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String block,
      final String facing) {
    door(t, x, y, z, block, facing, "left");
  }

  public static void door(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String block,
      final String facing,
      final String hinge) {
    t.set(x, y, z, half(block, facing, hinge, "lower"));
    t.set(x, y + 1, z, half(block, facing, hinge, "upper"));
  }

  public static void pair(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String block,
      final String facing) {
    final boolean lowLeft = facing.equals("north") || facing.equals("east");
    final boolean alongX = facing.equals("north") || facing.equals("south");
    final int dx = alongX ? 1 : 0;
    final int dz = alongX ? 0 : 1;
    door(t, x, y, z, block, facing, lowLeft ? "left" : "right");
    door(t, x + dx, y, z + dz, block, facing, lowLeft ? "right" : "left");
  }

  private static String half(
      final String block, final String facing, final String hinge, final String half) {
    return BlockState.of(
        block, "facing", facing, "half", half, "hinge", hinge, "open", "false", "powered", "false");
  }
}
