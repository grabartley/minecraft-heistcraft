package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.LockApplication;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.LockOutcome;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public final class LockApplicationGameTest implements FabricGameTest {

  private static final String BATCH = "lock-application";
  private static final int TICK_LIMIT = 20;

  private static final DoorLock FITTED = new DoorLock(LockTestSupport.FIRST, LockMetal.IRON, false);

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anEmptyHandIsNotAnAttemptToFitALock(TestContext context) {
    context.assertTrue(
        LockApplication.decide(ItemStack.EMPTY, Optional.empty(), true) == LockOutcome.PASS,
        "An empty hand should fit nothing");
    context.assertTrue(
        LockApplication.decide(null, Optional.empty(), true) == LockOutcome.PASS,
        "No stack at all should fit nothing");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOrdinaryItemIsNotAnAttemptToFitALock(TestContext context) {
    context.assertTrue(
        LockApplication.decide(new ItemStack(Items.DIAMOND), Optional.empty(), true)
            == LockOutcome.PASS,
        "Only a lock item should try to fit a lock");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockInHandGoesOnADoorThatHasNone(TestContext context) {
    context.assertTrue(
        LockApplication.decide(
                new ItemStack(LockItems.lock(LockMetal.IRON)), Optional.empty(), true)
            == LockOutcome.FITTED,
        "A bare door should take the lock");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorThatCannotHoldALockRefusesOne(TestContext context) {
    context.assertTrue(
        LockApplication.decide(
                new ItemStack(LockItems.lock(LockMetal.IRON)), Optional.empty(), false)
            == LockOutcome.NOT_LOCKABLE,
        "A door that cannot hold a lock should say so rather than take one");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorAlreadyCarryingALockRefusesASecond(TestContext context) {
    context.assertTrue(
        LockApplication.decide(
                new ItemStack(LockItems.lock(LockMetal.GOLD)), Optional.of(FITTED), true)
            == LockOutcome.ALREADY_FITTED,
        "A door already carrying a lock should refuse another");
    context.complete();
  }
}
