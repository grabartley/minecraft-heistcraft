package com.grahambartley.moredoors.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.registry.DoorSettings;
import com.grahambartley.moredoors.structure.DoorMotion;
import com.grahambartley.moredoors.structure.DoorStructure;
import java.util.stream.Stream;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.EmptyBlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PartingDoorBlockTest {

  private static final PartingDoorBlock DOOR =
      new PartingDoorBlock(
          BlockSetType.OAK,
          DoorSettings.wool(MapColor.WHITE).get(),
          DoorInteractionPipeline.STANDARD) {};

  private static final SlidingDoorBlock SLIDING =
      new SlidingDoorBlock(BlockSetType.OAK, DoorSettings.wool(MapColor.WHITE).get());

  private static BlockState cell(final boolean open, final boolean middle, final int cover) {
    return DOOR.getDefaultState()
        .with(DoorBlock.FACING, Direction.NORTH)
        .with(DoorBlock.OPEN, open)
        .with(PartingDoorBlock.MIDDLE, middle)
        .with(SlidingDoorBlock.COVER, cover);
  }

  private static Stream<Arguments> bands() {
    return Stream.of(
        Arguments.of(true, false, 1, true),
        Arguments.of(true, false, 0, true),
        Arguments.of(true, false, 2, false),
        Arguments.of(true, true, 2, true),
        Arguments.of(true, true, 3, false),
        Arguments.of(false, false, 1, false),
        Arguments.of(false, true, 2, false));
  }

  @ParameterizedTest(name = "open {0}, middle {1}, cover {2}")
  @MethodSource("bands")
  @DisplayName("only the band an open door leaves at its sides is not felt")
  void onlyTheOpenBandIsNotFelt(
      final boolean open, final boolean middle, final int cover, final boolean band) {
    assertEquals(band, PartingDoorBlock.isOpenBand(cell(open, middle, cover)));
  }

  @Test
  @DisplayName("an open door's side bands can be aimed at but walked through")
  void theOpenBandsAreAimedAtButWalkedThrough() {
    final BlockState band = cell(true, false, 1);

    assertTrue(band.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).isEmpty());
    assertFalse(band.getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).isEmpty());
  }

  @Test
  @DisplayName("a closing door's side band is felt again at once")
  void aClosingBandIsFelt() {
    assertFalse(
        cell(false, false, 1)
            .getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
            .isEmpty());
  }

  @Test
  @DisplayName("a middle cell is shaped from both of its edges")
  void aMiddleCellIsShapedFromBothEdges() {
    assertEquals(
        SlidingPanelShapes.middleShapeFor(Direction.NORTH, 2).getBoundingBoxes(),
        DOOR.panelShape(cell(false, true, 2)).getBoundingBoxes());
  }

  @Test
  @DisplayName("a cell that is not the middle is shaped from its own side, like any sliding door")
  void anEdgeCellIsShapedFromItsSide() {
    final BlockState edge = cell(false, false, 2);

    assertEquals(
        SlidingPanelShapes.shapeFor(Direction.NORTH, DOOR.pocketOf(edge), 2).getBoundingBoxes(),
        DOOR.panelShape(edge).getBoundingBoxes());
  }

  @Test
  @DisplayName("only the middle cell of an odd door is marked as the middle when placed")
  void onlyTheMiddleCellIsMarked() {
    final DoorStructure door =
        new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 3, 2, 3, DoorMotion.PART);

    assertFalse(DOOR.cellState(DOOR.getDefaultState(), door, 0, 0).get(PartingDoorBlock.MIDDLE));
    assertTrue(DOOR.cellState(DOOR.getDefaultState(), door, 1, 0).get(PartingDoorBlock.MIDDLE));
    assertFalse(DOOR.cellState(DOOR.getDefaultState(), door, 2, 1).get(PartingDoorBlock.MIDDLE));
  }

  @Test
  @DisplayName("the middle flag costs one doubling of a sliding door's states and no more")
  void theMiddleFlagDoublesTheStates() {
    assertEquals(
        2 * SLIDING.getStateManager().getStates().size(),
        DOOR.getStateManager().getStates().size());
  }
}
