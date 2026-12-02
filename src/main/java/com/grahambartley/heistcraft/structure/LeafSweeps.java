package com.grahambartley.heistcraft.structure;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;

public final class LeafSweeps {

  private LeafSweeps() {}

  public static Box swing(final DoorStructure structure, final int leaf) {
    final int hinge = structure.hingeColumn(leaf);
    final int far =
        leaf == 0 ? structure.leafWidth(0) - 1 : structure.width() - structure.leafWidth(1);
    final int top = structure.height() - 1;
    return Box.enclosing(structure.posAt(hinge, 0), structure.posAt(far, top))
        .union(Box.enclosing(structure.posAt(hinge, 0), structure.openPosAt(far, top)));
  }

  public static Box lowering(final DoorStructure structure) {
    final int last = structure.width() - 1;
    final int top = structure.height() - 1;
    return Box.enclosing(structure.posAt(0, 0), structure.posAt(last, top))
        .union(Box.enclosing(structure.posAt(0, top), structure.openPosAt(last, top)));
  }

  public static Box hatchSwing(final DoorStructure structure, final int leaf) {
    final int hinge = structure.hingeColumn(leaf);
    final int far =
        leaf == 0 ? structure.leafWidth(0) - 1 : structure.width() - structure.leafWidth(1);
    final int last = structure.height() - 1;
    return Box.enclosing(structure.posAt(hinge, 0), structure.posAt(far, last))
        .union(Box.enclosing(structure.posAt(hinge, 0), structure.openPosAt(far, last)));
  }

  public static Box doorway(final DoorStructure structure) {
    return Box.enclosing(
        structure.posAt(0, 0), structure.posAt(structure.width() - 1, structure.height() - 1));
  }

  public static boolean isClear(final ServerWorld world, final Box sweep) {
    return world.getOtherEntities(null, sweep, SlidingDoorClearance::isInTheWay).isEmpty();
  }
}
