package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.structure.DoorMotion;
import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HatchSwingTest {

  private static final double CLOSE = 1.0e-5;

  private static Vec3d centre(final DoorStructure hatch, final BlockPos cell) {
    return Vec3d.ofCenter(cell.subtract(hatch.origin()));
  }

  @ParameterizedTest
  @CsvSource({
    "EAST, 3, 2, 3", "SOUTH, 3, 2, 3", "WEST, 3, 2, 3", "NORTH, 3, 2, 3",
    "EAST, 4, 3, 2", "SOUTH, 4, 3, 2", "WEST, 4, 3, 2", "NORTH, 4, 3, 2",
    "EAST, 1, 1, 1", "NORTH, 2, 1, 1"
  })
  @DisplayName("turning a leaf a quarter lands every cell where the structure says it stands")
  void landsWhereTheStructureSays(
      final Direction facing, final int width, final int rows, final int leftLeaf) {
    final DoorStructure hatch =
        new DoorStructure(BlockPos.ORIGIN, facing, width, rows, leftLeaf, DoorMotion.HATCH);
    final List<LeafSwing> leaves = HatchSwing.of(hatch);
    for (int column = 0; column < width; column++) {
      final LeafSwing leaf = leaves.get(hatch.leafOf(column));
      for (int row = 0; row < rows; row++) {
        final Vec3d turned = leaf.swing(centre(hatch, hatch.posAt(column, row)), 1.0);
        final Vec3d wanted = centre(hatch, hatch.openPosAt(column, row));
        assertEquals(wanted.x, turned.x, CLOSE);
        assertEquals(wanted.y, turned.y, CLOSE);
        assertEquals(wanted.z, turned.z, CLOSE);
      }
    }
  }
}
