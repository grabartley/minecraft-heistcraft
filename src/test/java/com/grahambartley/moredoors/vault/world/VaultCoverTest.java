package com.grahambartley.moredoors.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockBox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultCoverTest {

  private static final BlockBox ROOM = new BlockBox(0, 10, 0, 8, 20, 8);

  @ParameterizedTest
  @CsvSource({"22,2,true", "21,2,false", "20,0,true", "19,0,false"})
  @DisplayName("a room needs its cover of ground above its roof")
  void weighsTheGroundAboveTheRoof(final int ground, final int cover, final boolean expected) {
    assertEquals(expected, VaultCover.covers(ROOM, cover, (x, z) -> ground));
  }

  @Test
  @DisplayName("one low corner uncovers the room")
  void oneLowCornerFails() {
    assertEquals(false, VaultCover.covers(ROOM, 1, (x, z) -> x == 8 && z == 8 ? 5 : 40));
  }

  @Test
  @DisplayName("a low centre uncovers the room")
  void aLowCentreFails() {
    assertEquals(false, VaultCover.covers(ROOM, 1, (x, z) -> x == 4 && z == 4 ? 5 : 40));
  }
}
