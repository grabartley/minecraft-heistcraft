package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.KeyringContents;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ClickType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class KeyringItemGameTest implements FabricGameTest {

  private static final String BATCH = "keyring";
  private static final int TICK_LIMIT = 40;
  private static final int SMALL_RING = 3;
  private static final BlockPos RING_POS = new BlockPos(0, 1, 0);

  private static Slot slotHolding(final ItemStack stack) {
    return new Slot(new SimpleInventory(stack.copy()), 0, 0, 0);
  }

  private static ItemStack ringFilledToCapacity() {
    final ItemStack ring = new ItemStack(LockItems.keyring());
    KeyringContents contents = KeyringContents.EMPTY;
    for (int key = 0; key < ServerConfigHolder.current().locks().keyringCapacity(); key++) {
      contents = contents.with(LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));
    }
    contents.applyTo(ring);
    return ring;
  }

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
    for (int key = 0; key < SMALL_RING; key++) {
      contents = contents.with(LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));
    }

    context.assertTrue(contents.isFull(SMALL_RING), "A ring at capacity should read as full");
    context.assertFalse(
        contents.accepts(LockTestSupport.key(LockMetal.IRON, LockTestSupport.SECOND), SMALL_RING),
        "A full ring should refuse another key");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKeyringCannotGoInsideAKeyring(TestContext context) {
    final ItemStack ring = new ItemStack(LockItems.keyring());

    context.assertFalse(
        KeyringContents.EMPTY.accepts(ring, SMALL_RING), "A ring should refuse another ring");
    context.assertTrue(
        KeyringContents.EMPTY.with(ring).isEmpty(), "A refused ring should not land on the ring");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anythingThatIsNotAKeyIsRefused(TestContext context) {
    context.assertFalse(
        KeyringContents.EMPTY.accepts(new ItemStack(Items.STICK), SMALL_RING),
        "A ring should refuse an unrelated item");
    context.assertFalse(
        KeyringContents.EMPTY.accepts(new ItemStack(LockItems.lock(LockMetal.IRON)), SMALL_RING),
        "A ring should refuse a lock");
    context.assertFalse(
        KeyringContents.EMPTY.accepts(ItemStack.EMPTY, SMALL_RING),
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
  public void clickingASlottedKeyWithTheRingMovesItOntoTheRing(TestContext context) {
    final ItemStack ring = new ItemStack(LockItems.keyring());
    final Slot slot = slotHolding(LockTestSupport.key(LockMetal.GOLD, LockTestSupport.FIRST));

    final boolean handled =
        ring.getItem()
            .onStackClicked(
                ring, slot, ClickType.RIGHT, context.createMockPlayer(GameMode.SURVIVAL));

    context.assertTrue(handled, "Right clicking a key with the ring should be handled by the ring");
    context.assertEquals(KeyringContents.of(ring).size(), 1, "The key should land on the ring");
    context.assertTrue(slot.getStack().isEmpty(), "The key should leave the slot it came from");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aFullRingLeavesTheClickedKeyWhereItIsRatherThanEatingIt(TestContext context) {
    final ItemStack ring = ringFilledToCapacity();
    final ItemStack refused = LockTestSupport.key(LockMetal.GOLD, LockTestSupport.SECOND);
    final Slot slot = slotHolding(refused);

    final boolean handled =
        ring.getItem()
            .onStackClicked(
                ring, slot, ClickType.RIGHT, context.createMockPlayer(GameMode.SURVIVAL));

    context.assertFalse(handled, "A full ring should leave the click to whatever handles it next");
    context.assertFalse(slot.getStack().isEmpty(), "A refused key must stay in its slot");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void clickingTheRingWithAKeyOnTheCursorMovesOneKeyOntoTheRing(TestContext context) {
    final ItemStack ring = new ItemStack(LockItems.keyring());
    final ItemStack cursor =
        LockTestSupport.key(LockMetal.GOLD, LockTestSupport.FIRST).copyWithCount(3);

    final boolean handled =
        ring.getItem()
            .onClicked(
                ring,
                cursor,
                slotHolding(ring),
                ClickType.RIGHT,
                context.createMockPlayer(GameMode.SURVIVAL),
                StackReference.EMPTY);

    context.assertTrue(handled, "Right clicking the ring with a key should be handled by the ring");
    context.assertEquals(KeyringContents.of(ring).size(), 1, "One key should come off the cursor");
    context.assertEquals(cursor.getCount(), 2, "The rest of the cursor stack should stay put");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aFullRingLeavesTheCursorStackWholeRatherThanEatingAKey(TestContext context) {
    final ItemStack ring = ringFilledToCapacity();
    final ItemStack cursor =
        LockTestSupport.key(LockMetal.GOLD, LockTestSupport.SECOND).copyWithCount(3);

    final boolean handled =
        ring.getItem()
            .onClicked(
                ring,
                cursor,
                slotHolding(ring),
                ClickType.RIGHT,
                context.createMockPlayer(GameMode.SURVIVAL),
                StackReference.EMPTY);

    context.assertFalse(handled, "A full ring should leave the click to whatever handles it next");
    context.assertEquals(cursor.getCount(), 3, "A refused key must stay on the cursor");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void clickingTheRingOverAnEmptySlotTakesTheLastKeyBackOff(TestContext context) {
    final ItemStack ring =
        LockTestSupport.keyring(
            LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST),
            LockTestSupport.key(LockMetal.GOLD, LockTestSupport.SECOND));
    final Slot slot = slotHolding(ItemStack.EMPTY);

    ring.getItem()
        .onStackClicked(ring, slot, ClickType.RIGHT, context.createMockPlayer(GameMode.SURVIVAL));

    context.assertEquals(KeyringContents.of(ring).size(), 1, "One key should leave the ring");
    context.assertTrue(
        LockIdentity.matches(slot.getStack(), LockTestSupport.SECOND),
        "The last key on should be the key handed back");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRingRefusesAnythingButAKeyOnTheCursor(TestContext context) {
    final ItemStack ring = new ItemStack(LockItems.keyring());
    final ItemStack cursor = new ItemStack(Items.STICK);

    final boolean handled =
        ring.getItem()
            .onClicked(
                ring,
                cursor,
                slotHolding(ring),
                ClickType.RIGHT,
                context.createMockPlayer(GameMode.SURVIVAL),
                StackReference.EMPTY);

    context.assertFalse(handled, "A ring should not swallow an unrelated item");
    context.assertEquals(cursor.getCount(), 1, "The unrelated item should stay on the cursor");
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
}
