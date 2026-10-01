package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultDoorToggleTest {

  private static final BlockPos ORIGIN = new BlockPos(0, 64, 0);

  @Test
  @DisplayName("a vault door takes two seconds to swing")
  void aVaultDoorTakesTwoSeconds() {
    assertEquals(40, VaultDoorToggle.SWING_TICKS);
  }

  @Test
  @DisplayName("a single leaf sweeps the doorway and the square in front of it, full height")
  void aSingleLeafSweepsTheSquareInFrontOfIt() {
    final DoorStructure door = new DoorStructure(ORIGIN, Direction.NORTH, 3, 2, 3);

    assertEquals(new Box(0, 64, -2, 3, 66, 1), VaultDoorToggle.sweep(door, 0));
  }

  @Test
  @DisplayName("each leaf of a double door sweeps only its own square")
  void eachLeafSweepsItsOwnSquare() {
    final DoorStructure door = new DoorStructure(ORIGIN, Direction.NORTH, 4, 2, 2);

    assertEquals(new Box(0, 64, -1, 2, 66, 1), VaultDoorToggle.sweep(door, 0));
    assertEquals(new Box(2, 64, -1, 4, 66, 1), VaultDoorToggle.sweep(door, 1));
  }
}
