package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.pet.PetFlapColumn;
import com.grahambartley.heistcraft.registry.DoorSettings;
import com.grahambartley.heistcraft.structure.DoorStructure;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PetDoorBlockTest {

  private static final PetDoorBlock DOOR =
      new PetDoorBlock(
          BlockSetType.OAK, DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.WOOD_STRENGTH).get());

  @ParameterizedTest
  @ValueSource(ints = {1, 2, 3, 4, 5})
  @DisplayName("exactly one cell carries the flap, at the bottom of the flap column")
  void exactlyOneCellCarriesTheFlap(final int width) {
    final DoorStructure structure =
        new DoorStructure(BlockPos.ORIGIN, Direction.SOUTH, width, 3, width);
    final int flapColumn = PetFlapColumn.of(width, Direction.SOUTH);
    int flaps = 0;
    for (int column = 0; column < width; column++) {
      for (int row = 0; row < 3; row++) {
        final PetFlap flap =
            DOOR.cellState(DOOR.getDefaultState(), structure, column, row).get(PetDoorBlock.FLAP);
        if (flap.isFlap()) {
          flaps++;
          assertEquals(0, row);
          assertEquals(flapColumn, column);
          assertEquals(PetFlap.SHUT, flap);
        }
      }
    }
    assertEquals(1, flaps);
  }

  @Test
  @DisplayName("a neighbour update keeps the flap where it is and how it is swinging")
  void aNeighbourUpdateKeepsTheFlap() {
    final BlockState own = DOOR.getDefaultState().with(PetDoorBlock.FLAP, PetFlap.FORWARD);

    assertEquals(
        PetFlap.FORWARD,
        DOOR.keptThroughNeighborUpdate(null, BlockPos.ORIGIN, DOOR.getDefaultState(), own)
            .get(PetDoorBlock.FLAP));
  }
}
