package com.grahambartley.heistcraft.vault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class VaultTypeTest {

  private static final VaultConfig ON = VaultConfig.DEFAULT.withVaultsEnabled(true);
  private static final VaultConfig OFF = VaultConfig.DEFAULT.withVaultsEnabled(false);

  @ParameterizedTest
  @CsvSource({
    "WAYSTATION,66,22,GOLD",
    "CUSTOMS_HOUSE,84,27,COPPER",
    "MINT,96,30,IRON",
    "BANK,120,36,DIAMOND",
    "DEEP_RESERVE,120,36,DIAMOND",
    "BLACK_TREASURY,108,36,NETHERITE"
  })
  @DisplayName("each structure carries the spread and top lock the PRD states")
  void spread(
      final VaultType type, final int spacing, final int separation, final LockMetal metal) {
    assertEquals(spacing, type.spacing());
    assertEquals(separation, type.separation());
    assertEquals(metal, type.topMetal());
  }

  @ParameterizedTest
  @EnumSource(VaultType.class)
  @DisplayName("a structure is found by its id, and nothing generates with vaults off")
  void named(final VaultType type) {
    assertEquals(Optional.of(type), VaultType.named(type.id()));
    assertFalse(type.generates(OFF));
    assertTrue(type.generates(ON));
    assertEquals(100, type.rarityPercent(ON));
  }

  @Test
  @DisplayName("an unknown id finds nothing")
  void unknown() {
    assertEquals(Optional.empty(), VaultType.named("castle"));
  }

  @Test
  @DisplayName("each structure answers to its own toggle")
  void toggles() {
    assertFalse(VaultType.WAYSTATION.generates(ON.withWaystationEnabled(false)));
    assertFalse(VaultType.CUSTOMS_HOUSE.generates(ON.withCustomsHouseEnabled(false)));
    assertFalse(VaultType.MINT.generates(ON.withMintEnabled(false)));
    assertFalse(VaultType.BANK.generates(ON.withBankEnabled(false)));
    assertFalse(VaultType.DEEP_RESERVE.generates(ON.withDeepReserveEnabled(false)));
    assertFalse(VaultType.BLACK_TREASURY.generates(ON.withBlackTreasuryEnabled(false)));
  }

  @Test
  @DisplayName("the Black Treasury needs a source of Seals")
  void treasuryNeedsSeals() {
    assertTrue(VaultType.BLACK_TREASURY.generates(ON.withDeepReserveEnabled(false)));
    assertTrue(VaultType.BLACK_TREASURY.generates(ON.withBankEnabled(false)));
    assertFalse(
        VaultType.BLACK_TREASURY.generates(
            ON.withDeepReserveEnabled(false).withBankEnabled(false)));
  }

  @Test
  @DisplayName("each structure reads its own rarity")
  void rarity() {
    assertEquals(150, VaultType.MINT.rarityPercent(ON.withMintRarity(150)));
    assertEquals(100, VaultType.BANK.rarityPercent(ON.withMintRarity(150)));
  }
}
