package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.template.Facing;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class CabinFrame {

  private CabinFrame() {}

  static void walls(
      final Template t,
      final WaystationPalette p,
      final int x0,
      final int x1,
      final int z0,
      final int z1,
      final int y0,
      final int y1) {
    final String post = of(p.log(), "axis", "y");
    t.fill(x0, y0, z0, x1, y1, z1, of(p.planks()));
    t.air(x0 + 1, y0, z0 + 1, x1 - 1, y1, z1 - 1);
    for (final int[] corner : new int[][] {{x0, z0}, {x1, z0}, {x0, z1}, {x1, z1}}) {
      t.fill(corner[0], y0, corner[1], corner[0], y1, corner[1], post);
    }
    for (int x = x0; x < x1 + 1; x += 4) {
      t.fill(x, y0, z0, x, y1, z0, post);
      t.fill(x, y0, z1, x, y1, z1, post);
    }
    final String beamX = of(p.log(), "axis", "x");
    final String beamZ = of(p.log(), "axis", "z");
    t.fill(x0, y0, z0, x1, y0, z0, beamX);
    t.fill(x0, y0, z1, x1, y0, z1, beamX);
    t.fill(x0, y1, z0, x1, y1, z0, beamX);
    t.fill(x0, y1, z1, x1, y1, z1, beamX);
    t.fill(x0, y1, z0, x0, y1, z1, beamZ);
    t.fill(x1, y1, z0, x1, y1, z1, beamZ);
  }

  static void window(
      final Template t,
      final int x,
      final int y,
      final int z,
      final String along,
      final String trap,
      final String out) {
    t.fill(x, y, z, x, y + 1, z, of("glass_pane"));
    if (trap == null || trap.isEmpty()) {
      return;
    }
    final Pos d = Facing.STEP.get(out);
    final String s1 = along.equals("x") ? "west" : "north";
    final String s2 = along.equals("x") ? "east" : "south";
    final Pos a = Facing.STEP.get(s1);
    final Pos b = Facing.STEP.get(s2);
    t.set(
        x + d.x() + a.x(),
        y + 1,
        z + d.z() + a.z(),
        of(trap, "facing", s1, "half", "top", "open", "true"));
    t.set(
        x + d.x() + b.x(),
        y + 1,
        z + d.z() + b.z(),
        of(trap, "facing", s2, "half", "top", "open", "true"));
  }
}
