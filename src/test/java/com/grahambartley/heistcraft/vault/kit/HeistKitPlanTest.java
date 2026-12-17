package com.grahambartley.heistcraft.vault.kit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.ShippedVaultTypes;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.registry.RegistryKey;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HeistKitPlanTest {

  private static final VaultConfig ON = VaultConfig.DEFAULT.withVaultsEnabled(true);
  private static final VaultConfig OFF = VaultConfig.DEFAULT.withVaultsEnabled(false);

  private static final Map<RegistryKey<VaultType>, VaultType> VAULTS = ShippedVaultTypes.all();

  private static List<RegistryKey<VaultType>> surveys(final VaultConfig config) {
    return HeistKitPlan.deals(config, FenceConfig.DEFAULT.withFenceEnabled(false), VAULTS).stream()
        .flatMap(deal -> deal.survey().stream())
        .flatMap(target -> target.vault().stream())
        .toList();
  }

  @Test
  @DisplayName("with vaults off no Fence can be found, so a master sells only the picks")
  void offSellsOnlyThePicks() {
    assertEquals(
        List.of(KitItem.STEEL_PICK, KitItem.MASTER_PICK),
        HeistKitPlan.deals(OFF, FenceConfig.DEFAULT, VAULTS).stream().map(KitDeal::item).toList());
  }

  @Test
  @DisplayName("the picks are dear, and a Master Pick is dearer than a Steel Pick")
  void picksCostAHighPrice() {
    final List<KitDeal> deals = HeistKitPlan.deals(OFF, FenceConfig.DEFAULT, VAULTS);

    assertTrue(deals.get(0).emeralds() > 16);
    assertTrue(deals.get(1).emeralds() > deals.get(0).emeralds());
    assertTrue(deals.get(1).emeralds() <= 64);
  }

  @Test
  @DisplayName("with vaults on a Fence can be found, so a master sells no picks")
  void onSellsNoPicks() {
    assertTrue(
        HeistKitPlan.deals(ON, FenceConfig.DEFAULT, VAULTS).stream()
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
        HeistKitPlan.deals(ON, FenceConfig.DEFAULT, VAULTS).stream().map(KitDeal::item).toList());
  }

  @Test
  @DisplayName("with the Fence on a master sells the Waystation map and the hideout map")
  void fenceOnSellsTheHideoutMap() {
    assertEquals(
        List.of(SurveyTarget.of(VaultTypes.WAYSTATION), SurveyTarget.HIDEOUT),
        HeistKitPlan.deals(ON, FenceConfig.DEFAULT, VAULTS).stream()
            .flatMap(deal -> deal.survey().stream())
            .toList());
  }

  @Test
  @DisplayName("with the Fence off or vaults off a master sells no hideout map")
  void noFenceNoHideoutMap() {
    final List<KitDeal> fenceOff =
        HeistKitPlan.deals(ON, FenceConfig.DEFAULT.withFenceEnabled(false), VAULTS);
    final List<KitDeal> vaultsOff = HeistKitPlan.deals(OFF, FenceConfig.DEFAULT, VAULTS);
    assertTrue(
        Stream.concat(fenceOff.stream(), vaultsOff.stream())
            .noneMatch(deal -> deal.survey().equals(Optional.of(SurveyTarget.HIDEOUT))));
  }

  @Test
  @DisplayName("with the Fence off a master sells every tool and one map per structure")
  void noFenceSellsEverything() {
    final FenceConfig off = FenceConfig.DEFAULT.withFenceEnabled(false);
    final List<KitDeal> deals = HeistKitPlan.deals(ON, off, VAULTS);
    assertEquals(
        List.of(
                VaultTypes.WAYSTATION,
                VaultTypes.CUSTOMS_HOUSE,
                VaultTypes.MINT,
                VaultTypes.BANK,
                VaultTypes.DEEP_RESERVE,
                VaultTypes.BLACK_TREASURY)
            .stream()
            .map(SurveyTarget::of)
            .toList(),
        deals.stream().flatMap(deal -> deal.survey().stream()).toList());
    assertEquals(5, deals.stream().filter(deal -> deal.survey().isEmpty()).count());
  }

  @Test
  @DisplayName("a structure that does not generate has no map")
  void onlyGeneratingStructures() {
    final VaultConfig noBank = ON.withBankEnabled(false);
    assertFalse(surveys(noBank).contains(VaultTypes.BANK));
    final VaultConfig noSeals = noBank.withDeepReserveEnabled(false);
    assertFalse(surveys(noSeals).contains(VaultTypes.BLACK_TREASURY));
  }

  @Test
  @DisplayName("drillEnabled off takes the drill off the shelf")
  void noDrillOff() {
    assertTrue(
        HeistKitPlan.deals(ON.withDrillEnabled(false), FenceConfig.DEFAULT, VAULTS).stream()
            .noneMatch(deal -> deal.item() == KitItem.THERMAL_DRILL));
  }

  @Test
  @DisplayName("maps are sold cheapest first, at the price each vault type names")
  void pricesComeFromTheData() {
    final List<Integer> prices =
        HeistKitPlan.deals(ON, FenceConfig.DEFAULT.withFenceEnabled(false), VAULTS).stream()
            .filter(deal -> deal.survey().isPresent())
            .map(KitDeal::emeralds)
            .toList();
    assertEquals(List.of(8, 12, 16, 24, 28, 32), prices);
  }
}
