package com.grahambartley.moredoors.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockBox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultCoverTest {

  private static final BlockBox ROOM = new BlockBox(0, 10, 0, 8, 20, 8);

  @Test
  @DisplayName("the cover spreads two blocks past the walls and keeps the room's height")
  void spreadsPastTheWalls() {
    assertEquals(new BlockBox(-2, 10, -2, 10, 20, 10), VaultCover.footprint(ROOM));
  }

  @Test
  @DisplayName("the cover tops out above the roof")
  void topsOutAboveTheRoof() {
    assertEquals(23, VaultCover.top(ROOM, 3));
  }
}
