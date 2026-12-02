package com.grahambartley.heistcraft.tools.structures.decor;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;

import com.grahambartley.heistcraft.tools.structures.template.BlockState;
import com.grahambartley.heistcraft.tools.structures.template.Template;

public final class Stairs {

  public record SpiralEnd(int cornerX, int cornerZ, int y) {}

  private record Run(int startX, int startZ, int dx, int dz, String facing, int nextX, int nextZ) {}

  private static final Run[] RUNS = {
    new Run(2, 0, 1, 0, "west", 5, 0),
    new Run(5, 2, 0, 1, "north", 5, 5),
    new Run(4, 5, -1, 0, "east", 0, 5),
    new Run(0, 4, 0, -1, "south", 0, 0)
  };

  private Stairs() {}

  public static void flight(
      final Template t,
      final int x,
      final int y,
      final int z,
      final int dx,
      final int dz,
      final int n,
      final String block) {
    flight(t, x, y, z, dx, dz, n, block, 1, 0, 1, null, 3, null);
  }

  public static void flight(
      final Template t,
      final int x,
      final int y,
      final int z,
      final int dx,
      final int dz,
      final int n,
      final String block,
      final int width,
      final int wx,
      final int wz,
      final String facing,
      final int clear,
      final String fill) {
    final String face = facing != null ? facing : facingFor(dx, dz);
    for (int k = 0; k < n; k++) {
      for (int w = 0; w < width; w++) {
        final int cx = x + dx * k + wx * w;
        final int cy = y - k;
        final int cz = z + dz * k + wz * w;
        if (t.inside(cx, cy, cz)) {
          t.set(
              cx,
              cy,
              cz,
              BlockState.of(block, "facing", face, "half", "bottom", "shape", "straight"));
          for (int up = 1; up <= clear; up++) {
            if (t.inside(cx, cy + up, cz)) {
              t.set(cx, cy + up, cz, AIR);
            }
          }
          if (fill != null && t.inside(cx, cy - 1, cz)) {
            t.set(cx, cy - 1, cz, fill);
          }
        }
      }
    }
  }

  public static SpiralEnd spiral(
      final Template t,
      final int ox,
      final int oz,
      final int startY,
      final int sides,
      final String stairs,
      final String landing) {
    return spiral(t, ox, oz, startY, sides, stairs, landing, 0);
  }

  public static SpiralEnd spiral(
      final Template t,
      final int ox,
      final int oz,
      final int startY,
      final int sides,
      final String stairs,
      final String landing,
      final int dy) {
    int y = startY;
    int cornerX = 0;
    int cornerZ = 0;
    land(t, ox, oz, 0, 0, y, landing, dy);
    for (int i = 0; i < sides; i++) {
      final Run run = RUNS[i % 4];
      final int wx = run.dx != 0 ? 0 : 1;
      final int wz = run.dx != 0 ? 1 : 0;
      for (int k = 0; k < 3; k++) {
        for (int w = 0; w < 2; w++) {
          put(
              t,
              ox + run.startX + run.dx * k + wx * w,
              y - k,
              oz + run.startZ + run.dz * k + wz * w,
              BlockState.of(stairs, "facing", run.facing, "half", "bottom", "shape", "straight"),
              dy);
        }
      }
      y -= 3;
      land(t, ox, oz, run.nextX, run.nextZ, y, landing, dy);
      cornerX = run.nextX;
      cornerZ = run.nextZ;
    }
    return new SpiralEnd(cornerX, cornerZ, y);
  }

  private static void land(
      final Template t,
      final int ox,
      final int oz,
      final int cx,
      final int cz,
      final int y,
      final String landing,
      final int dy) {
    for (int a = 0; a < 2; a++) {
      for (int b = 0; b < 2; b++) {
        put(t, ox + cx + a, y, oz + cz + b, landing, dy);
      }
    }
  }

  private static void put(
      final Template t, final int x, final int y, final int z, final String state, final int dy) {
    if (t.inside(x, y + dy, z)) {
      t.set(x, y + dy, z, state);
    }
  }

  private static String facingFor(final int dx, final int dz) {
    if (dx == 1 && dz == 0) {
      return "west";
    }
    if (dx == -1 && dz == 0) {
      return "east";
    }
    if (dx == 0 && dz == 1) {
      return "north";
    }
    if (dx == 0 && dz == -1) {
      return "south";
    }
    throw new IllegalArgumentException("A stair flight runs along one axis: " + dx + "," + dz);
  }
}
