package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.lock.KeyringContents;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ClickType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class KeyringItemGameTest implements FabricGameTest {

  private static final String BATCH = "keyring";
  private static final int TICK_LIMIT = 40;
  private static final BlockPos RING_POS = new BlockPos(0, 1, 0);

  private static Slot slotHolding(final ItemStack stack) {
    return new Slot(new SimpleInventory(stack.copy()), 0, 0, 0);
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
