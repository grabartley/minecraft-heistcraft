package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.KeyringCapacity;
import com.grahambartley.moredoors.lock.KeyringContents;
import com.grahambartley.moredoors.lock.LockIdentity;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class KeyringItemGameTest implements FabricGameTest {

  private static final String BATCH = "keyring";
  private static final int TICK_LIMIT = 40;
  private static final int CAPACITY = 3;
  private static final BlockPos RING_POS = new BlockPos(0, 1, 0);

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void keysAddedToARingAreReadBackFromIt(TestContext context) {
    final ItemStack ring =
        LockTestSupport.keyring(
            LockTestSupport.key(LockMetal.GOLD, LockTestSupport.FIRST),
            LockTestSupport.key(LockMetal.IRON, LockTestSupport.SECOND));

    final KeyringContents contents = KeyringContents.of(ring);

    context.assertEquals(contents.size(), 2, "A ring should read back both keys put on it");
    context.assertTrue(
        LockIdentity.matches(contents.keys().get(0), LockTestSupport.FIRST),
        "The first key on should be the first key listed");
    context.assertTrue(
        LockIdentity.matches(contents.keys().get(1), LockTestSupport.SECOND),
        "The second key on should be the second key listed");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aFullRingTakesNoMoreKeys(TestContext context) {
    KeyringContents contents = KeyringContents.EMPTY;
    for (int key = 0; key < CAPACITY; key++) {
      contents = contents.with(LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));
    }

    context.assertTrue(contents.isFull(CAPACITY), "A ring at capacity should read as full");
    context.assertFalse(
        contents.accepts(LockTestSupport.key(LockMetal.IRON, LockTestSupport.SECOND), CAPACITY),
        "A full ring should refuse another key");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKeyringCannotGoInsideAKeyring(TestContext context) {
    final ItemStack ring = new ItemStack(LockItems.keyring());

    context.assertFalse(
        KeyringContents.EMPTY.accepts(ring, CAPACITY), "A ring should refuse another ring");
    context.assertTrue(
        KeyringContents.EMPTY.with(ring).isEmpty(), "A refused ring should not land on the ring");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anythingThatIsNotAKeyIsRefused(TestContext context) {
    context.assertFalse(
        KeyringContents.EMPTY.accepts(new ItemStack(Items.STICK), CAPACITY),
        "A ring should refuse an unrelated item");
    context.assertFalse(
        KeyringContents.EMPTY.accepts(new ItemStack(LockItems.lock(LockMetal.IRON)), CAPACITY),
        "A ring should refuse a lock");
    context.assertFalse(
        KeyringContents.EMPTY.accepts(ItemStack.EMPTY, CAPACITY),
        "A ring should refuse an empty stack");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void keysGoOnOneAtATimeHoweverManyWereClicked(TestContext context) {
    final ItemStack stacked =
        LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST).copyWithCount(8);

    final KeyringContents contents = KeyringContents.EMPTY.with(stacked);

    context.assertEquals(contents.size(), 1, "A stack of keys should go on one key at a time");
    context.assertEquals(
        contents.keys().get(0).getCount(), 1, "The key on the ring should be a single key");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theLastKeyOnIsTheFirstKeyOff(TestContext context) {
    final KeyringContents contents =
        KeyringContents.EMPTY
            .with(LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST))
            .with(LockTestSupport.key(LockMetal.GOLD, LockTestSupport.SECOND));

    context.assertTrue(
        LockIdentity.matches(contents.last().orElseThrow(), LockTestSupport.SECOND),
        "The last key on should be the one taken off");
    context.assertTrue(
        LockIdentity.matches(contents.withoutLast().keys().get(0), LockTestSupport.FIRST),
        "The first key on should still be there afterwards");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDestroyedRingDropsItsKeysRatherThanVoidingThem(TestContext context) {
    final ItemEntity dropped = context.spawnItem(LockItems.keyring(), RING_POS);
    dropped.setStack(
        LockTestSupport.keyring(
            LockTestSupport.key(LockMetal.GOLD, LockTestSupport.FIRST),
            LockTestSupport.key(LockMetal.IRON, LockTestSupport.SECOND)));

    dropped.damage(context.getWorld().getDamageSources().lava(), Float.MAX_VALUE);

    context.assertTrue(dropped.isRemoved(), "The destroyed ring should be gone");
    context.assertEquals(
        context
            .getWorld()
            .getEntitiesByClass(
                ItemEntity.class,
                dropped.getBoundingBox().expand(2.0),
                entity -> entity.getStack().getItem() == LockItems.key(LockMetal.GOLD))
            .size(),
        1,
        "A destroyed ring should drop the keys it held");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRingHoldsTheCapacityTheServerIsConfiguredFor(TestContext context) {
    context.assertTrue(
        KeyringCapacity.current() > 0, "A server should always allow at least one key on a ring");
    context.complete();
  }
}
