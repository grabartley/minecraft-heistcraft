package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.stationed;

import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.lock.KeyAccess;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.network.PocketHoldPayload;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.pocket.Pickpocketing;
import com.grahambartley.heistcraft.vault.pocket.PocketLoot;
import com.grahambartley.heistcraft.vault.pocket.PocketRules;
import com.grahambartley.heistcraft.vault.pocket.StaffKeys;
import com.grahambartley.heistcraft.vault.site.PickedPocket;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class PickpocketingGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "pickpocketing";
  private static final int LIMIT = 200;
  private static final int LONG_ENOUGH = PocketRules.TICKS + 2;
  private static final int HALFWAY = PocketRules.TICKS / 2;
  private static final int LONG_SLEEP = 1000;
  private static final int ROLLS = 10_000;
  private static final double SPREAD = 0.02;
  private static final float FACING_EAST = -90.0f;
  private static final float FACING_WEST = 90.0f;
  private static final BlockPos BEHIND = new BlockPos(3, 1, 2);
  private static final BlockPos GUARD = new BlockPos(4, 1, 2);
  private static final BlockPos BESIDE = new BlockPos(4, 1, 1);
  private static final BlockPos OUT_OF_REACH = new BlockPos(1, 1, 2);
  private static final BlockPos ONLOOKER = new BlockPos(7, 1, 2);

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity thief(final TestContext context, final BlockPos at) {
    final ServerPlayerEntity thief =
        ConnectedTestPlayer.join(context, "pickpocket")
            .inSurvival()
            .standingAt(context, at)
            .player();
    thief.getInventory().clear();
    thief.setSneaking(true);
    return thief;
  }

  private static <T extends CountingOrderEntity> T guard(
      final TestContext context,
      final VaultTestRig rig,
      final EntityType<T> type,
      final BlockPos at,
      final float yaw) {
    final T guard = stationed(context, rig, type, at);
    guard.setAiDisabled(true);
    guard.setYaw(yaw);
    guard.setBodyYaw(yaw);
    guard.setHeadYaw(yaw);
    return guard;
  }

  private static CountingOrderEntity bellringer(final TestContext context, final VaultTestRig rig) {
    return guard(context, rig, VaultEnemies.BELLRINGER, GUARD, FACING_EAST);
  }

  private static PickedPocket pocketOf(final VaultTestRig rig, final CountingOrderEntity guard) {
    return rig.site().run().pocketOf(guard.getUuid());
  }

  private static void assertPicking(
      final TestContext context, final ServerPlayerEntity thief, final CountingOrderEntity guard) {
    Pickpocketing.hold(thief, guard.getId());
    context.assertTrue(Pickpocketing.isPicking(thief), "The hand should go into the pocket");
  }

  private static void assertRefused(
      final TestContext context,
      final ServerPlayerEntity thief,
      final CountingOrderEntity guard,
      final String why) {
    Pickpocketing.hold(thief, guard.getId());
    context.assertFalse(Pickpocketing.isPicking(thief), why);
  }

  private static void finishesPicking(
      final TestContext context, final ServerPlayerEntity thief, final Runnable then) {
    when(
        context,
        LONG_ENOUGH,
        () -> !Pickpocketing.isPicking(thief),
        "The pocket should be picked in time",
        then);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardWhoHasNotNoticedLosesOneThing(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity thief = thief(context, BEHIND);
    final CountingOrderEntity guard = bellringer(context, rig);
    assertPicking(context, thief, guard);
    finishesPicking(
        context,
        thief,
        () -> {
          final List<ItemStack> taken =
              thief.getInventory().main.stream().filter(stack -> !stack.isEmpty()).toList();
          context.assertEquals(taken.size(), 1, "things taken");
          context.assertTrue(
              pocketOf(rig, guard).robbedBy(thief.getUuid()), "The run should remember the thief");
          rig.finish(thief);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardWhoHasNoticedKeepsHisPocket(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity thief = thief(context, BEHIND);
    final CountingOrderEntity guard = bellringer(context, rig);
    HeistWatchers.alert(guard, thief);
    assertRefused(context, thief, guard, "A guard who has noticed should not be robbed");
    rig.finish(thief);
  }

  private static void stopsHalfway(
      final TestContext context, final BiConsumer<ServerPlayerEntity, CountingOrderEntity> how) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity thief = thief(context, BEHIND);
    final CountingOrderEntity guard = bellringer(context, rig);
    assertPicking(context, thief, guard);
    context.waitAndRun(
        HALFWAY,
        () -> {
          context.assertTrue(Pickpocketing.isPicking(thief), "The hand should still be in there");
          how.accept(thief, guard);
          context.waitAndRun(
              LONG_ENOUGH,
              () -> {
                context.assertFalse(Pickpocketing.isPicking(thief), "The hold should have ended");
                context.assertTrue(thief.getInventory().isEmpty(), "Nothing should be taken");
                context.assertFalse(
                    pocketOf(rig, guard).robbedBy(thief.getUuid()), "He may try again");
                rig.finish(thief);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void lettingGoTakesNothing(final TestContext context) {
    stopsHalfway(context, (thief, guard) -> Pickpocketing.hold(thief, PocketHoldPayload.NOBODY));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void standingUpTakesNothing(final TestContext context) {
    stopsHalfway(context, (thief, guard) -> thief.setSneaking(false));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void movingAwayTakesNothing(final TestContext context) {
    stopsHalfway(
        context, (thief, guard) -> ConnectedTestPlayer.stand(context, thief, OUT_OF_REACH));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void beingNoticedTakesNothing(final TestContext context) {
    stopsHalfway(context, (thief, guard) -> HeistWatchers.alert(guard, thief));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void twoPlayersEachRobTheSameGuardOnce(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity first = thief(context, BEHIND);
    final ServerPlayerEntity second = thief(context, BESIDE);
    final CountingOrderEntity guard = bellringer(context, rig);
    assertPicking(context, first, guard);
    assertPicking(context, second, guard);
    finishesPicking(
        context,
        first,
        () ->
            finishesPicking(
                context,
                second,
                () -> {
                  context.assertFalse(first.getInventory().isEmpty(), "The first gets something");
                  context.assertFalse(second.getInventory().isEmpty(), "The second does too");
                  assertRefused(context, first, guard, "The first has had his turn");
                  assertRefused(context, second, guard, "The second has had his turn");
                  rig.finish(first, second);
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardWhoSeesAHandInAnotherPocketIsAlerted(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity thief = thief(context, BEHIND);
    final CountingOrderEntity guard = bellringer(context, rig);
    final CountingOrderEntity onlooker =
        guard(context, rig, VaultEnemies.TURNKEY, ONLOOKER, FACING_WEST);
    assertPicking(context, thief, guard);
    when(
        context,
        LONG_ENOUGH,
        () -> HeistWatchers.alertedTo(onlooker, thief) && rig.site().run().heat() > 0,
        "The onlooker should be alerted and add heat",
        () -> {
          context.assertEquals(
              rig.site().run().heat(), HeatSource.PICKPOCKETING_SEEN.heat(), "heat added");
          rig.finish(thief);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardWhoIsOutIsRobbedWithoutSneaking(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity thief = thief(context, BEHIND);
    thief.setSneaking(false);
    final CountingOrderEntity guard = bellringer(context, rig);
    Stuns.knockOut(guard, LONG_SLEEP);
    when(
        context,
        LONG_ENOUGH,
        guard::isLying,
        "He should lie down",
        () -> {
          assertPicking(context, thief, guard);
          finishesPicking(
              context,
              thief,
              () -> {
                context.assertFalse(thief.getInventory().isEmpty(), "He should lose something");
                rig.finish(thief);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBailiffAndTheAuditorAreNeverRobbed(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity thief = thief(context, BEHIND);
    for (final EntityType<? extends CountingOrderEntity> type :
        List.of(VaultEnemies.BAILIFF, VaultEnemies.AUDITOR)) {
      final CountingOrderEntity guard = guard(context, rig, type, GUARD, FACING_EAST);
      assertRefused(context, thief, guard, "This one should keep his pockets shut");
      guard.discard();
    }
    rig.finish(thief);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aWaxTabletLeavesThePocketFull(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity thief = thief(context, BEHIND);
    thief.setStackInHand(Hand.OFF_HAND, new ItemStack(HeistGear.waxTablet()));
    final CountingOrderEntity guard = bellringer(context, rig);
    assertPicking(context, thief, guard);
    finishesPicking(
        context,
        thief,
        () -> {
          context.assertTrue(
              thief.getInventory().main.stream().allMatch(ItemStack::isEmpty),
              "Nothing should be taken");
          context.assertFalse(
              pocketOf(rig, guard).robbedBy(thief.getUuid()), "The pocket should stay unpicked");
          rig.finish(thief);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aStaffKeyOpensItsVaultUntilTheVaultRearms(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity first = thief(context, BEHIND);
    final ServerPlayerEntity second = thief(context, BESIDE);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, GUARD, FACING_EAST);
    while (!Pickpocketing.hasKey(guard, rig.site())) {
      VaultSites.of(context.getWorld()).update(rig.site().key(), VaultSite::rearmed);
    }
    assertPicking(context, first, guard);
    finishesPicking(
        context,
        first,
        () -> {
          context.assertEquals(first.getInventory().count(VaultItems.staffKey()), 1, "staff keys");
          context.assertTrue(opensStaffDoors(context, rig, first), "The key should open the doors");
          assertPicking(context, second, guard);
          finishesPicking(
              context,
              second,
              () -> {
                context.assertEquals(
                    second.getInventory().count(VaultItems.staffKey()), 0, "second staff keys");
                VaultSites.of(context.getWorld()).update(rig.site().key(), VaultSite::rearmed);
                context.assertFalse(
                    opensStaffDoors(context, rig, first), "The key should die with the run");
                rig.finish(first, second);
              });
        });
  }

  private static boolean opensStaffDoors(
      final TestContext context, final VaultTestRig rig, final ServerPlayerEntity player) {
    final UUID doors = StaffKeys.lockId(context.getWorld(), rig.site());
    return KeyAccess.hasAccess(player, doors);
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theFourResultsComeUpAtTheirRates(final TestContext context) {
    final ServerPlayerEntity thief =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, GUARD).player();
    final Map<Item, Integer> rolled = new HashMap<>();
    new Random(1L)
        .longs(ROLLS)
        .forEach(
            seed -> {
              final List<ItemStack> loot = PocketLoot.roll(thief, seed);
              context.assertEquals(loot.size(), 1, "stacks in a roll");
              final ItemStack stack = loot.getFirst();
              rolled.merge(stack.getItem(), 1, Integer::sum);
              assertCount(context, stack);
            });
    assertRate(context, rolled, Items.EMERALD, 0.60);
    assertRate(context, rolled, Items.GOLD_NUGGET, 0.25);
    assertRate(context, rolled, LockItems.lockpick(), 0.10);
    assertRate(context, rolled, LockItems.lock(LockMetal.GOLD), 0.05);
    ConnectedTestPlayer.finish(context, thief);
  }

  private static void assertCount(final TestContext context, final ItemStack stack) {
    final int count = stack.getCount();
    final boolean right;
    if (stack.isOf(Items.EMERALD)) {
      right = count >= 1 && count <= 3 && stack.contains(VaultItems.stolen());
    } else if (stack.isOf(Items.GOLD_NUGGET)) {
      right = count >= 4 && count <= 8;
    } else {
      right = count == 1;
    }
    context.assertTrue(right, "Wrong amount: " + stack);
  }

  private static void assertRate(
      final TestContext context,
      final Map<Item, Integer> rolled,
      final Item item,
      final double wanted) {
    final double rate = rolled.getOrDefault(item, 0) / (double) ROLLS;
    context.assertTrue(
        Math.abs(rate - wanted) <= SPREAD, item + " came up " + rate + ", not " + wanted);
  }
}
