package com.grahambartley.heistcraft.vault.disguise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PlayerCoverTest {

  @Test
  @DisplayName("a clear cover has no suspicion and is not burned")
  void clearIsClear() {
    assertTrue(PlayerCover.CLEAR.isClear());
    assertEquals(0, PlayerCover.CLEAR.suspicion());
  }

  @Test
  @DisplayName("any suspicion or a burned cover is not clear")
  void notClear() {
    assertFalse(PlayerCover.CLEAR.withSuspicion(1).isClear());
    assertFalse(new PlayerCover(0, true).isClear());
  }

  @Test
  @DisplayName("suspicion is held between none and full")
  void suspicionIsHeld() {
    assertEquals(0, PlayerCover.CLEAR.withSuspicion(-40).suspicionTenths());
    assertEquals(1000, PlayerCover.CLEAR.withSuspicion(4000).suspicionTenths());
  }

  @Test
  @DisplayName("a burned cover sits at full suspicion")
  void burnedIsFull() {
    final PlayerCover burned = PlayerCover.CLEAR.withSuspicion(300).asBurned();
    assertTrue(burned.burned());
    assertEquals(100, burned.suspicion());
  }

  @Test
  @DisplayName("changing suspicion keeps a cover burned")
  void withSuspicionKeepsBurned() {
    assertTrue(PlayerCover.CLEAR.asBurned().withSuspicion(0).burned());
  }

  @Test
  @DisplayName("the shown suspicion is in whole points")
  void shownInPoints() {
    assertEquals(42, PlayerCover.CLEAR.withSuspicion(425).suspicion());
  }

  @Test
  @DisplayName("a cover survives saving and loading")
  void survivesTheCodec() {
    final PlayerCover cover = new PlayerCover(615, true);
    final var encoded = PlayerCover.CODEC.encodeStart(JsonOps.INSTANCE, cover).getOrThrow();
    assertEquals(cover, PlayerCover.CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow());
  }
}
