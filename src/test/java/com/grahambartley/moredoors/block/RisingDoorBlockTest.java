package com.grahambartley.moredoors.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.registry.DoorSettings;
import com.grahambartley.moredoors.structure.DoorMotion;
import com.grahambartley.moredoors.structure.DoorStructure;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class RisingDoorBlockTest {

  private static final BlockPos ORIGIN = new BlockPos(3, 64, -7);

  private static final RisingDoorBlock DOOR =
      new RisingDoorBlock(
          BlockSetType.IRON,
          DoorSettings.metal(MapColor.IRON_GRAY).get(),
          DoorInteractionPipeline.STANDARD) {
        @Override
        public boolean hasFixedHead() {
          return false;
        }
      };

  @Test
  @DisplayName("every cell of a rising door is felt from the top, where the panel goes")
  void everyCellHeadsUp() {
    for (final Direction facing :
        new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
      assertEquals(
          Direction.UP, DOOR.pocketOf(DOOR.getDefaultState().with(BaseDoorBlock.FACING, facing)));
    }
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 2, 3, 4, 5})
  @DisplayName("a rising door fills the whole doorway as one panel, even where a swing would split")
  void aRisingDoorFillsTheDoorwayUnsplit(final int width) {
    final Opening opening = new Opening(ORIGIN, Direction.NORTH, width, 3);

    assertEquals(
        new DoorStructure(ORIGIN, Direction.NORTH, width, 3, width, DoorMotion.RISE),
        DOOR.planStructure(null, opening, true, ORIGIN.up()));
  }
}
