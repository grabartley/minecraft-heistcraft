package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColumnPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultThresholdTest {

  @ParameterizedTest
  @CsvSource({"NORTH,10,19", "SOUTH,10,21", "EAST,11,20", "WEST,9,20"})
  @DisplayName("the ground a door meets is the column one step out of it")
  void outside(final Direction out, final int x, final int z) {
    assertEquals(new ColumnPos(x, z), new VaultThreshold(new BlockPos(10, 64, 20), out).outside());
  }

  @ParameterizedTest
  @CsvSource({"65,64,0", "70,64,5", "60,64,-5", "1,0,0", "-10,-20,9"})
  @DisplayName("the lift puts the door floor level with the top block outside")
  void lift(final int surface, final int floorY, final int expected) {
    assertEquals(
        expected, new VaultThreshold(new BlockPos(0, floorY, 0), Direction.NORTH).lift(surface));
  }
}
