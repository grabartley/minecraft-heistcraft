package com.grahambartley.heistcraft.vault.kit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.ShippedVaultTypes;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.mojang.serialization.JsonOps;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HeistTallyTest {

  private static final List<LockMetal> BANK = ShippedVaultTypes.of(VaultTypes.BANK).metals();

  @Test
  @DisplayName("a bank job needs every level")
  void everyLevel() {
    final HeistTally two = HeistTally.NEW.looted(LockMetal.GOLD).looted(LockMetal.IRON);
    assertFalse(two.hasLooted(BANK));
    assertTrue(two.looted(LockMetal.DIAMOND).hasLooted(BANK));
  }

  @Test
  @DisplayName("looting a level twice counts once")
  void sameLevel() {
    final HeistTally tally = HeistTally.NEW.looted(LockMetal.GOLD).looted(LockMetal.GOLD);
    assertEquals(1, tally.levels().size());
  }

  @Test
  @DisplayName("a fall keeps the levels")
  void fallen() {
    final HeistTally fallen = HeistTally.NEW.looted(LockMetal.IRON).fallen();
    assertTrue(fallen.fell());
    assertEquals(1, fallen.levels().size());
  }

  @Test
  @DisplayName("a tally survives a save")
  void roundTrip() {
    final HeistTally tally = HeistTally.NEW.looted(LockMetal.GOLD).fallen();
    final JsonElement saved = HeistTally.CODEC.encodeStart(JsonOps.INSTANCE, tally).getOrThrow();
    assertEquals(tally, HeistTally.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
  }
}
