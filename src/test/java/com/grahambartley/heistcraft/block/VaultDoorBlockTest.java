package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.registry.DoorSettings;
import com.grahambartley.heistcraft.registry.ModBlockSetTypes;
import com.grahambartley.heistcraft.structure.DoorHinges;
import java.util.stream.Stream;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.EmptyBlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultDoorBlockTest {

  private final VaultDoorBlock vault =
      new VaultDoorBlock(
          ModBlockSetTypes.VAULT_DOOR,
          DoorSettings.metal(MapColor.IRON_GRAY, BlockSoundGroup.VAULT).get());

  private static Stream<Arguments> controllers() {
    final Direction facing = Direction.NORTH;
    return Stream.of(
        Arguments.of(
            DoorSegment.BOTTOM, DoorColumn.ONLY, DoorHinges.hingedAtFirstColumn(facing), true),
        Arguments.of(
            DoorSegment.BOTTOM, DoorColumn.FIRST, DoorHinges.hingedAtFirstColumn(facing), true),
        Arguments.of(
            DoorSegment.BOTTOM, DoorColumn.FIRST, DoorHinges.hingedAtLastColumn(facing), false),
        Arguments.of(
            DoorSegment.BOTTOM, DoorColumn.LAST, DoorHinges.hingedAtFirstColumn(facing), false),
        Arguments.of(
            DoorSegment.TOP, DoorColumn.ONLY, DoorHinges.hingedAtFirstColumn(facing), false));
  }

  @ParameterizedTest(name = "{0} {1} {2}")
  @MethodSource("controllers")
  @DisplayName("only the bottom hinge cell of the first leaf carries the block entity")
  void onlyTheOriginIsTheController(
      final DoorSegment segment,
      final DoorColumn column,
      final net.minecraft.block.enums.DoorHinge hinge,
      final boolean controller) {
    assertEquals(
        controller,
        vault.isController(
            vault
                .getDefaultState()
                .with(DoorBlock.FACING, Direction.NORTH)
                .with(BaseDoorBlock.SEGMENT, segment)
                .with(BaseDoorBlock.COLUMN, column)
                .with(DoorBlock.HINGE, hinge)));
  }

  @Test
  @DisplayName("the chunk draws nothing for a vault door, because its block entity draws the leaf")
  void theChunkDrawsNothing() {
    assertEquals(BlockRenderType.INVISIBLE, vault.getDefaultState().getRenderType());
  }

  @Test
  @DisplayName("a moving hinge cell is felt where the leaf started and where it is going")
  void aMovingHingeCellIsFeltAtBothEnds() {
    final BlockState shut = vault.getDefaultState().with(DoorBlock.FACING, Direction.NORTH);
    final Box closed =
        shut.getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).getBoundingBox();
    final Box open =
        shut.with(DoorBlock.OPEN, true)
            .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
            .getBoundingBox();
    final Box moving =
        shut.with(AnimatedLeafDoor.MOVING, true)
            .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
            .getBoundingBox();

    assertEquals(closed.union(open), moving);
  }

  @Test
  @DisplayName("a resting vault door is shaped like any door")
  void aRestingVaultDoorIsShapedLikeAnyDoor() {
    final BlockState shut = vault.getDefaultState().with(DoorBlock.FACING, Direction.EAST);
    final BaseDoorBlock plain =
        new AnimatedLeafDoorBlock(BlockSetType.IRON, DoorSettings.metal(MapColor.IRON_GRAY).get());

    assertEquals(
        plain
            .getDefaultState()
            .with(DoorBlock.FACING, Direction.EAST)
            .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
            .getBoundingBox(),
        shut.getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).getBoundingBox());
  }

  @Test
  @DisplayName("a vault door starts at rest and has the same states as any swinging door")
  void hasTheStatesOfAnySwingingDoor() {
    final BaseDoorBlock plain =
        new AnimatedLeafDoorBlock(BlockSetType.IRON, DoorSettings.metal(MapColor.IRON_GRAY).get());

    assertFalse(vault.getDefaultState().get(AnimatedLeafDoor.MOVING));
    assertEquals(
        plain.getStateManager().getStates().size(), vault.getStateManager().getStates().size());
    assertTrue(vault.getDefaultState().contains(AnimatedLeafDoor.MOVING));
  }

  @Test
  @DisplayName("a vault door is held by its lock only while opening, and lands with a clunk")
  void aVaultIsHeldByItsLockOnlyWhileOpening() {
    assertTrue(vault.isHeldByItsLock(true));
    assertFalse(vault.isHeldByItsLock(false));
    assertTrue(vault.landing(false).isPresent());
    assertTrue(vault.landing(true).isPresent());
  }
}
