package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoverSpotsTest {

  private static final BlockPos CLERK = BlockPos.ORIGIN;
  private static final BlockPos SHOT = new BlockPos(-20, 0, 0);

  private static List<BlockPos> spots(final BlockPos... solid) {
    final Set<BlockPos> blocks = Set.of(solid);
    return CoverSpots.nearestFirst(
            CLERK, SHOT, (pos, side) -> blocks.contains(pos), pos -> !blocks.contains(pos))
        .toList();
  }

  @ParameterizedTest
  @CsvSource({
    "-20, 0, EAST",
    "20, 0, WEST",
    "0, -20, SOUTH",
    "0, 20, NORTH",
    "-20, 5, EAST",
    "5, 20, NORTH"
  })
  @DisplayName("cover is on the side of the block away from the shot")
  void awayFromTheShot(final int shotX, final int shotZ, final Direction expected) {
    assertEquals(expected, CoverSpots.awayFrom(new BlockPos(shotX, 0, shotZ), BlockPos.ORIGIN));
  }

  @Test
  void theNearestBlockComesFirst() {
    assertEquals(
        List.of(new BlockPos(3, 0, 0), new BlockPos(6, 0, 0)),
        spots(new BlockPos(5, 0, 0), new BlockPos(2, 0, 0)));
  }

  @ParameterizedTest
  @CsvSource({"8, 1", "9, 0"})
  @DisplayName("a block counts as cover up to 8 blocks away")
  void looksEightBlocksOut(final int blocks, final int found) {
    assertEquals(found, spots(new BlockPos(blocks, 0, 0)).size());
  }

  @Test
  void aBlockWithNoRoomBehindItIsSkipped() {
    assertEquals(
        List.of(new BlockPos(4, 0, 0)), spots(new BlockPos(2, 0, 0), new BlockPos(3, 0, 0)));
  }

  @Test
  void openGroundHasNoCover() {
    assertEquals(List.of(), spots());
  }

  @Test
  void coverHoldsOnlyAgainstShotsFromItsFarSide() {
    final Set<BlockPos> blocks = Set.of(new BlockPos(-1, 0, 0));
    assertTrue(CoverSpots.covered(CLERK, SHOT, (pos, side) -> blocks.contains(pos)));
    assertFalse(
        CoverSpots.covered(CLERK, new BlockPos(20, 0, 0), (pos, side) -> blocks.contains(pos)));
  }
}
