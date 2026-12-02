package com.grahambartley.heistcraft.knock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.stream.Stream;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorbellShapesTest {

  private static final double PIXEL = 1.0 / 16.0;

  private static Box pixels(
      final double x1,
      final double y1,
      final double z1,
      final double x2,
      final double y2,
      final double z2) {
    return new Box(x1 * PIXEL, y1 * PIXEL, z1 * PIXEL, x2 * PIXEL, y2 * PIXEL, z2 * PIXEL);
  }

  private static Stream<Arguments> outlines() {
    return Stream.of(
        Arguments.of(BlockFace.WALL, Direction.NORTH, false, pixels(6, 5, 14, 10, 11, 16)),
        Arguments.of(BlockFace.WALL, Direction.NORTH, true, pixels(6, 5, 14.5, 10, 11, 16)),
        Arguments.of(BlockFace.WALL, Direction.SOUTH, false, pixels(6, 5, 0, 10, 11, 2)),
        Arguments.of(BlockFace.WALL, Direction.EAST, false, pixels(0, 5, 6, 2, 11, 10)),
        Arguments.of(BlockFace.WALL, Direction.WEST, false, pixels(14, 5, 6, 16, 11, 10)),
        Arguments.of(BlockFace.FLOOR, Direction.NORTH, false, pixels(6, 0, 5, 10, 2, 11)),
        Arguments.of(BlockFace.FLOOR, Direction.EAST, false, pixels(5, 0, 6, 11, 2, 10)),
        Arguments.of(BlockFace.CEILING, Direction.SOUTH, false, pixels(6, 14, 5, 10, 16, 11)),
        Arguments.of(BlockFace.CEILING, Direction.WEST, true, pixels(5, 14.5, 6, 11, 16, 10)));
  }

  @ParameterizedTest(name = "{0} facing {1}, pressed {2}")
  @MethodSource("outlines")
  @DisplayName("the outline hugs a tall plate against its surface, with the button standing proud")
  void outlineHugsThePlate(
      final BlockFace face, final Direction facing, final boolean pressed, final Box expected) {
    final Box actual = DoorbellShapes.of(face, facing, pressed).getBoundingBox();

    assertEquals(expected.minX, actual.minX, 1.0e-9);
    assertEquals(expected.minY, actual.minY, 1.0e-9);
    assertEquals(expected.minZ, actual.minZ, 1.0e-9);
    assertEquals(expected.maxX, actual.maxX, 1.0e-9);
    assertEquals(expected.maxY, actual.maxY, 1.0e-9);
    assertEquals(expected.maxZ, actual.maxZ, 1.0e-9);
  }
}
