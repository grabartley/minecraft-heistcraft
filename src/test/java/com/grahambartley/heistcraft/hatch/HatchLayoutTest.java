package com.grahambartley.heistcraft.hatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class HatchLayoutTest {

  private static final BlockPos CORNER = new BlockPos(10, 64, 20);

  static Stream<Arguments> everySizeAndFacing() {
    return IntStream.rangeClosed(1, 5)
        .boxed()
        .flatMap(
            x ->
                IntStream.rangeClosed(1, 5)
                    .boxed()
                    .flatMap(
                        z ->
                            Direction.Type.HORIZONTAL.stream()
                                .flatMap(
                                    facing ->
                                        Stream.of(
                                            Arguments.of(x, z, facing, true),
                                            Arguments.of(x, z, facing, false)))));
  }

  @ParameterizedTest
  @MethodSource("everySizeAndFacing")
  @DisplayName("a structure covers exactly the opening")
  void coversTheOpening(
      final int sizeX, final int sizeZ, final Direction facing, final boolean splitting) {
    final Set<BlockPos> wanted = new HashSet<>();
    for (int x = 0; x < sizeX; x++) {
      for (int z = 0; z < sizeZ; z++) {
        wanted.add(CORNER.add(x, 0, z));
      }
    }

    final DoorStructure hatch =
        HatchLayout.structureFor(new HatchOpening(CORNER, sizeX, sizeZ), facing, splitting);

    assertEquals(wanted, new HashSet<>(hatch.positions()));
  }

  @ParameterizedTest
  @CsvSource({
    "1, 1, false",
    "2, 1, true",
    "1, 2, true",
    "2, 2, true",
    "3, 1, false",
    "4, 3, true",
    "3, 4, true",
    "5, 4, false",
    "4, 5, false",
    "5, 5, false",
    "4, 4, true"
  })
  @DisplayName("an even longer side splits and an odd one does not")
  void splitsOnTheLongerSide(final int sizeX, final int sizeZ, final boolean splits) {
    assertEquals(
        splits,
        HatchLayout.structureFor(new HatchOpening(CORNER, sizeX, sizeZ), Direction.NORTH, true)
            .isDouble());
  }

  @ParameterizedTest
  @CsvSource({"2, 2", "4, 4", "4, 2"})
  @DisplayName("sneaking or the setting keeps one leaf")
  void staysOneLeafWithoutSplitting(final int sizeX, final int sizeZ) {
    assertFalse(
        HatchLayout.structureFor(new HatchOpening(CORNER, sizeX, sizeZ), Direction.NORTH, false)
            .isDouble());
  }

  @ParameterizedTest
  @CsvSource({"5, 3", "3, 5", "5, 1", "1, 5"})
  @DisplayName("one leaf hinges along the longer side, so it stands as low as it can")
  void oneLeafHingesAlongTheLongerSide(final int sizeX, final int sizeZ) {
    final DoorStructure hatch =
        HatchLayout.structureFor(new HatchOpening(CORNER, sizeX, sizeZ), Direction.NORTH, true);

    assertEquals(Math.min(sizeX, sizeZ), hatch.width());
    assertEquals(Math.max(sizeX, sizeZ), hatch.height());
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("one square leaf hinges on the side away from the player")
  void hingesAwayFromThePlayer(final Direction facing) {
    final DoorStructure hatch =
        HatchLayout.structureFor(new HatchOpening(CORNER, 3, 3), facing, false);
    final BlockPos across = hatch.posAt(0, 0).subtract(hatch.posAt(2, 0));

    assertEquals(facing.getOpposite(), hatch.facing());
    assertTrue(across.getX() * facing.getOffsetX() + across.getZ() * facing.getOffsetZ() > 0);
  }
}
