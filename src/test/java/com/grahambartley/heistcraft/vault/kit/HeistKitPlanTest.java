package com.grahambartley.heistcraft.vault.kit;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.GunConfig;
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

  private static final VaultConfig ON = VaultConfig.DEFAULT;
  private static final VaultConfig OFF = with(VaultConfig.VAULTS_ENABLED, false).vaults();

  private static final Map<RegistryKey<VaultType>, VaultType> VAULTS = ShippedVaultTypes.all();

  private static List<RegistryKey<VaultType>> surveys(final VaultConfig config) {
    return HeistKitPlan.deals(
            config, with(FenceConfig.FENCE_ENABLED, false).fence(), GunConfig.DEFAULT, VAULTS)
        .stream()
        .flatMap(deal -> deal.survey().stream())
        .flatMap(target -> target.vault().stream())
        .toList();
  }

  @Test
  @DisplayName("with vaults off no Fence can be found, so a master sells only the picks")
  void offSellsOnlyThePicks() {
    assertEquals(
        List.of(KitItem.STEEL_PICK, KitItem.MASTER_PICK),
        HeistKitPlan.deals(OFF, FenceConfig.DEFAULT, GunConfig.DEFAULT, VAULTS).stream()
            .map(KitDeal::item)
            .toList());
  }

  @Test
  @DisplayName("the picks are dear, and a Master Pick is dearer than a Steel Pick")
  void picksCostAHighPrice() {
    final List<KitDeal> deals =
        HeistKitPlan.deals(OFF, FenceConfig.DEFAULT, GunConfig.DEFAULT, VAULTS);

    assertTrue(deals.get(0).emeralds() > 16);
    assertTrue(deals.get(1).emeralds() > deals.get(0).emeralds());
    assertTrue(deals.get(1).emeralds() <= 64);
  }

  @Test
  @DisplayName("with vaults on a Fence can be found, so a master sells no picks")
  void onSellsNoPicks() {
    assertTrue(
        HeistKitPlan.deals(ON, FenceConfig.DEFAULT, GunConfig.DEFAULT, VAULTS).stream()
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
    assertTrue(HeistKitPlan.noFenceCanBeFound(ON, with(FenceConfig.HIDEOUT_CHANCE, 0).fence()));
  }

  @Test
  @DisplayName("with a Fence to be found a master keeps only the honest starter kit")
  void onSellsTheStarterKit() {
    assertEquals(
        List.of(KitItem.STETHOSCOPE, KitItem.SURVEY_MAP, KitItem.SURVEY_MAP),
        HeistKitPlan.deals(ON, FenceConfig.DEFAULT, GunConfig.DEFAULT, VAULTS).stream()
            .map(KitDeal::item)
            .toList());
  }

  @Test
  @DisplayName("with the Fence on a master sells the Waystation map and the hideout map")
  void fenceOnSellsTheHideoutMap() {
    assertEquals(
        List.of(SurveyTarget.of(VaultTypes.WAYSTATION), SurveyTarget.HIDEOUT),
        HeistKitPlan.deals(ON, FenceConfig.DEFAULT, GunConfig.DEFAULT, VAULTS).stream()
            .flatMap(deal -> deal.survey().stream())
            .toList());
  }

  @Test
  @DisplayName("with the Fence off or vaults off a master sells no hideout map")
  void noFenceNoHideoutMap() {
    final List<KitDeal> fenceOff =
        HeistKitPlan.deals(
            ON, with(FenceConfig.FENCE_ENABLED, false).fence(), GunConfig.DEFAULT, VAULTS);
    final List<KitDeal> vaultsOff =
        HeistKitPlan.deals(OFF, FenceConfig.DEFAULT, GunConfig.DEFAULT, VAULTS);
    assertTrue(
        Stream.concat(fenceOff.stream(), vaultsOff.stream())
            .noneMatch(deal -> deal.survey().equals(Optional.of(SurveyTarget.HIDEOUT))));
  }

  @Test
  @DisplayName("with the Fence off a master sells every tool and one map per structure")
  void noFenceSellsEverything() {
    final FenceConfig off = with(FenceConfig.FENCE_ENABLED, false).fence();
    final List<KitDeal> deals = HeistKitPlan.deals(ON, off, GunConfig.DEFAULT, VAULTS);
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
    assertEquals(23, deals.stream().filter(deal -> deal.survey().isEmpty()).count());
  }

  @Test
  @DisplayName("with the Fence off a master sells all the heist gear at the Fence's prices")
  void noFenceSellsTheGear() {
    final List<String> gear =
        HeistKitPlan.deals(
                ON, with(FenceConfig.FENCE_ENABLED, false).fence(), GunConfig.DEFAULT, VAULTS)
            .stream()
            .flatMap(
                deal ->
                    deal.gear().stream()
                        .map(sale -> sale.name() + " " + sale.count() + " for " + deal.emeralds()))
            .toList();
    assertEquals(
        List.of(
            "HEIST_MASK 1 for 4",
            "CROWBAR 1 for 4",
            "NOISEMAKER 4 for 4",
            "COSH 1 for 4",
            "WAX_TABLET 1 for 6",
            "THROWING_KNIFE 8 for 6",
            "TRANQUILLISER_PISTOL 1 for 10",
            "BREACHING_CHARGE 1 for 6",
            "CALTROPS 8 for 6",
            "WIRE_KIT 1 for 6",
            "FIBRE_WIRE 1 for 14",
            "FLARE_GUN 1 for 4",
            "PAINT_MARKER 1 for 6",
            "REDSTONE_JAMMER 1 for 14",
            "NET_LAUNCHER 1 for 18",
            "HARPOON_GUN 1 for 18",
            "GAS_LAUNCHER 1 for 18",
            "BLUEPRINT 1 for 2"),
        gear);
  }

  @Test
  @DisplayName("with a Fence to be found, or vaults off, a master sells no heist gear")
  void fenceOnOrVaultsOffSellsNoGear() {
    assertTrue(
        Stream.concat(
                HeistKitPlan.deals(ON, FenceConfig.DEFAULT, GunConfig.DEFAULT, VAULTS).stream(),
                HeistKitPlan.deals(
                    OFF, with(FenceConfig.FENCE_ENABLED, false).fence(), GunConfig.DEFAULT, VAULTS)
                    .stream())
            .allMatch(deal -> deal.gear().isEmpty()));
  }

  @Test
  @DisplayName("a structure that does not generate has no map")
  void onlyGeneratingStructures() {
    final VaultConfig noBank = with(VaultConfig.BANK_ENABLED, false).vaults();
    assertFalse(surveys(noBank).contains(VaultTypes.BANK));
    final VaultConfig noSeals =
        with(VaultConfig.BANK_ENABLED, false, VaultConfig.DEEP_RESERVE_ENABLED, false).vaults();
    assertFalse(surveys(noSeals).contains(VaultTypes.BLACK_TREASURY));
  }

  @Test
  @DisplayName("drillEnabled off takes the drill off the shelf")
  void noDrillOff() {
    assertTrue(
        HeistKitPlan.deals(
                with(VaultConfig.DRILL_ENABLED, false).vaults(),
                FenceConfig.DEFAULT,
                GunConfig.DEFAULT,
                VAULTS)
            .stream()
            .noneMatch(deal -> deal.item() == KitItem.THERMAL_DRILL));
  }

  @Test
  @DisplayName("maps are sold cheapest first, at the price each vault type names")
  void pricesComeFromTheData() {
    final List<Integer> prices =
        HeistKitPlan.deals(
                ON, with(FenceConfig.FENCE_ENABLED, false).fence(), GunConfig.DEFAULT, VAULTS)
            .stream()
            .filter(deal -> deal.survey().isPresent())
            .map(KitDeal::emeralds)
            .toList();
    assertEquals(List.of(8, 12, 16, 24, 28, 32), prices);
  }

  @Test
  @DisplayName("with guns off a master who stands in for the Fence sells no gun either")
  void gunsOff() {
    final FenceConfig noFence = with(FenceConfig.FENCE_ENABLED, false).fence();
    final List<KitDeal> usual = HeistKitPlan.deals(ON, noFence, GunConfig.DEFAULT, VAULTS);
    final List<KitDeal> left =
        HeistKitPlan.deals(ON, noFence, with(GunConfig.GUNS_ENABLED, false).guns(), VAULTS);
    assertEquals(7, usual.size() - left.size());
    assertTrue(usual.containsAll(left));
  }
}
