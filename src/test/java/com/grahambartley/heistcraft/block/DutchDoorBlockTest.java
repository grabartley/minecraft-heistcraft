package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.registry.DoorSettings;
import com.grahambartley.heistcraft.structure.DoorStructure;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class DutchDoorBlockTest {

  private static final DutchDoorBlock DOOR =
      new DutchDoorBlock(
          BlockSetType.OAK, DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.WOOD_STRENGTH).get());

  @Test
  @DisplayName("a Dutch door answers a click with the Dutch door interaction")
  void aDutchDoorUsesTheDutchPipeline() {
    assertSame(DoorInteractionPipeline.DUTCH, DOOR.getInteractionPipeline());
  }

  @Test
  @DisplayName("each placed cell knows which side of the split it is drawn on")
  void eachCellKnowsItsSideOfTheSplit() {
    final DoorStructure structure = new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 2, 4, 2);

    for (int row = 0; row < 4; row++) {
      assertEquals(
          DutchSplit.forRow(row, 4),
          DOOR.cellState(DOOR.getDefaultState(), structure, 1, row).get(DutchDoorBlock.SPLIT));
    }
  }

  @Test
  @DisplayName("outside a structure a neighbour update still keeps the cell's side of the split")
  void outsideAStructureTheSplitIsKept() {
    final BlockState own = DOOR.getDefaultState().with(DutchDoorBlock.SPLIT, DutchSplit.ABOVE);
    final BlockState neighbour =
        DOOR.getDefaultState()
            .with(DoorBlock.OPEN, true)
            .with(DutchDoorBlock.SPLIT, DutchSplit.BELOW);

    final BlockState kept = DOOR.keptThroughNeighborUpdate(null, BlockPos.ORIGIN, neighbour, own);

    assertEquals(DutchSplit.ABOVE, kept.get(DutchDoorBlock.SPLIT));
    assertEquals(true, kept.get(DoorBlock.OPEN));
  }
}
