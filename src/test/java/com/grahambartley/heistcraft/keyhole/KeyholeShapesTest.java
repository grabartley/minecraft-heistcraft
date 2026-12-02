package com.grahambartley.heistcraft.keyhole;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class KeyholeShapesTest {

  private static final double SCALE = 16.0;

  @ParameterizedTest(name = "{0} {1}")
  @CsvSource({
    "FLOOR,NORTH,5,0,3,11,2,13",
    "FLOOR,EAST,3,0,5,13,2,11",
    "CEILING,SOUTH,5,14,3,11,16,13",
    "CEILING,WEST,3,14,5,13,16,11",
    "WALL,NORTH,5,3,14,11,13,16",
    "WALL,SOUTH,5,3,0,11,13,2",
    "WALL,EAST,0,3,5,2,13,11",
    "WALL,WEST,14,3,5,16,13,11"
  })
  @DisplayName("the plate lies flat against what it is mounted on")
  void plateLiesFlat(
      final BlockFace face,
      final Direction facing,
      final double minX,
      final double minY,
      final double minZ,
      final double maxX,
      final double maxY,
      final double maxZ) {
    assertEquals(
        new Box(minX / SCALE, minY / SCALE, minZ / SCALE, maxX / SCALE, maxY / SCALE, maxZ / SCALE),
        KeyholeShapes.of(face, facing).getBoundingBox());
  }
}
