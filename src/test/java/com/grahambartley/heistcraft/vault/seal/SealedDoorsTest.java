package com.grahambartley.heistcraft.vault.seal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SealedDoorsTest {

  @ParameterizedTest
  @CsvSource({"NORTH,0,0", "EAST,0,0", "SOUTH,-2,0", "WEST,0,-2"})
  @DisplayName("a seed's span follows its facing, so a rotated template still fits its door")
  void originFollowsTheRotatedSpan(final Direction facing, final int originX, final int originZ) {
    assertEquals(
        new BlockPos(originX, 64, originZ),
        SealedDoors.originOf(new BlockPos(0, 64, 0), facing, 3));
  }
}
