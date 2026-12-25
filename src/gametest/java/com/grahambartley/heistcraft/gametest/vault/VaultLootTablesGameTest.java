package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestSettings;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.PrizeRoll;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.loot.VaultLootRoll;
import com.grahambartley.heistcraft.vault.site.SiteRecord;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.unique.UniqueItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class VaultLootTablesGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LIMIT = 100;
  private static final BlockPos BOX = new BlockPos(6, 1, 7);
  private static final int MANY_ROLLS = 60;
  private static final int PRIZE_RUNS = 400;
  private static final int PICK_SHARES = 400;
  private static final int FEWEST_PICKS = 15;
  private static final int MOST_PICKS = 75;
  private static final List<RegistryKey<VaultType>> PICK_PAYING_VAULTS =
      List.of(
          VaultTypes.WAYSTATION,
          VaultTypes.CUSTOMS_HOUSE,
          VaultTypes.MINT,
          VaultTypes.DEEP_RESERVE);

  private static Map<RegistryKey<VaultType>, Set<Item>> ownUniques() {
    return Map.of(
        VaultTypes.WAYSTATION, Set.of(UniqueItems.tollKeepersCap()),
        VaultTypes.CUSTOMS_HOUSE, Set.of(UniqueItems.harbourMastersCoat()),
        VaultTypes.MINT, Set.of(UniqueItems.gildingKit()),
        VaultTypes.BANK, Set.of(UniqueItems.bankersWaistcoat()),
        VaultTypes.DEEP_RESERVE, Set.of(UniqueItems.reserveMask()),
        VaultTypes.BLACK_TREASURY,
            Set.of(VaultItems.skeletonKey(), VaultItems.whisperPick(), VaultItems.vaultCrown()));
  }

  private static ServerPlayerEntity survivor(final TestContext context) {
    return ConnectedTestPlayer.join(context)
        .inSurvival()
        .standingAt(context, new BlockPos(5, 1, 7))
        .player();
  }

  private static List<ItemStack> rollMany(
      final TestContext context,
      final VaultSite site,
      final ServerPlayerEntity player,
      final int times) {
    return rollMany(
        context,
        site,
        context.getAbsolutePos(BOX),
        context.getBlockState(BOX).get(DepositBoxBlock.KIND),
        player,
        times);
  }

  private static List<ItemStack> rollMany(
      final TestContext context,
      final VaultSite site,
      final BlockPos box,
      final DepositBoxKind kind,
      final ServerPlayerEntity player,
      final int times) {
    final List<ItemStack> all = new ArrayList<>();
    for (int roll = 0; roll < times; roll++) {
      final UUID owner = new UUID(415L, roll);
      all.addAll(VaultLootRoll.roll(context.getWorld(), site, box, kind, player, owner, 100));
      if (kind == DepositBoxKind.TOP) {
        all.addAll(PrizeRoll.of(context.getWorld(), site, box, player, owner).stacks());
      }
    }
    return all;
  }

  private static int count(final List<ItemStack> stacks, final Item item) {
    return stacks.stream().filter(stack -> stack.isOf(item)).mapToInt(ItemStack::getCount).sum();
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-loot-tables", tickLimit = LIMIT)
  public void everyTablePaysAndEachVaultGivesOnlyItsOwnUniques(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    final ServerPlayerEntity player = survivor(context);
    for (final Map.Entry<RegistryKey<VaultType>, Set<Item>> vault : ownUniques().entrySet()) {
      final List<ItemStack> rolled = new ArrayList<>();
      for (int run = 0; run < PRIZE_RUNS; run++) {
        rolled.addAll(
            rollMany(context, VaultLootSupport.inRun(rig.site(), vault.getKey(), run), player, 1));
      }
      final Set<Item> found =
          rolled.stream()
              .filter(stack -> stack.isIn(VaultItems.UNIQUES))
              .map(ItemStack::getItem)
              .collect(Collectors.toSet());
      context.assertTrue(rolled.size() > found.size(), vault.getKey() + " should pay");
      context.assertEquals(found, vault.getValue(), "uniques from " + vault.getKey().getValue());
    }
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-loot-picks", tickLimit = LIMIT)
  public void aboutOnePickPaysPerTenSharesAndMasterPicksOnlyDeep(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    final ServerPlayerEntity player = survivor(context);
    for (final RegistryKey<VaultType> type : PICK_PAYING_VAULTS) {
      final List<ItemStack> rolled =
          rollMany(
              context,
              VaultLootSupport.keyed(0L, rig.site(), type, 0),
              BlockPos.ORIGIN,
              DepositBoxKind.ORDINARY,
              player,
              PICK_SHARES);
      final int masters = count(rolled, LockItems.masterPick());
      final int picks = count(rolled, LockItems.lockpick()) + masters;
      context.assertTrue(
          picks >= FEWEST_PICKS && picks <= MOST_PICKS,
          type + " paid " + picks + " picks over " + PICK_SHARES + " shares");
      context.assertTrue(
          masters > 0 == (type == VaultTypes.DEEP_RESERVE),
          "Master Picks should come only from the Deep Reserve, but " + type + " differs");
    }
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-loot-tables", tickLimit = LIMIT)
  public void aReserveTopPrizePaysOneSealAndOtherBoxesNone(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.DEEP_RESERVE, LockMetal.DIAMOND);
    final ServerPlayerEntity player = survivor(context);
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    context.assertTrue(
        count(rollMany(context, rig.site(), player, 1), VaultItems.seal()) == 1,
        "A Deep Reserve share should hold one Seal");
    VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    context.assertTrue(
        count(rollMany(context, rig.site(), player, MANY_ROLLS), VaultItems.seal()) == 0,
        "An ordinary box holds no Seal");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-loot-seals", tickLimit = LIMIT)
  public void aBankPaysSealsOnlyWithReservesOff(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.DIAMOND);
    final ServerPlayerEntity player = survivor(context);
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    context.assertTrue(
        count(rollMany(context, rig.site(), player, 5), VaultItems.seal()) == 0,
        "A Bank holds no Seal while Deep Reserves generate");
    TestSettings.of(VaultConfig.DEEP_RESERVE_ENABLED, false)
        .and(VaultConfig.SEALS_PER_RESERVE, 2)
        .during(
            context,
            () ->
                context.assertTrue(
                    count(rollMany(context, rig.site(), player, 1), VaultItems.seal()) == 2,
                    "The Bank's diamond level pays the Seals instead"));
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-loot-deeds", tickLimit = LIMIT)
  public void aTopPrizeCanRollADeedForItsOwnSite(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = survivor(context);
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    TestSettings.of(VaultConfig.DEED_CHANCE, 100)
        .during(
            context,
            () -> {
              final ItemStack deed =
                  rollMany(context, rig.site(), player, 1).stream()
                      .filter(stack -> stack.isOf(VaultItems.deed()))
                      .findFirst()
                      .orElseThrow();
              final SiteRecord record = deed.get(VaultItems.siteRecord());
              context.assertTrue(
                  record != null && record.site() == rig.site().key(), "A Deed names its site");
            });
    TestSettings.of(VaultConfig.DEED_CHANCE, 100)
        .and(VaultConfig.DEEDS_ENABLED, false)
        .during(
            context,
            () ->
                context.assertTrue(
                    count(rollMany(context, rig.site(), player, 5), VaultItems.deed()) == 0,
                    "Deeds off rolls no Deed"));
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-loot-scale", tickLimit = LIMIT)
  public void lootScaleChangesRollsAndKeepsEveryPool(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.BLACK_TREASURY, LockMetal.NETHERITE);
    final ServerPlayerEntity player = survivor(context);
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    final List<ItemStack> low = new ArrayList<>();
    final List<ItemStack> high = new ArrayList<>();
    TestSettings.of(VaultConfig.VAULT_LOOT_SCALE, 25)
        .during(context, () -> low.addAll(rollMany(context, rig.site(), player, 20)));
    TestSettings.of(VaultConfig.VAULT_LOOT_SCALE, 400)
        .during(context, () -> high.addAll(rollMany(context, rig.site(), player, 20)));
    context.assertTrue(high.size() > low.size() * 2, "A higher scale should roll more");
    TestSettings.of(VaultConfig.VAULT_LOOT_SCALE, 25)
        .during(
            context,
            () -> {
              for (int roll = 0; roll < 20; roll++) {
                context.assertFalse(
                    PrizeRoll.of(
                            context.getWorld(),
                            rig.site(),
                            context.getAbsolutePos(BOX),
                            player,
                            new UUID(415L, roll))
                        .ordinary()
                        .isEmpty(),
                    "A low scale should keep the ordinary prize");
              }
            });
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-loot-shared", tickLimit = LIMIT)
  public void withPerPlayerLootOffTwoPlayersShareOneRoll(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final ServerPlayerEntity first = survivor(context);
    final ServerPlayerEntity second = survivor(context);
    TestSettings.of(VaultConfig.PER_PLAYER_LOOT, false)
        .during(
            context,
            () -> {
              VaultLootSupport.use(context, first, BOX);
              VaultLootSupport.use(context, second, BOX);
              final int rolled = VaultLootSupport.total(VaultLootSupport.shown(first));
              context.assertTrue(
                  ItemStack.stacksEqual(
                      VaultLootSupport.shown(first), VaultLootSupport.shown(second)),
                  "Both should see one roll");
              VaultLootSupport.takeEverything(first);
              VaultLootSupport.takeEverything(second);
              context.assertTrue(
                  VaultLootSupport.carried(first) + VaultLootSupport.carried(second) == rolled,
                  "One shared roll should not be paid twice");
              context.assertTrue(
                  box.share(DepositBoxBlockEntity.SHARED_SHARE).orElseThrow().isEmpty(),
                  "Now empty");
              first.closeHandledScreen();
              second.closeHandledScreen();
            });
    rig.finish(first, second);
  }
}
