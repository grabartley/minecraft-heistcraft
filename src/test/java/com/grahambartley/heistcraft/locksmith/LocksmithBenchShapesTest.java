package com.grahambartley.heistcraft.locksmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LocksmithBenchShapesTest {

  private static final double SCALE = 16.0;

  private static boolean holds(
      final Direction facing, final double x, final double y, final double z) {
    return LocksmithBenchShapes.of(facing).getBoundingBoxes().stream()
        .anyMatch(box -> box.contains(x / SCALE, y / SCALE, z / SCALE));
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("every facing fills the block to its full height")
  void fillsTheBlock(final Direction facing) {
    final Box bounds = LocksmithBenchShapes.of(facing).getBoundingBox();

    assertEquals(new Box(0, 0, 0, 1, 1, 1), bounds);
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "NORTH,12,14,4,8,15,14",
    "SOUTH,4,14,12,8,15,2",
    "EAST,12,14,12,2,15,8",
    "WEST,4,14,4,14,15,8"
  })
  @DisplayName("the vise stands at the front and the rack at the back as the bench turns")
  void turnsWithTheBench(
      final Direction facing,
      final double viseX,
      final double viseY,
      final double viseZ,
      final double rackX,
      final double rackY,
      final double rackZ) {
    assertTrue(holds(facing, viseX, viseY, viseZ));
    assertTrue(holds(facing, rackX, rackY, rackZ));
  }
}
