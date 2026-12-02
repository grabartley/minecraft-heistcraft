package com.grahambartley.heistcraft.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OpeningTest {

  private static final BlockPos ORIGIN = new BlockPos(4, 70, 9);

  @ParameterizedTest
  @CsvSource({"1, 2, 2", "2, 3, 6", "5, 5, 25", "3, 2, 6"})
  @DisplayName("an opening covers one block per column per row")
  void sizeIsWidthTimesHeight(final int width, final int height, final int expected) {
    assertEquals(expected, new Opening(ORIGIN, Direction.NORTH, width, height).size());
  }

  @Test
  @DisplayName("the covered positions start at the origin and run across then up")
  void positionsRunAcrossThenUp() {
    final Opening opening = new Opening(ORIGIN, Direction.NORTH, 2, 2);

    assertEquals(
        List.of(ORIGIN, ORIGIN.up(), ORIGIN.east(), ORIGIN.east().up()), opening.positions());
  }

  @Test
  @DisplayName("every covered position is distinct, so a door never fills a block twice")
  void everyPositionIsDistinct() {
    final Opening opening = new Opening(ORIGIN, Direction.EAST, 5, 5);

    assertEquals(opening.size(), opening.positions().stream().distinct().count());
  }

  @ParameterizedTest
  @CsvSource({"NORTH, EAST", "EAST, SOUTH"})
  @DisplayName("an opening reports the direction its width runs in")
  void widthDirectionFollowsTheFacing(final Direction facing, final Direction expected) {
    assertEquals(expected, new Opening(ORIGIN, facing, 3, 3).widthDirection());
  }
}
