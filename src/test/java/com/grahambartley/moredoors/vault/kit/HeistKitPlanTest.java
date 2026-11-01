package com.grahambartley.moredoors.vault.kit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.config.VaultConfig;
import com.grahambartley.moredoors.vault.VaultType;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class HeistKitPlanTest {

  private static final VaultConfig ON = VaultConfig.DEFAULT.withVaultsEnabled(true);

  private static List<VaultType> surveys(final VaultConfig config) {
    return HeistKitPlan.deals(config).stream().flatMap(deal -> deal.survey().stream()).toList();
  }

  @Test
  @DisplayName("with vaults off no Fence can be found, so a master sells only the picks")
  void offSellsOnlyThePicks() {
    assertEquals(
        List.of(KitItem.STEEL_PICK, KitItem.MASTER_PICK),
        HeistKitPlan.deals(VaultConfig.DEFAULT).stream().map(KitDeal::item).toList());
  }

  @Test
  @DisplayName("the picks are dear, and a Master Pick is dearer than a Steel Pick")
  void picksCostAHighPrice() {
    final List<KitDeal> deals = HeistKitPlan.deals(VaultConfig.DEFAULT);

    assertTrue(deals.get(0).emeralds() > 16);
    assertTrue(deals.get(1).emeralds() > deals.get(0).emeralds());
    assertTrue(deals.get(1).emeralds() <= 64);
  }

  @Test
  @DisplayName("with vaults on a Fence can be found, so a master sells no picks")
  void onSellsNoPicks() {
    assertTrue(
        HeistKitPlan.deals(ON).stream()
            .noneMatch(
                deal -> deal.item() == KitItem.STEEL_PICK || deal.item() == KitItem.MASTER_PICK));
  }

  @Test
  @DisplayName("a Fence can be found exactly when vaults are on")
  void readsWhetherAFenceCanBeFound() {
    assertTrue(HeistKitPlan.noFenceCanBeFound(VaultConfig.DEFAULT));
    assertFalse(HeistKitPlan.noFenceCanBeFound(ON));
  }

  @Test
  @DisplayName("with vaults on a master sells each tool and one map per structure")
  void onSellsEverything() {
    assertEquals(List.of(VaultType.values()), surveys(ON));
    assertEquals(3, HeistKitPlan.deals(ON).stream().filter(d -> d.survey().isEmpty()).count());
  }

  @Test
  @DisplayName("a structure that does not generate has no map")
  void onlyGeneratingStructures() {
    final VaultConfig noBank = ON.withBankEnabled(false);
    assertFalse(surveys(noBank).contains(VaultType.BANK));
    final VaultConfig noSeals = noBank.withDeepReserveEnabled(false);
    assertFalse(surveys(noSeals).contains(VaultType.BLACK_TREASURY));
  }

  @Test
  @DisplayName("drillEnabled off takes the drill off the shelf")
  void noDrillOff() {
    assertTrue(
        HeistKitPlan.deals(ON.withDrillEnabled(false)).stream()
            .noneMatch(deal -> deal.item() == KitItem.THERMAL_DRILL));
  }

  @ParameterizedTest
  @EnumSource(VaultType.class)
  @DisplayName("every price fits one stack of emeralds")
  void pricesFit(final VaultType type) {
    final int price = HeistKitPlan.surveyPrice(type);
    assertTrue(price > 0 && price <= 64);
    assertEquals(Optional.of(type), KitDeal.surveyOf(type, price, 1).survey());
  }
}
