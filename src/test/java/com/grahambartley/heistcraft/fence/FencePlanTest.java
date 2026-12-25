package com.grahambartley.heistcraft.fence;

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
import com.grahambartley.heistcraft.vault.kit.gear.GearSale;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.registry.RegistryKey;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FencePlanTest {

  private static final VaultConfig ON = VaultConfig.DEFAULT;
  private static final VaultConfig OFF = with(VaultConfig.VAULTS_ENABLED, false).vaults();

  private static final List<String> GUN_GEAR =
      List.of(
          "FLARE_GUN",
          "TRANQUILLISER_PISTOL",
          "PAINT_MARKER",
          "REDSTONE_JAMMER",
          "NET_LAUNCHER",
          "HARPOON_GUN",
          "GAS_LAUNCHER");

  private static List<FenceGood> goods(final int level, final VaultConfig vaults) {
    return FencePlan.deals(
            level, vaults, FenceConfig.DEFAULT, GunConfig.DEFAULT, ShippedVaultTypes.all(), 0)
        .stream()
        .map(FenceDeal::good)
        .toList();
  }

  private static List<String> sold(final int level, final VaultConfig vaults) {
    return FencePlan.deals(
            level, vaults, FenceConfig.DEFAULT, GunConfig.DEFAULT, ShippedVaultTypes.all(), 0)
        .stream()
        .map(deal -> deal.gear().map(GearSale::name).orElse(deal.good().name()))
        .toList();
  }

  @ParameterizedTest
  @CsvSource({"1,10", "2,16", "3,25", "4,30", "5,32"})
  @DisplayName("each level adds to what a Fence sells")
  void levelsAdd(final int level, final int deals) {
    assertEquals(deals, goods(level, ON).size());
  }

  @Test
  @DisplayName(
      "with vaults off a Fence keeps trading, without maps, Blueprints, drills or laundering")
  void vaultsOff() {
    assertEquals(
        List.of(
            "ROPE_CUTTERS",
            "HEIST_MASK",
            "CROWBAR",
            "NOISEMAKER",
            "COSH",
            "FLARE_GUN",
            "STEEL_PICK",
            "WAX_TABLET",
            "THROWING_KNIFE",
            "TRANQUILLISER_PISTOL",
            "PAINT_MARKER",
            "MASTER_PICK",
            "LOCK_OIL",
            "BREACHING_CHARGE",
            "CALTROPS",
            "WIRE_KIT",
            "FIBRE_WIRE",
            "REDSTONE_JAMMER",
            "SOFT_BOOTS",
            "MANACLES",
            "NET_LAUNCHER",
            "HARPOON_GUN",
            "GAS_LAUNCHER",
            "SIGNET"),
        sold(5, OFF));
  }

  @Test
  @DisplayName("with the Fence off he keeps trading, and laundering has no purpose")
  void fenceOff() {
    final List<FenceDeal> deals =
        FencePlan.deals(
            5,
            ON,
            with(FenceConfig.FENCE_ENABLED, false).fence(),
            GunConfig.DEFAULT,
            ShippedVaultTypes.all(),
            0);
    assertEquals(31, deals.size());
    assertTrue(deals.stream().noneMatch(deal -> deal.good() == FenceGood.LAUNDERED_EMERALDS));
  }

  @ParameterizedTest
  @CsvSource({
    "HEIST_MASK,1,1,4",
    "CROWBAR,1,1,4",
    "NOISEMAKER,1,4,4",
    "COSH,1,1,4",
    "WAX_TABLET,2,1,6",
    "THROWING_KNIFE,2,8,6",
    "TRANQUILLISER_PISTOL,2,1,10",
    "BREACHING_CHARGE,3,1,6",
    "CALTROPS,3,8,6",
    "WIRE_KIT,3,1,6",
    "FIBRE_WIRE,3,1,14",
    "FLARE_GUN,1,1,4",
    "PAINT_MARKER,2,1,6",
    "REDSTONE_JAMMER,3,1,14",
    "NET_LAUNCHER,4,1,18",
    "HARPOON_GUN,4,1,18",
    "GAS_LAUNCHER,4,1,18",
    "BLUEPRINT,1,1,2"
  })
  @DisplayName("heist gear is sold at the PRD level and price, throwables in packs")
  void gearLevels(final GearSale gear, final int level, final int count, final int emeralds) {
    final FenceDeal deal =
        FencePlan.deals(5, ON, FenceConfig.DEFAULT, GunConfig.DEFAULT, ShippedVaultTypes.all(), 0)
            .stream()
            .filter(sold -> sold.gear().equals(Optional.of(gear)))
            .findFirst()
            .orElseThrow();
    assertEquals(level, deal.level());
    assertEquals(count, deal.count());
    assertEquals(emeralds, deal.emeralds());
    assertFalse(sold(level - 1, ON).contains(gear.name()));
  }

  @ParameterizedTest
  @CsvSource({
    "true,true,true,true",
    "false,true,true,false",
    "true,false,true,false",
    "true,true,false,false"
  })
  @DisplayName("stolen money is only held apart with vaults, the Fence and the rule all on")
  void stolenMoneyRule(
      final boolean vaultsOn,
      final boolean fenceOn,
      final boolean stolenOnly,
      final boolean holds) {
    assertEquals(
        holds,
        FencePlan.stolenMoneyRuleHolds(
            with(VaultConfig.VAULTS_ENABLED, vaultsOn).vaults(),
            with(FenceConfig.FENCE_ENABLED, fenceOn, FenceConfig.STOLEN_ONLY, stolenOnly).fence()));
  }

  @Test
  @DisplayName("no drill is sold while drills are off")
  void drillOff() {
    assertFalse(
        goods(5, with(VaultConfig.DRILL_ENABLED, false).vaults())
            .contains(FenceGood.THERMAL_DRILL));
  }

  @Test
  @DisplayName("no laundering with the stolen rule off")
  void noLaundering() {
    assertTrue(
        FencePlan.deals(
                1,
                ON,
                with(FenceConfig.STOLEN_ONLY, false).fence(),
                GunConfig.DEFAULT,
                ShippedVaultTypes.all(),
                0)
            .stream()
            .noneMatch(deal -> deal.good() == FenceGood.LAUNDERED_EMERALDS));
  }

  @Test
  @DisplayName("prices scale, never leave one slot, and leave the laundering rate alone")
  void pricesScale() {
    final List<FenceDeal> dear =
        FencePlan.deals(
            5,
            ON,
            with(FenceConfig.FENCE_PRICE_SCALE, 400).fence(),
            GunConfig.DEFAULT,
            ShippedVaultTypes.all(),
            0);
    assertTrue(
        dear.stream().allMatch(deal -> deal.emeralds() <= FencePlan.MOST_EMERALDS_IN_A_SLOT));
    assertEquals(FencePlan.STOLEN_PER_LAUNDERED_EMERALD, dear.get(0).emeralds());
  }

  @Test
  @DisplayName("the Bank map comes before the Deep Reserve map, and that before the Treasury")
  void mapsClimb() {
    final List<RegistryKey<VaultType>> maps =
        FencePlan.deals(5, ON, FenceConfig.DEFAULT, GunConfig.DEFAULT, ShippedVaultTypes.all(), 0)
            .stream()
            .flatMap(deal -> deal.survey().stream())
            .toList();
    assertEquals(
        List.of(
            VaultTypes.CUSTOMS_HOUSE,
            VaultTypes.MINT,
            VaultTypes.BANK,
            VaultTypes.DEEP_RESERVE,
            VaultTypes.BLACK_TREASURY),
        maps);
  }

  @Test
  @DisplayName("within a level goods come before maps, so the Signet leads level 5")
  void goodsBeforeMaps() {
    final List<FenceDeal> top =
        FencePlan.deals(5, ON, FenceConfig.DEFAULT, GunConfig.DEFAULT, ShippedVaultTypes.all(), 0)
            .stream()
            .filter(deal -> deal.level() == 5)
            .toList();
    assertEquals(
        List.of(FenceGood.SIGNET, FenceGood.SURVEY_MAP),
        top.stream().map(FenceDeal::good).toList());
    assertEquals(Optional.of(VaultTypes.BLACK_TREASURY), top.get(1).survey());
  }

  @Test
  @DisplayName("maps at the same level and price are ordered by id")
  void tiesGoById() {
    final Map<RegistryKey<VaultType>, VaultType> types = new LinkedHashMap<>();
    final VaultType mint = ShippedVaultTypes.of(VaultTypes.MINT);
    types.put(VaultTypes.key("zinc_works"), mint);
    types.put(VaultTypes.MINT, mint);
    assertEquals(
        List.of(VaultTypes.MINT, VaultTypes.key("zinc_works")),
        FencePlan.deals(1, ON, FenceConfig.DEFAULT, GunConfig.DEFAULT, types, 0).stream()
            .flatMap(deal -> deal.survey().stream())
            .toList());
  }

  @ParameterizedTest
  @CsvSource({"1,100,8", "2,100,16", "3,100,32", "3,50,16", "3,400,64"})
  @DisplayName("a Novice lowers a wanted level for a price that climbs with it")
  void wantedNotice(final int wantedLevel, final int priceScale, final int emeralds) {
    final List<FenceDeal> notices =
        FencePlan.deals(
                1,
                ON,
                with(FenceConfig.FENCE_PRICE_SCALE, priceScale).fence(),
                GunConfig.DEFAULT,
                ShippedVaultTypes.all(),
                wantedLevel)
            .stream()
            .filter(deal -> deal.good() == FenceGood.WANTED_NOTICE)
            .toList();
    assertEquals(1, notices.size());
    assertEquals(emeralds, notices.getFirst().emeralds());
    assertEquals(1, notices.getFirst().stock());
  }

  @Test
  @DisplayName("a player nobody wants is not offered a wanted notice")
  void noNoticeForTheClean() {
    assertFalse(goods(5, ON).contains(FenceGood.WANTED_NOTICE));
  }

  @Test
  @DisplayName("with guns off a Fence sells no gun of any kind, and everything else as usual")
  void gunsOff() {
    final List<String> usual = sold(5, ON);
    final List<String> left =
        FencePlan.deals(
                5,
                ON,
                FenceConfig.DEFAULT,
                with(GunConfig.GUNS_ENABLED, false).guns(),
                ShippedVaultTypes.all(),
                0)
            .stream()
            .map(deal -> deal.gear().map(GearSale::name).orElse(deal.good().name()))
            .toList();
    assertEquals(usual.stream().filter(name -> !GUN_GEAR.contains(name)).toList(), left);
    assertTrue(usual.containsAll(GUN_GEAR));
  }
}
