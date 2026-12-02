package com.grahambartley.heistcraft.camouflage;

import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.Optional;
import net.minecraft.util.math.BlockPos;

record CellOf(int column, int row) {

  static Optional<CellOf> pos(final DoorStructure structure, final BlockPos pos) {
    for (int column = 0; column < structure.width(); column++) {
      for (int row = 0; row < structure.height(); row++) {
        if (structure.posAt(column, row).equals(pos)
            || structure.openPosAt(column, row).equals(pos)) {
          return Optional.of(new CellOf(column, row));
        }
      }
    }
    return Optional.empty();
  }
}
