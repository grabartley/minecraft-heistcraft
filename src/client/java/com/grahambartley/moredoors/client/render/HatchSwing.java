package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.hatch.HatchSwings;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.LeafHinge;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class HatchSwing {

  private HatchSwing() {}

  public static List<LeafSwing> of(final DoorStructure structure) {
    final List<LeafSwing> leaves = new ArrayList<>(2);
    final int count = structure.isDouble() ? 2 : 1;
    for (int leaf = 0; leaf < count; leaf++) {
      leaves.add(ofLeaf(structure, leaf));
    }
    return leaves;
  }

  private static LeafSwing ofLeaf(final DoorStructure structure, final int leaf) {
    final Direction columns = leaf == 0 ? structure.facing() : structure.facing().getOpposite();
    final Vec3d pivot = HatchSwings.pivot(structure, leaf);
    final Direction.Axis axis = columns.rotateYClockwise().getAxis();
    final Vec3d lying = Vec3d.of(columns.getVector());
    final float degrees =
        LeafHinge.turned(lying, axis, LeafHinge.QUARTER_TURN).getY() > 0.0
            ? LeafHinge.QUARTER_TURN
            : -LeafHinge.QUARTER_TURN;
    return new LeafSwing(pivot, axis, degrees, structure.leafWidth(leaf));
  }
}
