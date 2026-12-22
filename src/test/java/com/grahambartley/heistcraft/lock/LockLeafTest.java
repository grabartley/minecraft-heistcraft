package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.block.PartingDoorBlock;
import com.grahambartley.heistcraft.block.SaloonDoorBlock;
import com.grahambartley.heistcraft.block.SlidingDoorBlock;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.registry.DoorSettings;
import com.grahambartley.heistcraft.structure.DoorMotion;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockLeafTest {

  private final PartingDoorBlock parting =
      new PartingDoorBlock(
          BlockSetType.OAK,
          DoorSettings.wool(MapColor.WHITE).get(),
          DoorInteractionPipeline.STANDARD) {};

  private final SlidingDoorBlock sliding =
      new SlidingDoorBlock(BlockSetType.OAK, DoorSettings.wool(MapColor.WHITE).get());

  private BlockView doorway(final SlidingDoorBlock block, final DoorStructure door) {
    final Map<BlockPos, BlockState> cells = new HashMap<>();
    for (int column = 0; column < door.width(); column++) {
      for (int row = 0; row < door.height(); row++) {
        cells.put(door.posAt(column, row), DoorStructurePlacer.stateFor(block, door, column, row));
      }
    }
    final BlockState outside = (block == parting ? sliding : parting).getDefaultState();
    return new BlockView() {
      @Override
      public BlockEntity getBlockEntity(final BlockPos pos) {
        return null;
      }

      @Override
      public BlockState getBlockState(final BlockPos pos) {
        return cells.getOrDefault(pos, outside);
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

  private static BlockView only(final BlockState state) {
    final BlockView world = mock(BlockView.class);
    when(world.getBlockState(any())).thenReturn(Blocks.AIR.getDefaultState());
    when(world.getBlockState(BlockPos.ORIGIN)).thenReturn(state);
    return world;
  }

  @ParameterizedTest(name = "width {0}")
  @ValueSource(ints = {1, 2, 3, 4, 5})
  @DisplayName("a parting door's lock spans both halves, so its leaf is the whole doorway")
  void aPartingDoorsLeafIsTheWholeDoorway(final int width) {
    final DoorStructure door =
        new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, width, 2, width, DoorMotion.PART);

    assertEquals(width, LockLeaf.widthAt(doorway(parting, door), door.origin()));
  }

  @ParameterizedTest(name = "width {0}")
  @ValueSource(ints = {1, 3})
  @DisplayName("a sliding door's leaf is its own panel")
  void aSlidingDoorsLeafIsItsPanel(final int width) {
    final DoorStructure door =
        new DoorStructure(
            BlockPos.ORIGIN, Direction.NORTH, width, 2, width, DoorMotion.SLIDE_TOWARD_FIRST);

    assertEquals(width, LockLeaf.widthAt(doorway(sliding, door), door.origin()));
  }

  @Test
  @DisplayName("a vanilla door is one block of leaf")
  void aPlainDoorIsOneBlockOfLeaf() {
    assertEquals(1, LockLeaf.widthAt(only(Blocks.OAK_DOOR.getDefaultState()), BlockPos.ORIGIN));
  }

  @Test
  @DisplayName("a saloon door holds no lock, so it has no leaf")
  void aSaloonDoorHasNoLeaf() {
    final DoorBlock saloon =
        new SaloonDoorBlock(BlockSetType.OAK, DoorSettings.wool(MapColor.WHITE).get());

    assertEquals(0, LockLeaf.widthAt(only(saloon.getDefaultState()), BlockPos.ORIGIN));
  }

  @Test
  @DisplayName("a block that is not a door has no leaf")
  void aBlockThatIsNotADoorHasNoLeaf() {
    assertEquals(0, LockLeaf.widthAt(only(Blocks.STONE.getDefaultState()), BlockPos.ORIGIN));
  }
}
