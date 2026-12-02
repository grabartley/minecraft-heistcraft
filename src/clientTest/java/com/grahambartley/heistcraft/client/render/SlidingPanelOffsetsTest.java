package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.structure.DoorMotion;
import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SlidingPanelOffsetsTest {

  private static Stream<Arguments> slides() {
    return Stream.of(
        Arguments.of(Direction.NORTH, DoorMotion.SLIDE_TOWARD_FIRST, new Vec3d(-1.5, 0, 0)),
        Arguments.of(Direction.NORTH, DoorMotion.SLIDE_TOWARD_LAST, new Vec3d(1.5, 0, 0)),
        Arguments.of(Direction.EAST, DoorMotion.SLIDE_TOWARD_FIRST, new Vec3d(0, 0, -1.5)),
        Arguments.of(Direction.WEST, DoorMotion.SLIDE_TOWARD_LAST, new Vec3d(0, 0, 1.5)));
  }

  @ParameterizedTest(name = "facing {0}, {1}")
  @MethodSource("slides")
  @DisplayName("the panel is drawn moved toward its pocket by its offset, and never up or out")
  void thePanelMovesTowardItsPocket(
      final Direction facing, final DoorMotion motion, final Vec3d expected) {
    final DoorStructure structure = new DoorStructure(BlockPos.ORIGIN, facing, 2, 2, 2, motion);

    assertEquals(expected, SlidingPanelOffsets.slide(structure, 0, 1.5));
  }

  @Test
  @DisplayName("a rising panel is drawn moved straight up by its offset")
  void aRisingPanelMovesUp() {
    final DoorStructure structure =
        new DoorStructure(BlockPos.ORIGIN, Direction.SOUTH, 3, 2, 3, DoorMotion.RISE);

    assertEquals(new Vec3d(0, 1.5, 0), SlidingPanelOffsets.slide(structure, 0, 1.5));
  }

  @Test
  @DisplayName("each half of a parting panel is drawn moved toward its own side")
  void eachHalfOfAPartingPanelMovesToItsOwnSide() {
    final DoorStructure structure =
        new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 4, 2, 4, DoorMotion.PART);

    assertEquals(new Vec3d(-0.75, 0, 0), SlidingPanelOffsets.slide(structure, 1, 0.75));
    assertEquals(new Vec3d(0.75, 0, 0), SlidingPanelOffsets.slide(structure, 2, 0.75));
  }

  @Test
  @DisplayName("with no world to read, a lock is drawn where it would be on a shut door")
  void noWorldMeansNoSlide() {
    assertEquals(Vec3d.ZERO, SlidingPanelOffsets.at(null, BlockPos.ORIGIN, 0.0));
  }
}
