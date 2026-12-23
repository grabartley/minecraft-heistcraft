package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.ShippedVaultTypes;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BoxLockRulesTest {

  private static final int ROLLS = 2000;

  @ParameterizedTest
  @CsvSource({
    "TOP,waystation,GOLD",
    "TOP,mint,IRON",
    "TOP,bank,DIAMOND",
    "TOP,black_treasury,DIAMOND",
    "BONUS,waystation,GOLD",
    "BONUS,customs_house,COPPER",
    "BONUS,mint,IRON",
    "BONUS,bank,DIAMOND",
    "BONUS,deep_reserve,DIAMOND",
    "BONUS,black_treasury,DIAMOND",
    "RESCUE,bank,NONE",
    "LOCKER,bank,NONE",
    "LOCKER,mint,NONE",
    "CREW,waystation,TWIN",
    "CREW,bank,TWIN"
  })
  @DisplayName(
      "the top prize and bonus box are always locked at the hardest tier, and rescue boxes and lockers never are, and a crew box always has the twin lock")
  void prizeBoxesAreAlwaysLocked(
      final DepositBoxKind kind, final String type, final BoxLock expected) {
    assertEquals(
        expected,
        BoxLockRules.roll(kind, ShippedVaultTypes.of(VaultTypes.key(type)), Random.create(1L)));
  }

  @Test
  @DisplayName("an ordinary box is locked some of the time, at one of the vault's own tiers")
  void ordinaryBoxesAreSometimesLocked() {
    final VaultType bank = ShippedVaultTypes.of(VaultTypes.BANK);
    final Random random = Random.create(42L);
    int locked = 0;
    for (int roll = 0; roll < ROLLS; roll++) {
      final BoxLock lock = BoxLockRules.roll(DepositBoxKind.ORDINARY, bank, random);
      if (lock != BoxLock.NONE) {
        locked++;
        assertTrue(
            bank.metals().contains(lock.metal().orElseThrow()),
            lock + " is not one of the vault's");
      }
    }
    final float share = (float) locked / ROLLS;
    assertTrue(
        Math.abs(share - BoxLockRules.ORDINARY_LOCK_CHANCE) < 0.05f,
        "About a third of ordinary boxes should be locked, got " + share);
  }
}
