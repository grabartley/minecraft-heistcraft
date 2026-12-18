package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.world.VaultStepPlan.Cell;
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
  private static final BlockBox ALONE = new BlockBox(new BlockPos(0, 64, 0));
  private static final VaultStepPlan.Terrain CAVE =
      terrain((y, z) -> y <= 64 || y >= 70 ? Cell.SOLID : Cell.OPEN, z -> 91);

  @FunctionalInterface
  private interface Height {
    int at(int z);
  }

  @FunctionalInterface
  private interface Cells {
    Cell at(int y, int z);
  }

  private static VaultStepPlan.Terrain terrain(final Cells cells, final Height surface) {
    return new VaultStepPlan.Terrain() {
      @Override
      public Cell cell(final int x, final int y, final int z) {
        return cells.at(y, z);
      }

      @Override
      public int surface(final int x, final int z) {
        return surface.at(z);
      }
    };
  }

  private static VaultStepPlan.Terrain ground(final Height top) {
    return terrain((y, z) -> y <= top.at(z) ? Cell.SOLID : Cell.OPEN, z -> top.at(z) + 1);
  }

  private static List<VaultStepPlan.Step> plan(final VaultStepPlan.Terrain terrain) {
    return VaultStepPlan.plan(DOOR, false, ALONE, List.of(), terrain, -64).orElseThrow();
  }

  private static List<BlockPos> treads(final List<VaultStepPlan.Step> steps) {
    return steps.stream().map(VaultStepPlan.Step::tread).toList();
  }

  @Test
  @DisplayName("level ground needs no steps")
  void levelGround() {
    assertTrue(plan(ground(z -> 64)).isEmpty());
  }

  @Test
  @DisplayName("low ground gets steps one block down per row, three wide, facing the door")
  void lowGround() {
    final List<VaultStepPlan.Step> steps = plan(ground(z -> 60));
    assertEquals(12, steps.size());
    assertEquals(new BlockPos(-1, 64, -1), steps.getFirst().tread());
    assertEquals(new BlockPos(1, 61, -4), steps.getLast().tread());
    for (final VaultStepPlan.Step step : steps) {
      assertEquals(Direction.SOUTH, step.facing());
      assertEquals(60, step.ground());
    }
  }

  @Test
  @DisplayName("ground one block under the floor gets a step flush with the floor")
  void groundOneBelow() {
    assertEquals(
        List.of(new BlockPos(-1, 64, -1), new BlockPos(0, 64, -1), new BlockPos(1, 64, -1)),
        treads(plan(ground(z -> 63))));
  }

  @Test
  @DisplayName("ground one block over the floor gets a step up out of the door")
  void groundOneAbove() {
    final List<VaultStepPlan.Step> steps = plan(ground(z -> z < 0 ? 65 : 64));
    assertEquals(
        List.of(new BlockPos(-1, 65, -1), new BlockPos(0, 65, -1), new BlockPos(1, 65, -1)),
        treads(steps));
    assertEquals(Direction.NORTH, steps.getFirst().facing());
  }

  @Test
  @DisplayName("a hillside is cut one block up per row until the steps meet its top")
  void hillside() {
    final List<VaultStepPlan.Step> steps = plan(ground(z -> 64 + 2 * Math.min(-z, 5)));
    assertEquals(30, steps.size());
    for (int row = 0; row < 10; row++) {
      assertEquals(new BlockPos(0, 65 + row, -1 - row), steps.get(row * 3 + 1).tread());
    }
  }

  @Test
  @DisplayName("steps stop where they meet ground and ignore a ravine further out")
  void farRavine() {
    assertEquals(12, plan(ground(z -> z <= -15 && z >= -17 ? 40 : 60)).size());
  }

  @Test
  @DisplayName("a mountain further out adds no steps to a level door")
  void farMountain() {
    assertTrue(plan(ground(z -> z <= -10 ? 90 : 64)).isEmpty());
  }

  @Test
  @DisplayName("steps that would end in a pool refuse the door")
  void pool() {
    assertEquals(
        Optional.empty(),
        VaultStepPlan.plan(
            DOOR,
            false,
            ALONE,
            List.of(),
            terrain((y, z) -> y <= 60 ? Cell.SOLID : y <= 63 ? Cell.FLUID : Cell.OPEN, z -> 64),
            -64));
  }

  @Test
  @DisplayName("steps start where the door's own piece ends, and that piece is never in their way")
  void setBackDoor() {
    assertEquals(
        List.of(
            new BlockPos(-1, 65, -3),
            new BlockPos(0, 65, -3),
            new BlockPos(1, 65, -3),
            new BlockPos(-1, 66, -4),
            new BlockPos(0, 66, -4),
            new BlockPos(1, 66, -4)),
        treads(
            VaultStepPlan.plan(
                    DOOR,
                    false,
                    new BlockBox(-5, 60, -2, 5, 70, 0),
                    List.of(),
                    ground(z -> z <= -3 ? 66 : 63),
                    -64)
                .orElseThrow()));
  }

  @Test
  @DisplayName("a door that opens into a cave under the ground is refused")
  void cave() {
    assertEquals(Optional.empty(), VaultStepPlan.plan(DOOR, true, ALONE, List.of(), CAVE, -64));
  }

  @Test
  @DisplayName("a door that need not reach the surface may open under rock")
  void underRock() {
    assertEquals(
        Optional.of(List.of()), VaultStepPlan.plan(DOOR, false, ALONE, List.of(), CAVE, -64));
  }

  @Test
  @DisplayName("a door facing into another piece needs no steps")
  void pieceInTheWay() {
    assertEquals(
        Optional.of(List.of()),
        VaultStepPlan.plan(
            DOOR,
            false,
            ALONE,
            List.of(new BlockBox(-1, 50, -9, 1, 70, -1)),
            ground(z -> 60),
            -64));
  }

  @Test
  @DisplayName("steps that never meet ground, as over a lava sea, refuse the door")
  void neverMeetsGround() {
    assertEquals(
        Optional.empty(), VaultStepPlan.plan(DOOR, false, ALONE, List.of(), ground(z -> 0), -64));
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
