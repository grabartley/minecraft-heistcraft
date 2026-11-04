package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;
import net.minecraft.block.DoorBlock;

public final class DoorSwings {

  private DoorSwings() {}

  public static DoorSwing between(
      final BaseDoorBlock block,
      final DoorStructure structure,
      final IntPredicate wasOpen,
      final IntPredicate nowOpen,
      final long tick) {
    final List<SwingLeaf> leaves = new ArrayList<>(4);
    for (final boolean opening : new boolean[] {true, false}) {
      final List<Integer> rows = new ArrayList<>(structure.height());
      for (int row = 0; row < structure.height(); row++) {
        if (wasOpen.test(row) != nowOpen.test(row) && nowOpen.test(row) == opening) {
          rows.add(row);
        }
      }
      if (rows.isEmpty()) {
        continue;
      }
      final int leafCount = structure.isDouble() ? 2 : 1;
      for (int leaf = 0; leaf < leafCount; leaf++) {
        leaves.add(leafSwing(block, structure, leaf, rows, opening));
      }
    }
    return new DoorSwing(structure.origin(), tick, leaves);
  }

  private static SwingLeaf leafSwing(
      final BaseDoorBlock block,
      final DoorStructure structure,
      final int leaf,
      final List<Integer> rows,
      final boolean opening) {
    final LeafHinge hinge = LeafHinge.of(block, structure, leaf);
    final List<SwingCell> cells = new ArrayList<>();
    for (int column = 0; column < structure.width(); column++) {
      if (structure.leafOf(column) != leaf) {
        continue;
      }
      for (final int row : rows) {
        cells.add(
            new SwingCell(
                structure.posAt(column, row),
                structure.cellPos(column, row, opening),
                block.closedCell(structure, column, row).with(DoorBlock.OPEN, false)));
      }
    }
    final float open = hinge.degreesWhenOpen();
    return new SwingLeaf(
        hinge.pivot(),
        hinge.axis(),
        opening ? 0.0f : open,
        opening ? open : 0.0f,
        DoorTravelTime.swingTicks(structure.leafWidth(leaf), rows.size()),
        cells);
  }
}
