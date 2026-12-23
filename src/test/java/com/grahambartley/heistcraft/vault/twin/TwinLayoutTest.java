package com.grahambartley.heistcraft.vault.twin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TwinLayoutTest {

  private static final BlockPos BOX = new BlockPos(10, 64, -20);

  @Test
  @DisplayName("a box facing north has its keyholes three blocks east and west, one block up")
  void besideTheBox() {
    assertEquals(
        List.of(new BlockPos(13, 65, -20), new BlockPos(7, 65, -20)),
        TwinLayout.keyholesOf(BOX, Direction.NORTH));
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("the keyholes are 6 blocks apart, and each finds the box and the other keyhole")
  void keyholesFindTheirBox(final Direction facing) {
    final List<BlockPos> keyholes = TwinLayout.keyholesOf(BOX, facing);
    final BlockPos one = keyholes.getFirst();
    final BlockPos other = keyholes.getLast();

    assertEquals(6, one.getManhattanDistance(other));
    assertEquals(other, TwinLayout.partnerOf(one, BOX));
    assertEquals(one, TwinLayout.partnerOf(other, BOX));
    assertTrue(TwinLayout.boxSpotsOf(one, facing).contains(BOX));
    assertTrue(TwinLayout.boxSpotsOf(other, facing).contains(BOX));
  }
}
