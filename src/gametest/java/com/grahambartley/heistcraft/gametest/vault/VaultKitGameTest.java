package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.gametest.AdvancementTestSupport;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.LocksmithTestSupport;
import com.grahambartley.heistcraft.gametest.TestSettings;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.locksmith.LocksmithTrades;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.alarm.BellPullBlock;
import com.grahambartley.heistcraft.vault.alarm.VaultAlarmBlocks;
import com.grahambartley.heistcraft.vault.alarm.VaultBells;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.kit.SurveyTarget;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BellBlock;
import net.minecraft.block.Blocks;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.MerchantScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class VaultKitGameTest implements FabricGameTest {

  private static final String BATCH = "vault-kit";
  private static final String TRADE_BATCH = "vault-kit-trades";
  private static final int LIMIT = 100;
  private static final BlockPos BELL = new BlockPos(0, 3, 2);
  private static final BlockPos PULL = new BlockPos(0, 1, 2);
  private static final BlockPos STALL = new BlockPos(2, 1, 2);
  private static final BlockPos BUYER = new BlockPos(1, 1, 2);
  private static final int PLENTY = 64;
  private static final int BANK_MAP_PRICE = 24;

  private static void useOnThePull(
      final TestContext context, final ServerPlayerEntity player, final BlockPos bell) {
    player.interactionManager.interactBlock(
        player,
        context.getWorld(),
        player.getMainHandStack(),
        Hand.MAIN_HAND,
        new BlockHitResult(Vec3d.ofCenter(bell), Direction.UP, bell, false));
  }

  private static List<ItemStack> kitSoldBy(final VillagerEntity locksmith) {
    return locksmith.getOffers().stream()
        .map(offer -> offer.getSellItem())
        .filter(VaultKit::isKit)
        .toList();
  }

  private static boolean onlyPicksSoldBy(final VillagerEntity locksmith) {
    final List<ItemStack> sold = kitSoldBy(locksmith);
    return sold.size() == 2
        && sold.stream().anyMatch(stack -> stack.isOf(LockItems.steelPick()))
        && sold.stream().anyMatch(stack -> stack.isOf(LockItems.masterPick()));
  }

  private static Set<SurveyTarget> surveysSoldBy(final VillagerEntity locksmith) {
    final Set<SurveyTarget> types = new HashSet<>();
    for (final ItemStack sold : kitSoldBy(locksmith)) {
      if (sold.isOf(VaultKit.surveyMap())) {
        types.add(sold.get(VaultKit.surveyTarget()));
      }
    }
    return types;
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void cuttersSilenceOneBellForTheRun(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    context.setBlockState(BELL, Blocks.BELL);
    context.setBlockState(PULL, VaultAlarmBlocks.bellPull());
    rig.with(VaultFixture.BELL, BELL).with(VaultFixture.BELL_PULL, PULL);
    final BlockPos bell = context.getAbsolutePos(BELL);
    final BlockPos pull = context.getAbsolutePos(PULL);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, BUYER).player();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(VaultKit.ropeCutters()));

    useOnThePull(context, player, pull);

    context.assertTrue(
        context.getBlockState(PULL).get(BellPullBlock.CUT), "A cut pull should look cut");
    context.assertTrue(rig.site().run().cutBells().contains(bell), "The rope should be cut");
    context.assertTrue(VaultBells.isCut(context.getWorld(), bell), "The bell should read as cut");
    context.assertTrue(rig.site().run().band() == HeatBand.QUIET, "Cutting should ring nothing");
    context.assertTrue(player.getMainHandStack().getDamage() == 1, "Each cut wears the cutters");
    useOnThePull(context, player, pull);
    context.assertTrue(player.getMainHandStack().getDamage() == 1, "A cut rope costs nothing");
    ((BellBlock) Blocks.BELL).ring(player, context.getWorld(), bell, Direction.NORTH);
    context.assertTrue(rig.site().run().band() == HeatBand.QUIET, "A cut bell stays silent");

    VaultSites.of(context.getWorld()).updateRun(rig.site().key(), VaultRun::rearmed);

    context.assertFalse(VaultBells.isCut(context.getWorld(), bell), "Re-arming mends the rope");
    rig.finish(player);
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void cuttersDoNothingToABellOutsideAVault(TestContext context) {
    context.setBlockState(PULL, VaultAlarmBlocks.bellPull());
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, BUYER).player();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(VaultKit.ropeCutters()));

    useOnThePull(context, player, context.getAbsolutePos(PULL));

    context.assertTrue(player.getMainHandStack().getDamage() == 0, "No rope, no wear");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = TRADE_BATCH, tickLimit = LIMIT)
  public void theKitIsOnTheShelfOnlyWithVaultsOn(TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, BUYER);
    final VillagerEntity master =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.MASTER);

    TestSettings.of(FenceConfig.FENCE_ENABLED, false)
        .and(VaultConfig.VAULTS_ENABLED, false)
        .during(
            context,
            () -> {
              LocksmithTestSupport.trade(player, master);
              context.assertTrue(onlyPicksSoldBy(master), "Vaults off should sell only the picks");
              player.closeHandledScreen();
            });

    TestSettings.of(FenceConfig.FENCE_ENABLED, false)
        .and(VaultConfig.VAULTS_ENABLED, true)
        .and(VaultConfig.BANK_ENABLED, false)
        .during(
            context,
            () -> {
              LocksmithTestSupport.trade(player, master);
              context.assertTrue(
                  kitSoldBy(master).stream().anyMatch(sold -> sold.isOf(VaultKit.thermalDrill())),
                  "A master should sell the drill");
              context.assertTrue(
                  kitSoldBy(master).stream().anyMatch(sold -> sold.isOf(VaultKit.stethoscope())),
                  "A master should sell the stethoscope");
              context.assertTrue(
                  kitSoldBy(master).stream().anyMatch(sold -> sold.isOf(VaultKit.ropeCutters())),
                  "A master should sell the cutters");
              context.assertTrue(
                  surveysSoldBy(master).contains(SurveyTarget.of(VaultTypes.WAYSTATION)),
                  "A structure that generates has a map");
              context.assertFalse(
                  surveysSoldBy(master).contains(SurveyTarget.of(VaultTypes.BANK)),
                  "A structure turned off has no map");
              player.closeHandledScreen();
            });

    TestSettings.of(FenceConfig.FENCE_ENABLED, false)
        .and(VaultConfig.VAULTS_ENABLED, false)
        .during(
            context,
            () -> {
              LocksmithTestSupport.trade(player, master);
              context.assertTrue(onlyPicksSoldBy(master), "Vaults off again should clear the kit");
              player.closeHandledScreen();
            });
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = TRADE_BATCH, tickLimit = LIMIT)
  public void aMasterSellsTheHeistGearOnlyWhenNoFenceCanBeFound(TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, BUYER);
    final VillagerEntity master =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.MASTER);
    final List<Item> gear =
        List.of(
            HeistGear.heistMask(),
            HeistGear.crowbar(),
            HeistGear.noisemaker(),
            HeistGear.waxTablet(),
            HeistGear.breachingCharge(),
            HeistGear.caltrops(),
            HeistGear.wireKit());

    TestSettings.of(VaultConfig.VAULTS_ENABLED, true)
        .during(
            context,
            () -> {
              LocksmithTestSupport.trade(player, master);
              context.assertTrue(
                  kitSoldBy(master).stream().noneMatch(sold -> gear.contains(sold.getItem())),
                  "With a Fence about, a master should sell no heist gear");
              player.closeHandledScreen();
            });

    TestSettings.of(FenceConfig.FENCE_ENABLED, false)
        .and(VaultConfig.VAULTS_ENABLED, true)
        .during(
            context,
            () -> {
              LocksmithTestSupport.trade(player, master);
              for (final Item item : gear) {
                context.assertTrue(
                    kitSoldBy(master).stream().anyMatch(sold -> sold.isOf(item)),
                    "With no Fence, a master should sell " + item);
              }
              context.assertTrue(
                  kitSoldBy(master).stream()
                      .anyMatch(sold -> sold.isOf(HeistGear.caltrops()) && sold.getCount() == 8),
                  "Caltrops should come in a pack of 8");
              player.closeHandledScreen();
            });
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = TRADE_BATCH, tickLimit = LIMIT)
  public void onlyAMasterSellsTheKit(TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, BUYER);
    final VillagerEntity expert =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.EXPERT);

    TestSettings.of(VaultConfig.VAULTS_ENABLED, true)
        .during(
            context,
            () -> {
              LocksmithTestSupport.trade(player, expert);
              context.assertTrue(kitSoldBy(expert).isEmpty(), "An expert should sell no kit");
              player.closeHandledScreen();
            });
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = TRADE_BATCH, tickLimit = LIMIT)
  public void buyingASurveyMapTakesOnePriceAndKeepsItsType(TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, BUYER);
    final VillagerEntity master =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.MASTER);
    LocksmithTestSupport.giveEmeralds(player, PLENTY);

    TestSettings.of(FenceConfig.FENCE_ENABLED, false)
        .and(VaultConfig.VAULTS_ENABLED, true)
        .during(
            context,
            () -> {
              final MerchantScreenHandler handler = LocksmithTestSupport.trade(player, master);
              LocksmithTestSupport.choose(
                  handler,
                  sold ->
                      sold.isOf(VaultKit.surveyMap())
                          && SurveyTarget.of(VaultTypes.BANK)
                              .equals(sold.get(VaultKit.surveyTarget())));
              LocksmithTestSupport.clickTheResult(handler, player);
              player.closeHandledScreen();
            });

    final ItemStack bought =
        player.getInventory().main.stream()
            .filter(stack -> stack.isOf(VaultKit.surveyMap()))
            .findFirst()
            .orElseThrow();
    context.assertTrue(
        SurveyTarget.of(VaultTypes.BANK).equals(bought.get(VaultKit.surveyTarget())),
        "The map should be for the Bank");
    context.assertTrue(
        LocksmithTestSupport.carried(player, VaultKit.surveyMap()) == 1, "One map should arrive");
    context.assertTrue(
        LocksmithTestSupport.carried(player, Items.EMERALD) == PLENTY - BANK_MAP_PRICE,
        "One map should cost one price");
    ConnectedTestPlayer.finish(context, player);
  }
}
