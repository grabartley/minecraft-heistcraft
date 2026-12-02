package com.grahambartley.heistcraft.vault.kit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.VaultType;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class HeistKitPlanTest {

  private static final VaultConfig ON = VaultConfig.DEFAULT.withVaultsEnabled(true);
  private static final VaultConfig OFF = VaultConfig.DEFAULT.withVaultsEnabled(false);

  private static List<VaultType> surveys(final VaultConfig config) {
    return HeistKitPlan.deals(config, FenceConfig.DEFAULT.withFenceEnabled(false)).stream()
        .flatMap(deal -> deal.survey().stream())
        .flatMap(target -> target.vault().stream())
        .toList();
  }

  @Test
  @DisplayName("with vaults off no Fence can be found, so a master sells only the picks")
  void offSellsOnlyThePicks() {
    assertEquals(
        List.of(KitItem.STEEL_PICK, KitItem.MASTER_PICK),
        HeistKitPlan.deals(OFF, FenceConfig.DEFAULT).stream().map(KitDeal::item).toList());
  }

  @Test
  @DisplayName("the picks are dear, and a Master Pick is dearer than a Steel Pick")
  void picksCostAHighPrice() {
    final List<KitDeal> deals = HeistKitPlan.deals(OFF, FenceConfig.DEFAULT);

    assertTrue(deals.get(0).emeralds() > 16);
    assertTrue(deals.get(1).emeralds() > deals.get(0).emeralds());
    assertTrue(deals.get(1).emeralds() <= 64);
  }

  @Test
  @DisplayName("with vaults on a Fence can be found, so a master sells no picks")
  void onSellsNoPicks() {
    assertTrue(
        HeistKitPlan.deals(ON, FenceConfig.DEFAULT).stream()
            .noneMatch(
                deal -> deal.item() == KitItem.STEEL_PICK || deal.item() == KitItem.MASTER_PICK));
  }

  @Test
  @DisplayName("a Fence can be found exactly when vaults are on")
  void readsWhetherAFenceCanBeFound() {
    assertTrue(HeistKitPlan.noFenceCanBeFound(OFF, FenceConfig.DEFAULT));
    assertFalse(HeistKitPlan.noFenceCanBeFound(ON, FenceConfig.DEFAULT));
  }

  @Test
  @DisplayName("no Fence can be found when no village holds a hideout")
  void readsNoHideoutsAsNoFence() {
    assertTrue(HeistKitPlan.noFenceCanBeFound(ON, FenceConfig.DEFAULT.withHideoutChance(0)));
  }

  @Test
  @DisplayName("with a Fence to be found a master keeps only the honest starter kit")
  void onSellsTheStarterKit() {
    assertEquals(
        List.of(KitItem.STETHOSCOPE, KitItem.SURVEY_MAP, KitItem.SURVEY_MAP),
        HeistKitPlan.deals(ON, FenceConfig.DEFAULT).stream().map(KitDeal::item).toList());
  }

  @Test
  @DisplayName("with the Fence on a master sells the Waystation map and the hideout map")
  void fenceOnSellsTheHideoutMap() {
    assertEquals(
        List.of(SurveyTarget.of(VaultType.WAYSTATION), SurveyTarget.HIDEOUT),
        HeistKitPlan.deals(ON, FenceConfig.DEFAULT).stream()
            .flatMap(deal -> deal.survey().stream())
            .toList());
  }

  @Test
  @DisplayName("with the Fence off or vaults off a master sells no hideout map")
  void noFenceNoHideoutMap() {
    final List<KitDeal> fenceOff =
        HeistKitPlan.deals(ON, FenceConfig.DEFAULT.withFenceEnabled(false));
    final List<KitDeal> vaultsOff = HeistKitPlan.deals(OFF, FenceConfig.DEFAULT);
    assertTrue(
        Stream.concat(fenceOff.stream(), vaultsOff.stream())
            .noneMatch(deal -> deal.survey().equals(Optional.of(SurveyTarget.HIDEOUT))));
  }

  @Test
  @DisplayName("with the Fence off a master sells every tool and one map per structure")
  void noFenceSellsEverything() {
    final FenceConfig off = FenceConfig.DEFAULT.withFenceEnabled(false);
    final List<KitDeal> deals = HeistKitPlan.deals(ON, off);
    assertEquals(
        Arrays.stream(VaultType.values()).map(SurveyTarget::of).toList(),
        deals.stream().flatMap(deal -> deal.survey().stream()).toList());
    assertEquals(5, deals.stream().filter(deal -> deal.survey().isEmpty()).count());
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
        HeistKitPlan.deals(ON.withDrillEnabled(false), FenceConfig.DEFAULT).stream()
            .noneMatch(deal -> deal.item() == KitItem.THERMAL_DRILL));
  }

  @ParameterizedTest
  @EnumSource(VaultType.class)
  @DisplayName("every price fits one stack of emeralds")
  void pricesFit(final VaultType type) {
    final int price = HeistKitPlan.surveyPrice(type);
    assertTrue(price > 0 && price <= 64);
    final SurveyTarget target = SurveyTarget.of(type);
    assertEquals(Optional.of(target), KitDeal.surveyOf(target, price, 1).survey());
  }
}
