package com.grahambartley.moredoors.gate;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GateLeverShapesTest {

  private static final double SCALE = 16.0;

  @ParameterizedTest(name = "{0} {1}")
  @CsvSource({
    "FLOOR,NORTH,4,0,2,12,10,14",
    "FLOOR,EAST,2,0,4,14,10,12",
    "CEILING,SOUTH,4,6,2,12,16,14",
    "CEILING,WEST,2,6,4,14,16,12",
    "WALL,NORTH,4,2,6,12,14,16",
    "WALL,SOUTH,4,2,0,12,14,10",
    "WALL,EAST,0,2,4,10,14,12",
    "WALL,WEST,6,2,4,16,14,12"
  })
  @DisplayName("the outline hugs the surface the lever is mounted on")
  void outlineSitsOnItsSurface(
      final BlockFace face,
      final Direction facing,
      final double minX,
      final double minY,
      final double minZ,
      final double maxX,
      final double maxY,
      final double maxZ) {
    final Box box = GateLeverShapes.of(face, facing).getBoundingBox();

    assertEquals(
        new Box(minX / SCALE, minY / SCALE, minZ / SCALE, maxX / SCALE, maxY / SCALE, maxZ / SCALE),
        box);
  }
}
