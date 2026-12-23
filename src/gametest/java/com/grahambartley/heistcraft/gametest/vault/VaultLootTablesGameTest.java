package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.deed.DeedRecord;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.loot.VaultLootRoll;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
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
  private static final int PICK_SHARES = 400;
  private static final int FEWEST_PICKS = 15;
  private static final int MOST_PICKS = 75;
  private static final List<RegistryKey<VaultType>> PICK_PAYING_VAULTS =
      List.of(
          VaultTypes.WAYSTATION,
          VaultTypes.CUSTOMS_HOUSE,
          VaultTypes.MINT,
          VaultTypes.DEEP_RESERVE);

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
    final List<ItemStack> all = new ArrayList<>();
    for (int roll = 0; roll < times; roll++) {
      all.addAll(
          VaultLootRoll.roll(
              context.getWorld(),
              site,
              context.getAbsolutePos(BOX),
              context.getBlockState(BOX).get(DepositBoxBlock.KIND),
              player,
              UUID.randomUUID(),
              100));
    }
    return all;
  }

  private static int count(final List<ItemStack> stacks, final Item item) {
    return stacks.stream().filter(stack -> stack.isOf(item)).mapToInt(ItemStack::getCount).sum();
  }

  private static VaultSite as(final VaultSite site, final RegistryKey<VaultType> type) {
    return inRun(site, type, site.runs());
  }

  private static VaultSite inRun(
      final VaultSite site, final RegistryKey<VaultType> type, final int run) {
    return new VaultSite(
        site.key(),
        type,
        site.bounds(),
        site.wards(),
        site.entrance(),
        site.fixtures(),
        site.run(),
        site.shift(),
        run,
        site.rooms(),
        site.sockets());
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-loot-tables", tickLimit = LIMIT)
  public void everyTablePaysAndRelicsComeOnlyFromTheTreasury(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    final ServerPlayerEntity player = survivor(context);
    for (final RegistryKey<VaultType> type :
        VaultTypes.all(context.getWorld().getRegistryManager()).keySet()) {
      if (type == VaultTypes.BANK) {
        continue;
      }
      final List<ItemStack> rolled = new ArrayList<>();
      for (int run = 0; run < MANY_ROLLS; run++) {
        rolled.addAll(rollMany(context, inRun(rig.site(), type, run), player, 1));
      }
      context.assertFalse(rolled.isEmpty(), type + " should pay");
      final boolean treasury = type == VaultTypes.BLACK_TREASURY;
      for (final Item relic :
          List.of(VaultItems.whisperPick(), VaultItems.vaultCrown(), VaultItems.skeletonKey())) {
        context.assertTrue(
            count(rolled, relic) > 0 == treasury,
            relic + " should come only from the Black Treasury, but " + type + " differs");
      }
    }
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-loot-picks", tickLimit = LIMIT)
  public void aboutOnePickPaysPerTenSharesAndMasterPicksOnlyDeep(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final ServerPlayerEntity player = survivor(context);
    for (final RegistryKey<VaultType> type : PICK_PAYING_VAULTS) {
      final List<ItemStack> rolled = rollMany(context, as(rig.site(), type), player, PICK_SHARES);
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
    VaultLootSupport.withVaults(
        vaults -> vaults.withDeepReserveEnabled(false).withSealsPerReserve(2),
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
    VaultLootSupport.withVaults(
        vaults -> vaults.withDeedChance(100),
        () -> {
          final ItemStack deed =
              rollMany(context, rig.site(), player, 1).stream()
                  .filter(stack -> stack.isOf(VaultItems.deed()))
                  .findFirst()
                  .orElseThrow();
          final DeedRecord record = deed.get(VaultItems.deedRecord());
          context.assertTrue(
              record != null && record.site() == rig.site().key(), "A Deed names its site");
        });
    VaultLootSupport.withVaults(
        vaults -> vaults.withDeedChance(100).withDeedsEnabled(false),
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
    VaultLootSupport.withVaults(
        vaults -> vaults.withVaultLootScale(25),
        () -> low.addAll(rollMany(context, rig.site(), player, 20)));
    VaultLootSupport.withVaults(
        vaults -> vaults.withVaultLootScale(400),
        () -> high.addAll(rollMany(context, rig.site(), player, 20)));
    context.assertTrue(high.size() > low.size() * 2, "A higher scale should roll more");
    context.assertTrue(
        count(low, VaultItems.whisperPick())
                + count(low, VaultItems.vaultCrown())
                + count(low, VaultItems.skeletonKey())
            == 20,
        "A low scale should keep the relic pool");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-loot-shared", tickLimit = LIMIT)
  public void withPerPlayerLootOffTwoPlayersShareOneRoll(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final ServerPlayerEntity first = survivor(context);
    final ServerPlayerEntity second = survivor(context);
    VaultLootSupport.withVaults(
        vaults -> vaults.withPerPlayerLoot(false),
        () -> {
          VaultLootSupport.use(context, first, BOX);
          VaultLootSupport.use(context, second, BOX);
          final int rolled = VaultLootSupport.total(VaultLootSupport.shown(first));
          context.assertTrue(
              ItemStack.stacksEqual(VaultLootSupport.shown(first), VaultLootSupport.shown(second)),
              "Both should see one roll");
          VaultLootSupport.takeEverything(first);
          VaultLootSupport.takeEverything(second);
          context.assertTrue(
              VaultLootSupport.carried(first) + VaultLootSupport.carried(second) == rolled,
              "One shared roll should not be paid twice");
          context.assertTrue(
              box.share(DepositBoxBlockEntity.SHARED_SHARE).orElseThrow().isEmpty(), "Now empty");
          first.closeHandledScreen();
          second.closeHandledScreen();
        });
    rig.finish(first, second);
  }
}
