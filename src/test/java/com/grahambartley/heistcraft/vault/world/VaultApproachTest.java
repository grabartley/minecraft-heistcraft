package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColumnPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultApproachTest {

  @ParameterizedTest(name = "{0} away, rock {1}, ground {2}: {3}")
  @DisplayName("each column cuts up through rock, builds down to low ground, or is left alone")
  @CsvSource({
    "1, true, 64, CUT_UP",
    "3, false, 60, BUILD_DOWN",
    "3, false, 62, NONE",
    "3, false, 50, BUILD_DOWN",
    "5, false, 59, NONE"
  })
  void stepsFollowTheGround(
      final int away, final boolean rock, final int ground, final VaultApproach.Step step) {
    assertEquals(step, VaultApproach.stepAt(away, 64, rock, ground));
  }

  @ParameterizedTest(name = "piece from y {0} to {1}, column at x {2}: {3}")
  @DisplayName("only a piece at the height of the stair stands in its way")
  @CsvSource({
    "-50, -30, 0, false",
    "90, 100, 0, false",
    "60, 70, 0, true",
    "70, 80, 0, true",
    "60, 70, 20, false"
  })
  void onlyPiecesAtTheStairsHeightBlockIt(
      final int minY, final int maxY, final int x, final boolean blocked) {
    final BlockBox piece = new BlockBox(-4, minY, -4, 4, maxY, 4);
    assertEquals(blocked, VaultApproach.standsInTheWay(piece, new BlockPos(x, 64, 0), 3));
  }

  @ParameterizedTest
  @CsvSource({"NORTH,10,19", "SOUTH,10,21", "EAST,11,20", "WEST,9,20"})
  @DisplayName("the ground a door meets is the column one step out of it")
  void outside(final Direction out, final int x, final int z) {
    assertEquals(new ColumnPos(x, z), new VaultApproach(new BlockPos(10, 64, 20), out).outside());
  }

  @ParameterizedTest
  @CsvSource({"65,64,0", "70,64,5", "60,64,-5", "1,0,0", "-10,-20,9"})
  @DisplayName("the lift puts the door floor level with the top block outside")
  void lift(final int surface, final int floorY, final int expected) {
    assertEquals(
        expected, new VaultApproach(new BlockPos(0, floorY, 0), Direction.NORTH).lift(surface));
  }
}
