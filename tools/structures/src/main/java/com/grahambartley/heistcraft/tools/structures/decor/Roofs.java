package com.grahambartley.heistcraft.tools.structures.decor;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;

import com.grahambartley.heistcraft.tools.structures.template.BlockState;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;

public final class Roofs {

  public static final String ROOF_SLOPE = "a roof slope, not a stair anyone is meant to climb";
  private static final List<String> SLOPE_RULES =
      List.of("STAIR_RISE", "STAIR_DEAD_END", "STAIR_HEADROOM");

  private Roofs() {}

  public static void tread(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String facing,
      final String stairs) {
    t.set(x, y, z, BlockState.of(stairs, "facing", facing, "half", "bottom", "shape", "straight"));
    for (final String rule : SLOPE_RULES) {
      t.exempt(x, y, z, rule, ROOF_SLOPE);
    }
  }

  public static int gableX(
      final Template t,
      final int x0,
      final int x1,
      final int z0,
      final int z1,
      final int y,
      final String stairs,
      final String slab,
      final String fill,
      final String fillEnd,
      final int over) {
    final String end = fillEnd != null ? fillEnd : fill;
    int h = 0;
    int a = z0;
    int b = z1;
    while (a < b) {
      for (int x = x0 - over; x <= x1 + over; x++) {
        tread(t, x, y + h, a, "south", stairs);
        tread(t, x, y + h, b, "north", stairs);
      }
      if (a + 1 <= b - 1) {
        for (int z = a + 1; z < b; z++) {
          t.set(x0, y + h, z, end);
          t.set(x1, y + h, z, end);
          for (int x = x0 + 1; x < x1; x++) {
            t.set(x, y + h, z, AIR);
          }
        }
      }
      a++;
      b--;
      h++;
    }
    if (a == b) {
      for (int x = x0 - over; x <= x1 + over; x++) {
        t.set(x, y + h, a, BlockState.of(slab, "type", "bottom"));
      }
    }
    return y + h;
  }

  public static int gableZ(
      final Template t,
      final int x0,
      final int x1,
      final int z0,
      final int z1,
      final int y,
      final String stairs,
      final String slab,
      final String fill,
      final String fillEnd,
      final int over) {
    final String end = fillEnd != null ? fillEnd : fill;
    int h = 0;
    int a = x0;
    int b = x1;
    while (a < b) {
      for (int z = z0 - over; z <= z1 + over; z++) {
        tread(t, a, y + h, z, "east", stairs);
        tread(t, b, y + h, z, "west", stairs);
      }
      for (int x = a + 1; x < b; x++) {
        t.set(x, y + h, z0, end);
        t.set(x, y + h, z1, end);
        for (int z = z0 + 1; z < z1; z++) {
          t.set(x, y + h, z, AIR);
        }
      }
      a++;
      b--;
      h++;
    }
    if (a == b) {
      for (int z = z0 - over; z <= z1 + over; z++) {
        t.set(a, y + h, z, BlockState.of(slab, "type", "bottom"));
      }
    }
    return y + h;
  }
}
