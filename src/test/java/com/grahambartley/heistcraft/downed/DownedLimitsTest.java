package com.grahambartley.heistcraft.downed;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DownedLimitsTest {

  @ParameterizedTest
  @CsvSource({
    "START_DESTROY_BLOCK, false",
    "ABORT_DESTROY_BLOCK, true",
    "STOP_DESTROY_BLOCK, false",
    "DROP_ALL_ITEMS, false",
    "DROP_ITEM, false",
    "RELEASE_USE_ITEM, true",
    "SWAP_ITEM_WITH_OFFHAND, false"
  })
  @DisplayName("a downed player's hands may only let go of things")
  void onlyLettingGo(final PlayerActionC2SPacket.Action action, final boolean allowed) {
    assertEquals(allowed, DownedLimits.allows(action));
  }
}
