package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.registry.DoorSettings;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EmptyBlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LeafOpeningTest {

  private static final double EPSILON = 1.0e-4;

  private final BaseDoorBlock block =
      new BaseDoorBlock(BlockSetType.OAK, DoorSettings.wool(MapColor.WHITE).get());

  private Vec3d hingeCellCentre(final DoorStructure door, final int leaf, final boolean open) {
    final int column = door.hingeColumn(leaf);
    return block
        .closedCell(door, column, 0)
        .with(DoorBlock.OPEN, open)
        .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
        .getBoundingBox()
        .getCenter()
        .add(Vec3d.of(door.posAt(column, 0).subtract(door.origin())));
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("a quarter turn about the hinge carries the shut hinge cell onto its open shape")
  void aQuarterTurnLandsOnTheOpenShape(final Direction facing) {
    final DoorStructure door = new DoorStructure(BlockPos.ORIGIN, facing, 4, 2, 2);
    for (int leaf = 0; leaf < door.leafCount(); leaf++) {
      final LeafOpening opening = LeafOpening.of(block, door, leaf);
      final Vec3d landed =
          opening.hinge().turned(hingeCellCentre(door, leaf, false), opening.degreesWhenOpen());

      assertEquals(Direction.Axis.Y, opening.hinge().axis());
      assertEquals(LeafOpening.QUARTER_TURN, Math.abs(opening.degreesWhenOpen()));
      assertTrue(
          landed.distanceTo(hingeCellCentre(door, leaf, true)) < EPSILON,
          facing + " leaf " + leaf + " landed at " + landed);
    }
  }
}
