package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.crew.CrewTestSupport;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.loot.BonusPool;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.StolenStamp;
import com.grahambartley.heistcraft.vault.loot.VaultLootRoll;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class BonusPoolGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-bonus-pool";
  private static final int LIMIT = 120;
  private static final int FULL = 100;
  private static final int SHARE_OF_TWO = 75;
  private static final int HALF = 50;
  private static final int POOLS = 1_000;
  private static final ChunkPos FIXED_SITE = new ChunkPos(4_300_000, 4_300_000);
  private static final UUID FIXED_PLAYER = new UUID(410L, 411L);
  private static final BlockPos TOP_BOX = new BlockPos(6, 1, 7);
  private static final BlockPos BONUS_BOX = new BlockPos(3, 1, 7);
  private static final BlockPos LOCKER = new BlockPos(6, 2, 7);
  private static final BlockPos SECOND_LOCKER = new BlockPos(3, 2, 7);

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity survivor(final TestContext context) {
    return ConnectedTestPlayer.join(context)
        .inSurvival()
        .standingAt(context, new BlockPos(5, 1, 7))
        .player();
  }

  private static List<ItemStack> opened(
      final TestContext context, final ServerPlayerEntity player, final BlockPos box) {
    VaultLootSupport.use(context, player, box);
    final List<ItemStack> shown = VaultLootSupport.shown(player);
    player.closeHandledScreen();
    return shown;
  }

  private static List<ItemStack> table(
      final TestContext context,
      final VaultTestRig rig,
      final ServerPlayerEntity player,
      final BlockPos box,
      final DepositBoxKind kind,
      final int percent) {
    return VaultLootRoll.roll(
        context.getWorld(),
        rig.site(),
        context.getAbsolutePos(box),
        kind,
        player,
        player.getUuid(),
        percent);
  }

  private static List<ItemStack> withBonus(
      final TestContext context,
      final VaultTestRig rig,
      final ServerPlayerEntity player,
      final BlockPos box,
      final DepositBoxKind kind,
      final int percent) {
    final List<ItemStack> all = new ArrayList<>(table(context, rig, player, box, kind, percent));
    final List<ItemStack> bonus =
        BonusPool.roll(
            context.getWorld(),
            rig.site(),
            context.getAbsolutePos(box),
            player,
            player.getUuid(),
            percent);
    if (percent == FULL) {
      context.assertFalse(bonus.isEmpty(), "A bonus pool should pay something");
    }
    all.addAll(bonus);
    return all;
  }

  private static void assertSame(
      final TestContext context,
      final List<ItemStack> shown,
      final List<ItemStack> expected,
      final String message) {
    context.assertTrue(
        ItemStack.stacksEqual(shown, expected), message + ": " + shown + " not " + expected);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aQuietRunGetsTheBonusFromItsBoxAndNotAgainFromALocker(final TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultLootSupport.place(context, TOP_BOX, DepositBoxKind.TOP);
    VaultLootSupport.place(context, BONUS_BOX, DepositBoxKind.BONUS);
    VaultLootSupport.place(context, LOCKER, DepositBoxKind.LOCKER);
    final ServerPlayerEntity player = survivor(context);
    VaultLootSupport.use(context, player, TOP_BOX);
    VaultLootSupport.takeOne(player);
    player.closeHandledScreen();
    assertSame(
        context,
        opened(context, player, BONUS_BOX),
        withBonus(context, rig, player, BONUS_BOX, DepositBoxKind.BONUS, FULL),
        "The bonus box should pay its table and the pool");
    rig.heatTo(VaultConfig.HEAT_ALARM.defaultValue());
    assertSame(
        context,
        opened(context, player, LOCKER),
        table(context, rig, player, LOCKER, DepositBoxKind.LOCKER, FULL),
        "A locker should not pay the pool again");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aLoudCrewEachGetTheirShareOfTheBonusFromTheirFirstLocker(final TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultLootSupport.place(context, LOCKER, DepositBoxKind.LOCKER);
    VaultLootSupport.place(context, SECOND_LOCKER, DepositBoxKind.LOCKER);
    final ServerPlayerEntity leader = survivor(context);
    final ServerPlayerEntity member = survivor(context);
    CrewTestSupport.crewOf(leader, member);
    rig.spendInside(VaultRun.EARNING_SECONDS, leader, member);
    rig.heatTo(VaultConfig.HEAT_ALARM.defaultValue());
    for (final ServerPlayerEntity player : List.of(leader, member)) {
      assertSame(
          context,
          opened(context, player, LOCKER),
          withBonus(context, rig, player, LOCKER, DepositBoxKind.LOCKER, SHARE_OF_TWO),
          "The first locker should pay a crew share of its table and the pool");
      assertSame(
          context,
          opened(context, player, SECOND_LOCKER),
          table(context, rig, player, SECOND_LOCKER, DepositBoxKind.LOCKER, SHARE_OF_TWO),
          "The second locker should pay its table alone");
    }
    CrewTestSupport.disband(context.getWorld().getServer(), leader, member);
    rig.finish(leader, member);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCrewmateWaitsAMinuteForALocker(final TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultLootSupport.place(context, LOCKER, DepositBoxKind.LOCKER);
    final ServerPlayerEntity leader = survivor(context);
    final ServerPlayerEntity late = survivor(context);
    CrewTestSupport.crewOf(leader, late);
    rig.spendInside(VaultRun.EARNING_SECONDS - 1, late);
    rig.heatTo(VaultConfig.HEAT_ALARM.defaultValue());
    VaultLootSupport.use(context, late, LOCKER);
    context.assertFalse(VaultLootSupport.isViewing(late), "59 seconds inside is not enough");
    context.assertFalse(
        rig.site().run().paidBonus(late.getUuid()), "A locker that stays shut pays no bonus");
    rig.spendInside(1, late);
    VaultLootSupport.use(context, late, LOCKER);
    context.assertTrue(VaultLootSupport.isViewing(late), "A full minute inside opens it");
    late.closeHandledScreen();
    CrewTestSupport.disband(context.getWorld().getServer(), leader, late);
    rig.finish(leader, late);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void halfAShareRollsHalfTheBonusAndItsEmeraldsAreStolen(final TestContext context) {
    final ServerPlayerEntity player = survivor(context);
    for (final RegistryKey<VaultType> type :
        List.of(VaultTypes.WAYSTATION, VaultTypes.CUSTOMS_HOUSE)) {
      final int full = bonusStacks(context, type, player, FULL);
      final int half = bonusStacks(context, type, player, HALF);
      context.assertTrue(full >= POOLS && full <= POOLS * 2, "Full pools rolled " + full);
      context.assertTrue(
          half * 2 > full * 0.9 && half * 2 < full * 1.1,
          "Half a share rolled " + half + " stacks against " + full);
    }
    ConnectedTestPlayer.finish(context, player);
  }

  private static int bonusStacks(
      final TestContext context,
      final RegistryKey<VaultType> type,
      final ServerPlayerEntity player,
      final int percent) {
    final VaultSite site =
        VaultSite.fresh(
            FIXED_SITE,
            type,
            new BlockBox(BlockPos.ORIGIN),
            List.of(new BlockBox(BlockPos.ORIGIN)),
            BlockPos.ORIGIN);
    int stacks = 0;
    for (int run = 0; run < POOLS; run++) {
      for (final ItemStack stack :
          BonusPool.roll(
              context.getWorld(),
              VaultLootSupport.inRun(site, type, run),
              BlockPos.ORIGIN,
              player,
              FIXED_PLAYER,
              percent)) {
        stacks++;
        context.assertTrue(
            StolenStamp.isStolen(stack) == stack.isOf(Items.EMERALD),
            "Only the pool's emeralds should be stamped stolen, not " + stack);
      }
    }
    return stacks;
  }
}
