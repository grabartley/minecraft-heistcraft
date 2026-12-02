package com.grahambartley.heistcraft.vault.seal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SealedDoorExitsTest {

  private static final BlockBox WARD = new BlockBox(0, 0, 0, 10, 5, 10);
  private static final BlockPos DOOR_ON_NORTH_WALL = new BlockPos(5, 1, 0);

  @ParameterizedTest
  @CsvSource({"5,1,3,true", "2,1,9,true", "5,1,-1,false", "5,1,0,false"})
  @DisplayName("only the ward's side of the door counts as leaving")
  void innerSide(final int x, final int y, final int z, final boolean expected) {
    assertEquals(
        expected,
        SealedDoorExits.onInnerSide(
            WARD, DOOR_ON_NORTH_WALL, Direction.NORTH, new BlockPos(x, y, z)));
  }
}
