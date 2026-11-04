package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.registry.DoorSettings;
import java.util.List;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EmptyBlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorSwingsTest {

  private static final BlockPos ORIGIN = new BlockPos(10, 64, -3);
  private static final double EPSILON = 1.0e-4;

  private final BaseDoorBlock block =
      new BaseDoorBlock(BlockSetType.OAK, DoorSettings.wool(MapColor.WHITE).get());

  private Vec3d panelCentre(
      final DoorStructure door, final int column, final int row, final boolean open) {
    final BlockState state = block.closedCell(door, column, row).with(DoorBlock.OPEN, open);
    return state
        .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
        .getBoundingBox()
        .getCenter()
        .add(Vec3d.of(door.cellPos(column, row, open)));
  }

  private static Vec3d turned(final DoorSwing swing, final SwingLeaf leaf, final Vec3d point) {
    final Vec3d pivot = Vec3d.of(swing.key()).add(leaf.pivot());
    return LeafHinge.turned(point.subtract(pivot), leaf.axis(), leaf.toDegrees()).add(pivot);
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("an opening leaf ends with every cell lying on the panel it opens onto")
  void anOpeningLeafLandsOnItsOpenPanels(final Direction facing) {
    final DoorStructure door = new DoorStructure(ORIGIN, facing, 3, 2, 3);
    final DoorSwing swing = DoorSwings.between(block, door, row -> false, row -> true, 40L);

    assertEquals(1, swing.leaves().size());
    final SwingLeaf leaf = swing.leaves().get(0);
    assertEquals(0.0f, leaf.fromDegrees());
    assertEquals(6, leaf.cells().size());
    for (int column = 0; column < 3; column++) {
      for (int row = 0; row < 2; row++) {
        final Vec3d landed = turned(swing, leaf, panelCentre(door, column, row, false));
        assertTrue(
            landed.distanceTo(panelCentre(door, column, row, true)) < EPSILON,
            facing + " column " + column + " row " + row + " landed at " + landed);
      }
    }
  }

  @Test
  @DisplayName("each cell is drawn from its closed place and hidden where it now lives")
  void cellsAreDrawnShutAndHiddenWhereTheyLive() {
    final DoorStructure door = new DoorStructure(ORIGIN, Direction.NORTH, 2, 2, 2);

    for (final boolean opening : new boolean[] {true, false}) {
      final DoorSwing swing = DoorSwings.between(block, door, row -> !opening, row -> opening, 0L);
      for (final SwingCell cell : swing.leaves().get(0).cells()) {
        assertFalse(cell.state().get(DoorBlock.OPEN));
        assertTrue(door.positions().contains(cell.drawnAt()));
        assertTrue(door.positionsWhen(opening).contains(cell.livePos()));
      }
    }
  }

  @Test
  @DisplayName("a closing leaf turns from its open angle back to shut")
  void aClosingLeafTurnsBackToShut() {
    final DoorStructure door = new DoorStructure(ORIGIN, Direction.EAST, 2, 3, 2);
    final SwingLeaf opening =
        DoorSwings.between(block, door, row -> false, row -> true, 0L).leaves().get(0);
    final SwingLeaf closing =
        DoorSwings.between(block, door, row -> true, row -> false, 0L).leaves().get(0);

    assertEquals(opening.toDegrees(), closing.fromDegrees());
    assertEquals(0.0f, closing.toDegrees());
    assertEquals(opening.ticks(), closing.ticks());
  }

  @Test
  @DisplayName("each leaf of a double door turns on its own hinge at its own width's pace")
  void aDoubleDoorSwingsBothLeaves() {
    final DoorStructure door = new DoorStructure(ORIGIN, Direction.SOUTH, 4, 2, 2);
    final DoorSwing swing = DoorSwings.between(block, door, row -> false, row -> true, 0L);

    assertEquals(2, swing.leaves().size());
    assertEquals(-swing.leaves().get(0).toDegrees(), swing.leaves().get(1).toDegrees());
    for (final SwingLeaf leaf : swing.leaves()) {
      assertEquals(DoorTravelTime.swingTicks(2, 2), leaf.ticks());
      assertEquals(4, leaf.cells().size());
    }
  }

  @Test
  @DisplayName("only the rows that change move, and their height alone sets the pace")
  void onlyChangedRowsMove() {
    final DoorStructure door = new DoorStructure(ORIGIN, Direction.WEST, 2, 4, 2);
    final DoorSwing swing = DoorSwings.between(block, door, row -> row < 2, row -> true, 0L);

    final SwingLeaf leaf = swing.leaves().get(0);
    assertEquals(DoorTravelTime.swingTicks(2, 2), leaf.ticks());
    assertEquals(
        List.of(door.posAt(0, 2), door.posAt(0, 3), door.posAt(1, 2), door.posAt(1, 3)),
        leaf.cells().stream().map(SwingCell::drawnAt).toList());
  }

  @Test
  @DisplayName("halves heading opposite ways each get their own leaf")
  void halvesHeadingOppositeWaysAreSeparateLeaves() {
    final DoorStructure door = new DoorStructure(ORIGIN, Direction.NORTH, 1, 2, 1);
    final DoorSwing swing = DoorSwings.between(block, door, row -> row == 0, row -> row == 1, 0L);

    assertEquals(2, swing.leaves().size());
    assertEquals(0.0f, swing.leaves().get(0).fromDegrees());
    assertEquals(0.0f, swing.leaves().get(1).toDegrees());
  }

  @Test
  @DisplayName("a door that does not change has nothing to swing")
  void anUnchangedDoorHasNothingToSwing() {
    final DoorStructure door = new DoorStructure(ORIGIN, Direction.NORTH, 3, 3, 3);

    assertTrue(DoorSwings.between(block, door, row -> true, row -> true, 0L).isEmpty());
    assertEquals(ORIGIN, DoorSwings.between(block, door, row -> false, row -> true, 0L).key());
  }
}
