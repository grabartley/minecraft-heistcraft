package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.VaultType;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BoxLockRulesTest {

  private static final int ROLLS = 2000;

  @ParameterizedTest
  @CsvSource({
    "TOP,WAYSTATION,GOLD",
    "TOP,MINT,IRON",
    "TOP,BANK,DIAMOND",
    "TOP,BLACK_TREASURY,DIAMOND",
    "BONUS,WAYSTATION,COPPER",
    "BONUS,MINT,DIAMOND",
    "BONUS,DEEP_RESERVE,DIAMOND",
    "RESCUE,BANK,NONE"
  })
  @DisplayName(
      "the top prize and bonus box are always locked, at the vault's hardest tier or above")
  void prizeBoxesAreAlwaysLocked(
      final DepositBoxKind kind, final VaultType type, final BoxLock expected) {
    assertEquals(expected, BoxLockRules.roll(kind, type, Random.create(1L)));
  }

  @Test
  @DisplayName("an ordinary box is locked some of the time, at one of the vault's own tiers")
  void ordinaryBoxesAreSometimesLocked() {
    final Random random = Random.create(42L);
    int locked = 0;
    for (int roll = 0; roll < ROLLS; roll++) {
      final BoxLock lock = BoxLockRules.roll(DepositBoxKind.ORDINARY, VaultType.BANK, random);
      if (lock != BoxLock.NONE) {
        locked++;
        assertTrue(
            VaultType.BANK.metals().contains(lock.metal().orElseThrow()),
            lock + " is not one of the vault's");
      }
    }
    final float share = (float) locked / ROLLS;
    assertTrue(
        Math.abs(share - BoxLockRules.ORDINARY_LOCK_CHANCE) < 0.05f,
        "About a third of ordinary boxes should be locked, got " + share);
  }
}
