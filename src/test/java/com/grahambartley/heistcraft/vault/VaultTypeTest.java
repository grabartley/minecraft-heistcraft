package com.grahambartley.heistcraft.vault;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.unique.UniqueRarity;
import com.grahambartley.heistcraft.vault.unique.VaultUniques;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultTypeTest {

  private static final VaultConfig ON = VaultConfig.DEFAULT;
  private static final VaultConfig OFF = with(VaultConfig.VAULTS_ENABLED, false).vaults();

  private static VaultType shipped(final String name) {
    return ShippedVaultTypes.of(VaultTypes.key(name));
  }

  private static VaultType parsed(final String json) {
    return VaultType.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
  }

  @Test
  @DisplayName("six vault types ship")
  void sixShip() {
    assertEquals(
        List.of(
            VaultTypes.BANK,
            VaultTypes.BLACK_TREASURY,
            VaultTypes.CUSTOMS_HOUSE,
            VaultTypes.DEEP_RESERVE,
            VaultTypes.MINT,
            VaultTypes.WAYSTATION),
        List.copyOf(ShippedVaultTypes.all().keySet()));
  }

  @ParameterizedTest
  @CsvSource({
    "waystation,GOLD",
    "customs_house,COPPER",
    "mint,IRON",
    "bank,DIAMOND",
    "deep_reserve,DIAMOND",
    "black_treasury,NETHERITE"
  })
  @DisplayName("each structure carries the top lock the PRD states")
  void topLock(final String name, final LockMetal metal) {
    assertEquals(metal, shipped(name).topMetal());
  }

  @Test
  @DisplayName("the Bank locks its levels in gold, iron and diamond")
  void bankLevels() {
    assertEquals(
        List.of(LockMetal.GOLD, LockMetal.IRON, LockMetal.DIAMOND), shipped("bank").metals());
  }

  @Test
  @DisplayName("nothing generates with vaults off, and each type reads its rarity at 100%")
  void vaultsOff() {
    for (final VaultType type : ShippedVaultTypes.all().values()) {
      assertFalse(type.generates(OFF));
      assertTrue(type.generates(ON));
      assertEquals(100, type.rarityPercent(ON));
    }
  }

  @Test
  @DisplayName("each structure answers to its own toggle")
  void toggles() {
    assertFalse(
        shipped("waystation").generates(with(VaultConfig.WAYSTATION_ENABLED, false).vaults()));
    assertFalse(
        shipped("customs_house")
            .generates(with(VaultConfig.CUSTOMS_HOUSE_ENABLED, false).vaults()));
    assertFalse(shipped("mint").generates(with(VaultConfig.MINT_ENABLED, false).vaults()));
    assertFalse(shipped("bank").generates(with(VaultConfig.BANK_ENABLED, false).vaults()));
    assertFalse(
        shipped("deep_reserve").generates(with(VaultConfig.DEEP_RESERVE_ENABLED, false).vaults()));
    assertFalse(
        shipped("black_treasury")
            .generates(with(VaultConfig.BLACK_TREASURY_ENABLED, false).vaults()));
  }

  @Test
  @DisplayName("the Black Treasury needs a source of Seals")
  void treasuryNeedsSeals() {
    final VaultType treasury = shipped("black_treasury");
    assertTrue(treasury.generates(with(VaultConfig.DEEP_RESERVE_ENABLED, false).vaults()));
    assertTrue(treasury.generates(with(VaultConfig.BANK_ENABLED, false).vaults()));
    assertFalse(
        treasury.generates(
            with(VaultConfig.DEEP_RESERVE_ENABLED, false, VaultConfig.BANK_ENABLED, false)
                .vaults()));
  }

  @Test
  @DisplayName("each structure reads its own rarity")
  void rarity() {
    assertEquals(150, shipped("mint").rarityPercent(with(VaultConfig.MINT_RARITY, 150).vaults()));
    assertEquals(100, shipped("bank").rarityPercent(with(VaultConfig.MINT_RARITY, 150).vaults()));
  }

  @ParameterizedTest
  @CsvSource({
    "deep_reserve,true,true",
    "deep_reserve,false,true",
    "bank,true,false",
    "bank,false,true",
    "mint,false,false"
  })
  @DisplayName("a Seal comes from a Reserve, or from the Bank when Reserves are off")
  void seals(final String name, final boolean reserves, final boolean due) {
    assertEquals(
        due, shipped(name).dropsSeals(with(VaultConfig.DEEP_RESERVE_ENABLED, reserves).vaults()));
  }

  @Test
  @DisplayName("every shipped vault has three uniques, one of each rarity")
  void uniques() {
    for (final VaultType type : ShippedVaultTypes.all().values()) {
      assertEquals(
          List.of(UniqueRarity.values()),
          type.uniques().orElseThrow().finds().stream().map(VaultUniques.Find::rarity).toList());
    }
  }

  @Test
  @DisplayName("a vault that names no uniques has none")
  void noUniques() {
    assertEquals(
        Optional.empty(),
        parsed("{\"metals\": [\"iron\"], \"survey\": {\"kit_emeralds\": 9}}").uniques());
  }

  @Test
  @DisplayName("a vault named only in data needs no switch and follows the global options")
  void dataOnlyVault() {
    final VaultType vault = parsed("{\"metals\": [\"iron\"], \"survey\": {\"kit_emeralds\": 9}}");

    assertTrue(vault.generates(with(VaultConfig.MINT_ENABLED, false).vaults()));
    assertFalse(vault.generates(OFF));
    assertEquals(100, vault.rarityPercent(with(VaultConfig.MINT_RARITY, 150).vaults()));
    assertFalse(vault.dropsSeals(ON));
    assertEquals(Optional.empty(), vault.failsafe());
    assertEquals(VaultType.Milestones.NONE, vault.milestones());
    assertFalse(vault.furnacesMaskFootsteps());
    assertEquals(0, vault.depositBoxes());
    assertEquals(Optional.empty(), vault.boxRolls());
  }

  @ParameterizedTest
  @CsvSource({
    "waystation,4",
    "customs_house,6",
    "mint,7",
    "bank,17",
    "deep_reserve,6",
    "black_treasury,6"
  })
  @DisplayName("each shipped vault states how many ordinary boxes a roll centres on")
  void depositBoxes(final String name, final int boxes) {
    assertEquals(boxes, shipped(name).depositBoxes());
  }

  @Test
  @DisplayName("only the Deep Reserve sets its own box rolls, from 8 to 11")
  void boxRolls() {
    ShippedVaultTypes.all()
        .forEach(
            (key, type) ->
                assertEquals(
                    key == VaultTypes.DEEP_RESERVE
                        ? Optional.of(new VaultType.BoxRolls(8, 11))
                        : Optional.empty(),
                    type.boxRolls()));
  }

  @ParameterizedTest
  @CsvSource({"1,1,false", "3,16,false", "0,4,true", "3,17,true", "5,4,true"})
  @DisplayName("box rolls run from 1 to 16, smallest first, or the vault type does not load")
  void boxRollLimits(final int min, final int max, final boolean refused) {
    assertEquals(
        refused,
        VaultType.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"metals\": [\"iron\"], \"survey\": {\"kit_emeralds\": 9},"
                        + " \"box_rolls\": {\"min\": "
                        + min
                        + ", \"max\": "
                        + max
                        + "}}"))
            .isError());
  }

  @Test
  @DisplayName("a vault type asking for more boxes than a roll can place does not load")
  void tooManyBoxes() {
    assertTrue(
        VaultType.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"metals\": [\"iron\"], \"survey\": {\"kit_emeralds\": 9},"
                        + " \"deposit_boxes\": 65}"))
            .isError());
  }

  @Test
  @DisplayName("a vault type naming a failsafe the mod does not have does not load")
  void needsAKnownFailsafe() {
    ShippedVaultTypes.all();
    assertTrue(
        VaultType.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"metals\": [\"iron\"], \"survey\": {\"kit_emeralds\": 9},"
                        + " \"failsafe\": \"heistcraft:tidewach\"}"))
            .isError());
  }

  @ParameterizedTest
  @CsvSource({
    "waystation,",
    "customs_house,heistcraft:tidewatch",
    "mint,heistcraft:pour",
    "bank,heistcraft:cistern",
    "deep_reserve,heistcraft:moat",
    "black_treasury,heistcraft:chains"
  })
  @DisplayName("each shipped vault names the failsafe it runs")
  void shippedFailsafes(final String name, final String failsafe) {
    assertEquals(Optional.ofNullable(failsafe).map(Identifier::of), shipped(name).failsafe());
  }

  @Test
  @DisplayName("a vault type with no metals does not load")
  void needsAMetal() {
    assertTrue(
        VaultType.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString("{\"metals\": [], \"survey\": {\"kit_emeralds\": 9}}"))
            .isError());
  }

  @ParameterizedTest
  @CsvSource({
    "waystation, 200",
    "customs_house, 300",
    "mint, 400",
    "bank, 600",
    "deep_reserve, 700",
    "black_treasury, 900"
  })
  @DisplayName("each vault pays its own skill experience")
  void skillExperience(final String name, final int experience) {
    assertEquals(experience, ShippedVaultTypes.of(VaultTypes.key(name)).skillExperience());
  }
}
