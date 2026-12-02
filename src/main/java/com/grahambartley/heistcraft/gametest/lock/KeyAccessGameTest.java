package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.lock.KeyAccess;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public final class KeyAccessGameTest implements FabricGameTest {

  private static final String BATCH = "key-access";
  private static final int TICK_LIMIT = 20;
  private static final int DEEP_SLOT = 20;

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLooseKeyDeepInTheInventoryGrantsAccessWithoutBeingHeld(TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player
        .getInventory()
        .setStack(DEEP_SLOT, LockTestSupport.key(LockMetal.GOLD, LockTestSupport.FIRST));

    context.assertTrue(
        KeyAccess.hasAccess(player, LockTestSupport.FIRST),
        "A key anywhere in the inventory should grant access");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKeyInTheOffHandGrantsAccess(TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player
        .getInventory()
        .offHand
        .set(0, LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));

    context.assertTrue(
        KeyAccess.hasAccess(player, LockTestSupport.FIRST),
        "A key in the off hand should grant access");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKeyOnAKeyringGrantsAccessExactlyAsALooseKeyDoes(TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player
        .getInventory()
        .setStack(
            DEEP_SLOT,
            LockTestSupport.keyring(
                LockTestSupport.key(LockMetal.IRON, LockTestSupport.SECOND),
                LockTestSupport.key(LockMetal.GOLD, LockTestSupport.FIRST)));

    context.assertTrue(
        KeyAccess.hasAccess(player, LockTestSupport.FIRST),
        "A key on a ring should grant access just as a loose key does");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKeyForAnotherLockNeverGrantsAccess(TestContext context) {
    final ItemStack key = LockTestSupport.key(LockMetal.GOLD, LockTestSupport.SECOND);

    context.assertFalse(
        KeyAccess.hasAccess(List.of(key), LockTestSupport.FIRST),
        "A loose key for another lock should grant nothing");
    context.assertFalse(
        KeyAccess.hasAccess(List.of(LockTestSupport.keyring(key)), LockTestSupport.FIRST),
        "A ringed key for another lock should grant nothing");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKeyInsideAnotherContainerDoesNotGrantAccess(TestContext context) {
    final ItemStack shulker = new ItemStack(Items.SHULKER_BOX);
    shulker.set(
        DataComponentTypes.CONTAINER,
        ContainerComponent.fromStacks(
            List.of(LockTestSupport.key(LockMetal.GOLD, LockTestSupport.FIRST))));

    context.assertFalse(
        KeyAccess.hasAccess(List.of(shulker), LockTestSupport.FIRST),
        "A key inside a shulker box should not grant access");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theSearchNeverRecursesThroughANestedKeyring(TestContext context) {
    final ItemStack inner =
        LockTestSupport.keyring(LockTestSupport.key(LockMetal.GOLD, LockTestSupport.FIRST));
    final ItemStack outer = new ItemStack(LockItems.keyring());
    outer.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(List.of(inner)));

    context.assertFalse(
        KeyAccess.hasAccess(List.of(outer), LockTestSupport.FIRST),
        "The search should stop after one keyring rather than recursing");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theLockItselfIsNotAKey(TestContext context) {
    context.assertFalse(
        KeyAccess.grantsAccess(
            LockTestSupport.lock(LockMetal.GOLD, LockTestSupport.FIRST), LockTestSupport.FIRST),
        "Carrying the lock should not be carrying its key");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void nothingGrantsAccessToNoLock(TestContext context) {
    context.assertFalse(
        KeyAccess.hasAccess(List.of(), LockTestSupport.FIRST), "An empty inventory grants nothing");
    context.assertFalse(
        KeyAccess.hasAccess(List.of(LockTestSupport.keyring()), LockTestSupport.FIRST),
        "An empty ring grants nothing");
    context.assertFalse(
        KeyAccess.hasAccess(
            List.of(LockTestSupport.key(LockMetal.GOLD, LockTestSupport.FIRST)), null),
        "A missing lock is opened by nothing");
    context.complete();
  }
}
