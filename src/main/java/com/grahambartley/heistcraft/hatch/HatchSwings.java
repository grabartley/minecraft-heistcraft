package com.grahambartley.heistcraft.hatch;

import com.grahambartley.heistcraft.structure.DoorStructure;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class HatchSwings {

  private static final float QUARTER_TURNS_TO_EAST = 270.0f;

  private HatchSwings() {}

  public static float yawDegrees(final Direction columns) {
    return QUARTER_TURNS_TO_EAST - columns.asRotation();
  }

  public static Vec3d pivot(final DoorStructure structure, final int leaf) {
    final Direction columns = leaf == 0 ? structure.facing() : structure.facing().getOpposite();
    final BlockPos hinge = structure.posAt(structure.hingeColumn(leaf), 0);
    final Vec3d centre = Vec3d.ofCenter(hinge.subtract(structure.origin()));
    return centre.add(Vec3d.of(columns.getVector()).multiply(-0.5)).add(0.0, 0.5, 0.0);
  }
}
