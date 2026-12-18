package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultStepPlanTest {

  private static final VaultThreshold DOOR =
      new VaultThreshold(new BlockPos(0, 64, 0), Direction.NORTH);

  private static List<VaultStepPlan.Step> plan(final VaultSiting.Solid solid) {
    return VaultStepPlan.plan(DOOR, List.of(), solid, -64).orElseThrow();
  }

  @Test
  @DisplayName("level ground needs no steps")
  void levelGround() {
    assertTrue(plan((x, y, z) -> y <= 64).isEmpty());
  }

  @Test
  @DisplayName("low ground gets steps that walk down to it, three wide, facing back to the door")
  void lowGround() {
    final List<VaultStepPlan.Step> steps = plan((x, y, z) -> y <= 60);
    assertEquals(12, steps.size());
    assertEquals(new BlockPos(-1, 64, -1), steps.getFirst().tread());
    assertEquals(new BlockPos(1, 61, -4), steps.getLast().tread());
    for (final VaultStepPlan.Step step : steps) {
      assertEquals(Direction.SOUTH, step.facing());
      assertEquals(60, step.ground());
    }
  }

  @Test
  @DisplayName("ground one block under the floor still gets a step flush with the floor")
  void groundOneBelow() {
    final List<VaultStepPlan.Step> steps = plan((x, y, z) -> y <= 63);
    assertEquals(
        List.of(new BlockPos(-1, 64, -1), new BlockPos(0, 64, -1), new BlockPos(1, 64, -1)),
        steps.stream().map(VaultStepPlan.Step::tread).toList());
  }

  @Test
  @DisplayName("a hillside gets steps cut up into it, facing away from the door")
  void hillside() {
    final List<VaultStepPlan.Step> steps = plan((x, y, z) -> y <= 64 + 2 * Math.min(-z, 5));
    assertEquals(3 * 9, steps.size());
    final VaultStepPlan.Step first = steps.getFirst();
    assertEquals(Direction.NORTH, first.facing());
    assertEquals(new BlockPos(-1, 65, -1), first.tread());
  }

  @Test
  @DisplayName("a piece in the way keeps its columns clear of steps")
  void pieceInTheWay() {
    assertEquals(
        Optional.of(List.of()),
        VaultStepPlan.plan(
            DOOR, List.of(new BlockBox(-1, 50, -9, 1, 70, -1)), (x, y, z) -> y <= 60, -64));
  }

  @Test
  @DisplayName("steps that never meet ground, as over a lava sea, refuse the door")
  void neverMeetsGround() {
    assertEquals(Optional.empty(), VaultStepPlan.plan(DOOR, List.of(), (x, y, z) -> y <= 0, -64));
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
    assertEquals(blocked, VaultStepPlan.standsInTheWay(piece, new BlockPos(x, 64, 0), 3));
  }
}
