package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultCoverTest {

  private static final BlockBox ROOM = new BlockBox(0, 10, 0, 8, 20, 8);
  private static final BlockBox FOOTPRINT = new BlockBox(-2, 10, -2, 10, 20, 10);

  @Test
  @DisplayName("the cover spreads two blocks past the walls and keeps the room's height")
  void spreadsPastTheWalls() {
    assertEquals(FOOTPRINT, VaultCover.footprint(ROOM));
  }

  @Test
  @DisplayName("the cover tops out above the roof")
  void topsOutAboveTheRoof() {
    assertEquals(23, VaultCover.top(ROOM, 3));
  }

  @Test
  @DisplayName("the nearest column beside the cover comes first")
  void nearestColumnFirst() {
    final BlockBox everything = new BlockBox(-99, 0, -99, 99, 0, 99);
    assertEquals(
        new BlockPos(11, 0, 3), VaultCover.columnsBeside(FOOTPRINT, everything, 9, 3).getFirst());
  }

  @Test
  @DisplayName("a column beyond what can be read is never sampled")
  void onlyReadableColumns() {
    final BlockBox chunkAndNeighbours = new BlockBox(-1, 0, -1, 9, 0, 11);
    assertEquals(
        List.of(new BlockPos(3, 0, 11)),
        VaultCover.columnsBeside(FOOTPRINT, chunkAndNeighbours, 3, 4));
  }

  @Test
  @DisplayName("a chunk swallowed by the cover has no column to sample")
  void noColumnInsideTheCover() {
    assertTrue(VaultCover.columnsBeside(FOOTPRINT, ROOM, 3, 4).isEmpty());
  }
}
