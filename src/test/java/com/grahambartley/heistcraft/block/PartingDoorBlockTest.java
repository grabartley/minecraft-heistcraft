package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.registry.DoorSettings;
import com.grahambartley.heistcraft.structure.DoorMotion;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.EmptyBlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PartingDoorBlockTest {

  private final PartingDoorBlock door =
      new PartingDoorBlock(
          BlockSetType.OAK,
          DoorSettings.wool(MapColor.WHITE).get(),
          DoorInteractionPipeline.STANDARD) {};

  private final SlidingDoorBlock sliding =
      new SlidingDoorBlock(BlockSetType.OAK, DoorSettings.wool(MapColor.WHITE).get());

  private BlockState cell(final boolean open, final DoorColumn column, final int cover) {
    return door.getDefaultState()
        .with(DoorBlock.FACING, Direction.NORTH)
        .with(DoorBlock.OPEN, open)
        .with(BaseDoorBlock.COLUMN, column)
        .with(SlidingDoorBlock.COVER, cover);
  }

  private BlockView doorway(final int width, final int cover) {
    final DoorStructure structure =
        new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, width, 2, width, DoorMotion.PART);
    final Map<BlockPos, BlockState> cells = new HashMap<>();
    for (int column = 0; column < width; column++) {
      for (int row = 0; row < 2; row++) {
        cells.put(
            structure.posAt(column, row),
            DoorStructurePlacer.stateFor(door, structure, column, row)
                .with(SlidingDoorBlock.COVER, cover));
      }
    }
    return new BlockView() {
      @Override
      public BlockEntity getBlockEntity(final BlockPos pos) {
        return null;
      }

      @Override
      public BlockState getBlockState(final BlockPos pos) {
        return cells.getOrDefault(pos, sliding.getDefaultState());
      }

      @Override
      public FluidState getFluidState(final BlockPos pos) {
        return getBlockState(pos).getFluidState();
      }

      @Override
      public int getHeight() {
        return 384;
      }

      @Override
      public int getBottomY() {
        return -64;
      }
    };
  }

  private static Stream<Arguments> bands() {
    return Stream.of(
        Arguments.of(true, DoorColumn.FIRST, 1, true),
        Arguments.of(true, DoorColumn.LAST, 0, true),
        Arguments.of(true, DoorColumn.FIRST, 2, false),
        Arguments.of(true, DoorColumn.ONLY, 2, true),
        Arguments.of(true, DoorColumn.ONLY, 3, false),
        Arguments.of(false, DoorColumn.FIRST, 1, false),
        Arguments.of(false, DoorColumn.ONLY, 2, false));
  }

  @ParameterizedTest(name = "open {0}, {1}, cover {2}")
  @MethodSource("bands")
  @DisplayName("only the band an open door leaves at its sides is not felt")
  void onlyTheOpenBandIsNotFelt(
      final boolean open, final DoorColumn column, final int cover, final boolean band) {
    assertEquals(band, PartingDoorBlock.isOpenBand(cell(open, column, cover)));
  }

  @Test
  @DisplayName("an open door's side bands can be aimed at but walked through")
  void theOpenBandsAreAimedAtButWalkedThrough() {
    final BlockState band = cell(true, DoorColumn.FIRST, 1);

    assertTrue(band.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).isEmpty());
    assertFalse(band.getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).isEmpty());
  }

  @Test
  @DisplayName("a closing door's side band is felt again at once")
  void aClosingBandIsFelt() {
    assertFalse(
        cell(false, DoorColumn.FIRST, 1)
            .getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
            .isEmpty());
  }

  @ParameterizedTest(name = "width {0}")
  @ValueSource(ints = {1, 2, 3, 4, 5})
  @DisplayName("the middle cell is found from the door itself, with nothing stored in its state")
  void theMiddleCellIsFoundFromTheDoor(final int width) {
    final DoorStructure structure =
        new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, width, 2, width, DoorMotion.PART);
    final BlockView world = doorway(width, 2);
    for (int column = 0; column < width; column++) {
      for (int row = 0; row < 2; row++) {
        final BlockPos pos = structure.posAt(column, row);
        assertEquals(
            structure.isMiddleColumn(column),
            door.isMiddle(world, pos, world.getBlockState(pos)),
            "column " + column + " of a door " + width + " wide");
      }
    }
  }

  @Test
  @DisplayName("a middle cell part way open is shaped from both of its edges")
  void aMiddleCellIsShapedFromBothEdges() {
    final BlockView world = doorway(3, 2);
    final BlockPos middle = BlockPos.ORIGIN.east();

    assertEquals(
        SlidingPanelShapes.middleShapeFor(Direction.NORTH, 2).getBoundingBoxes(),
        door.panelShape(world, middle, world.getBlockState(middle)).getBoundingBoxes());
  }

  @Test
  @DisplayName("a cell beside the middle is shaped from its own side, like any sliding door")
  void anEdgeCellIsShapedFromItsSide() {
    final BlockView world = doorway(3, 2);
    final BlockState edge = world.getBlockState(BlockPos.ORIGIN);

    assertEquals(
        SlidingPanelShapes.shapeFor(Direction.NORTH, door.pocketOf(edge), 2).getBoundingBoxes(),
        door.panelShape(world, BlockPos.ORIGIN, edge).getBoundingBoxes());
  }

  @Test
  @DisplayName("finding the middle costs a parting door no block states beyond a sliding door's")
  void partingCostsNoExtraStates() {
    assertEquals(
        sliding.getStateManager().getStates().size(), door.getStateManager().getStates().size());
  }
}
