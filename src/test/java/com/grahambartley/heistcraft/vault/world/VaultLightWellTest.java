package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultLightWellTest {

  private static final BlockPos WINDOW = new BlockPos(10, 60, 10);

  @Test
  @DisplayName("a window with rooms on every side digs nothing")
  void enclosed() {
    assertTrue(
        VaultLightWell.shafts(WINDOW, List.of(new BlockBox(5, 55, 5, 15, 65, 15))).isEmpty());
  }

  @Test
  @DisplayName("a window with no room round it digs two columns out on each side")
  void open() {
    assertEquals(4 * VaultLightWell.DEPTH, VaultLightWell.shafts(WINDOW, List.of()).size());
  }

  @ParameterizedTest
  @CsvSource({
    "5,5,15,10,   10,11, 10,12",
    "5,10,15,15,  10,9,  10,8",
    "5,5,10,15,   11,10, 12,10",
    "10,5,15,15,  9,10,  8,10"
  })
  @DisplayName("a window in an outer wall digs only away from its room")
  void outerWall(
      final int minX,
      final int minZ,
      final int maxX,
      final int maxZ,
      final int nearX,
      final int nearZ,
      final int farX,
      final int farZ) {
    assertEquals(
        List.of(new BlockPos(nearX, 60, nearZ), new BlockPos(farX, 60, farZ)),
        VaultLightWell.shafts(WINDOW, List.of(new BlockBox(minX, 55, minZ, maxX, 65, maxZ))));
  }

  @Test
  @DisplayName("a second piece beside the window closes that side")
  void neighbouringPiece() {
    assertTrue(
        VaultLightWell.shafts(
                WINDOW,
                List.of(new BlockBox(5, 55, 5, 15, 65, 10), new BlockBox(5, 55, 11, 15, 65, 20)))
            .isEmpty());
  }
}
