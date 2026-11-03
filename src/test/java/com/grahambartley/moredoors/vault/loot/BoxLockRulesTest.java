package com.grahambartley.moredoors.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.lock.LockMetal;
import java.util.List;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BoxLockRulesTest {

  private static final List<LockMetal> BANK =
      List.of(LockMetal.GOLD, LockMetal.IRON, LockMetal.DIAMOND);
  private static final int ROLLS = 2000;

  @ParameterizedTest
  @CsvSource({
    "TOP,GOLD,GOLD",
    "TOP,IRON,IRON",
    "TOP,NETHERITE,DIAMOND",
    "BONUS,GOLD,COPPER",
    "BONUS,IRON,DIAMOND",
    "BONUS,DIAMOND,DIAMOND",
    "RESCUE,DIAMOND,NONE"
  })
  @DisplayName(
      "the top prize and bonus box are always locked, at the vault's hardest tier or above")
  void prizeBoxesAreAlwaysLocked(
      final DepositBoxKind kind, final LockMetal top, final BoxLock expected) {
    assertEquals(expected, BoxLockRules.roll(kind, List.of(top), Random.create(1L)));
  }

  @Test
  @DisplayName("an ordinary box is locked some of the time, at one of the vault's own tiers")
  void ordinaryBoxesAreSometimesLocked() {
    final Random random = Random.create(42L);
    int locked = 0;
    for (int roll = 0; roll < ROLLS; roll++) {
      final BoxLock lock = BoxLockRules.roll(DepositBoxKind.ORDINARY, BANK, random);
      if (lock != BoxLock.NONE) {
        locked++;
        assertTrue(BANK.contains(lock.metal().orElseThrow()), lock + " is not one of the vault's");
      }
    }
    final float share = (float) locked / ROLLS;
    assertTrue(
        Math.abs(share - BoxLockRules.ORDINARY_LOCK_CHANCE) < 0.05f,
        "About a third of ordinary boxes should be locked, got " + share);
  }
}
