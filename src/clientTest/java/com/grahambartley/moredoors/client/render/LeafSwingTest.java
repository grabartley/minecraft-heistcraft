package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.block.VaultDoorBlock;
import com.grahambartley.moredoors.registry.DoorSettings;
import com.grahambartley.moredoors.registry.ModBlockSetTypes;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.sound.BlockSoundGroup;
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
class LeafSwingTest {

  private static final double EPSILON = 1.0e-4;

  private final VaultDoorBlock vault =
      new VaultDoorBlock(
          ModBlockSetTypes.VAULT_DOOR,
          DoorSettings.metal(MapColor.IRON_GRAY, BlockSoundGroup.VAULT).get());

  private Vec3d panelCentre(final DoorStructure door, final int column, final boolean open) {
    final BlockState state =
        DoorStructurePlacer.stateFor(vault, door, column, 0).with(DoorBlock.OPEN, open);
    final BlockPos cell = door.cellPos(column, 0, open).subtract(door.origin());
    return state
        .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
        .getBoundingBox()
        .getCenter()
        .add(Vec3d.of(cell));
  }

  private static void assertNear(final Vec3d expected, final Vec3d actual, final String what) {
    assertTrue(
        expected.distanceTo(actual) < EPSILON, what + ": expected " + expected + ", got " + actual);
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("a quarter turn carries every cell of the closed leaf onto its resting open panel")
  void aQuarterTurnLandsOnTheOpenPanel(final Direction facing) {
    final DoorStructure door = new DoorStructure(BlockPos.ORIGIN, facing, 3, 2, 3);
    final LeafSwing leaf = LeafSwing.of(vault, door).get(0);
    for (int column = 0; column < 3; column++) {
      assertNear(
          panelCentre(door, column, true),
          leaf.swing(panelCentre(door, column, false), 1.0),
          facing + " column " + column);
    }
  }

  @Test
  @DisplayName("the two leaves of a double door turn opposite ways, each onto its own panel")
  void theLeavesOfADoubleDoorTurnOppositeWays() {
    final DoorStructure door = new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 4, 2, 2);
    final List<LeafSwing> leaves = LeafSwing.of(vault, door);

    assertEquals(2, leaves.size());
    assertEquals(
        -leaves.get(0).opening().degreesWhenOpen(), leaves.get(1).opening().degreesWhenOpen());
    for (int column = 0; column < 4; column++) {
      assertNear(
          panelCentre(door, column, true),
          leaves.get(door.leafOf(column)).swing(panelCentre(door, column, false), 1.0),
          "column " + column);
    }
  }

  @Test
  @DisplayName("a closed leaf stays where it is, and half way it is turned half as far")
  void theTurnFollowsProgress() {
    final DoorStructure door = new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 1, 2, 1);
    final LeafSwing leaf = LeafSwing.of(vault, door).get(0);

    assertNear(panelCentre(door, 0, false), leaf.swing(panelCentre(door, 0, false), 0.0), "shut");
    assertEquals(leaf.opening().degreesWhenOpen() / 2.0f, leaf.degreesAt(0.5), EPSILON);
    assertEquals(leaf.opening().degreesWhenOpen(), leaf.degreesAt(3.0), EPSILON);
    assertEquals(1, leaf.width());
  }

  private final com.grahambartley.moredoors.block.DrawbridgeDoorBlock drawbridge =
      new com.grahambartley.moredoors.block.DrawbridgeDoorBlock(
          ModBlockSetTypes.DRAWBRIDGE,
          DoorSettings.wood(MapColor.SPRUCE_BROWN, DoorSettings.WOOD_STRENGTH).get());

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName(
      "a drawbridge turns about the foot of its doorway and every row lands flat on its deck cell")
  void aDrawbridgeLandsFlatOnItsDeck(final Direction facing) {
    final DoorStructure door =
        new DoorStructure(
            BlockPos.ORIGIN,
            facing,
            2,
            3,
            2,
            com.grahambartley.moredoors.structure.DoorMotion.LOWER);
    final LeafSwing leaf = LeafSwing.of(drawbridge, door).get(0);

    assertEquals(door.widthDirection().getAxis(), leaf.opening().hinge().axis());
    for (int column = 0; column < 2; column++) {
      for (int row = 0; row < 3; row++) {
        final BlockState state = DoorStructurePlacer.stateFor(drawbridge, door, column, row);
        final Vec3d shut =
            state
                .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
                .getBoundingBox()
                .getCenter()
                .add(Vec3d.of(door.posAt(column, row).subtract(door.origin())));
        final Vec3d deck =
            state
                .with(DoorBlock.OPEN, true)
                .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
                .getBoundingBox()
                .getCenter()
                .add(Vec3d.of(door.openPosAt(column, row).subtract(door.origin())));
        assertNear(deck, leaf.swing(shut, 1.0), facing + " column " + column + " row " + row);
      }
    }
  }
}
