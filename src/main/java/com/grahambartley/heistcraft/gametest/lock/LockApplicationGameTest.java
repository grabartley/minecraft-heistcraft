package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockApplication;
import com.grahambartley.heistcraft.lock.LockFitting;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.LockOutcome;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class LockApplicationGameTest implements FabricGameTest {

  private static final String BATCH = "lock-application";
  private static final int TICK_LIMIT = 20;
  private static final double DROP_REACH = 2.0;
  private static final BlockPos FIRST_DOOR = LockTestSupport.LOWER_HALF;
  private static final BlockPos SECOND_DOOR = LockTestSupport.LOWER_HALF.east();

  private static final DoorLock FITTED = new DoorLock(LockTestSupport.FIRST, LockMetal.IRON, false);

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anEmptyHandIsNotAnAttemptToFitALock(TestContext context) {
    context.assertTrue(
        LockApplication.decide(ItemStack.EMPTY, Optional.empty(), LockFitting.TAKES_A_LOCK)
            == LockOutcome.PASS,
        "An empty hand should fit nothing");
    context.assertTrue(
        LockApplication.decide(null, Optional.empty(), LockFitting.TAKES_A_LOCK)
            == LockOutcome.PASS,
        "No stack at all should fit nothing");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOrdinaryItemIsNotAnAttemptToFitALock(TestContext context) {
    context.assertTrue(
        LockApplication.decide(
                new ItemStack(Items.DIAMOND), Optional.empty(), LockFitting.TAKES_A_LOCK)
            == LockOutcome.PASS,
        "Only a lock item should try to fit a lock");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockInHandGoesOnADoorThatHasNone(TestContext context) {
    context.assertTrue(
        LockApplication.decide(
                new ItemStack(LockItems.lock(LockMetal.IRON)),
                Optional.empty(),
                LockFitting.TAKES_A_LOCK)
            == LockOutcome.FITTED,
        "A bare door should take the lock");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorThatCannotHoldALockRefusesOne(TestContext context) {
    context.assertTrue(
        LockApplication.decide(
                new ItemStack(LockItems.lock(LockMetal.IRON)),
                Optional.empty(),
                LockFitting.NOT_LOCKABLE)
            == LockOutcome.NOT_LOCKABLE,
        "A door that cannot hold a lock should say so rather than take one");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorAlreadyCarryingALockRefusesASecond(TestContext context) {
    context.assertTrue(
        LockApplication.decide(
                new ItemStack(LockItems.lock(LockMetal.GOLD)),
                Optional.of(FITTED),
                LockFitting.TAKES_A_LOCK)
            == LockOutcome.ALREADY_FITTED,
        "A door already carrying a lock should refuse another");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void fittingAnUnkeyedLockInSurvivalUsesItUpAndGivesOneMatchingKey(TestContext context) {
    final ServerPlayerEntity player = survivalPlayer(context);
    final ItemStack held = new ItemStack(LockItems.lock(LockMetal.IRON));

    final UUID id = fit(context, player, held, FIRST_DOOR);

    context.assertTrue(held.isEmpty(), "A survival player should use up the lock");
    context.assertEquals(
        LockTestSupport.keysMatching(player, id), 1, "The fitter should get one matching key");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void fittingAnUnkeyedLockInCreativeLeavesTheHeldLockUnkeyed(TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.getInventory().clear();
    final ItemStack held = new ItemStack(LockItems.lock(LockMetal.IRON));

    final UUID id = fit(context, player, held, FIRST_DOOR);

    context.assertEquals(
        LockTestSupport.keysMatching(player, id), 1, "A creative fitter should get a matching key");
    context.assertFalse(held.isEmpty(), "A creative player should keep the lock");
    context.assertTrue(LockIdentity.of(held).isEmpty(), "The held lock should stay unkeyed");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void twoDoorsFittedFromOneCreativeStackHaveTheirOwnLocksAndKeys(TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.getInventory().clear();
    final ItemStack held = new ItemStack(LockItems.lock(LockMetal.IRON));

    final UUID first = fit(context, player, held, FIRST_DOOR);
    final UUID second = fit(context, player, held, SECOND_DOOR);

    context.assertFalse(first.equals(second), "Two fitted locks should not share an id");
    context.assertEquals(
        LockTestSupport.keysMatching(player, first), 1, "The first door should have its own key");
    context.assertEquals(
        LockTestSupport.keysMatching(player, second), 1, "The second door should have its own key");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void fittingAKeyedLockGivesNoKeyAndKeepsItsId(TestContext context) {
    final ServerPlayerEntity player = survivalPlayer(context);
    final ItemStack held = LockTestSupport.lock(LockMetal.IRON, LockTestSupport.FIRST);

    final UUID id = fit(context, player, held, FIRST_DOOR);

    context.assertTrue(id.equals(LockTestSupport.FIRST), "A keyed lock should keep its id");
    context.assertEquals(
        LockTestSupport.keysMatching(player, id), 0, "A keyed lock already has its keys");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void fittingAnUnkeyedNetheriteLockGivesANetheriteKey(TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.getInventory().clear();
    final ItemStack held = new ItemStack(LockItems.lock(LockMetal.NETHERITE));

    final UUID id = fit(context, player, held, FIRST_DOOR);

    context.assertEquals(
        LockTestSupport.keysMatching(player, id), 1, "The fitter should get one matching key");
    context.assertTrue(
        player
            .getInventory()
            .contains(stack -> stack.getItem() == LockItems.key(LockMetal.NETHERITE)),
        "The key should be cut in the lock's own metal");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSurvivalPlayerWithAFullInventoryFindsTheKeyAtTheirFeet(TestContext context) {
    final ServerPlayerEntity player = survivalPlayer(context);
    assertKeyDropsFromAFullInventory(context, player);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aCreativePlayerWithAFullInventoryFindsTheKeyAtTheirFeet(TestContext context) {
    assertKeyDropsFromAFullInventory(context, context.createMockCreativeServerPlayerInWorld());
    context.complete();
  }

  private static void assertKeyDropsFromAFullInventory(
      final TestContext context, final ServerPlayerEntity player) {
    Collections.fill(
        player.getInventory().main, new ItemStack(Items.DIRT, Items.DIRT.getMaxCount()));
    final ItemStack held = new ItemStack(LockItems.lock(LockMetal.IRON));

    final UUID id = fit(context, player, held, FIRST_DOOR);

    context.assertFalse(
        context
            .getWorld()
            .getEntitiesByClass(
                ItemEntity.class,
                player.getBoundingBox().expand(DROP_REACH),
                dropped -> LockIdentity.matches(dropped.getStack(), id))
            .isEmpty(),
        "With no room the key should drop at the player's feet");
  }

  private static ServerPlayerEntity survivalPlayer(final TestContext context) {
    return ConnectedTestPlayer.join(context).inSurvival().player();
  }

  private static UUID fit(
      final TestContext context,
      final ServerPlayerEntity player,
      final ItemStack held,
      final BlockPos door) {
    final BlockPos anchor = context.getAbsolutePos(door);
    LockApplication.apply(context.getWorld(), anchor, player, held, LockOutcome.FITTED);
    return DoorLocks.store(context.getWorld()).get(anchor).orElseThrow().id();
  }
}
