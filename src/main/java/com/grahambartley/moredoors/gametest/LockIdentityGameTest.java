package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.KeyAccess;
import com.grahambartley.moredoors.lock.LockIdentity;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.LockMinting;
import com.grahambartley.moredoors.lock.MatchingKey;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public final class LockIdentityGameTest implements FabricGameTest {

  private static final String BATCH = "lock-identity";
  private static final int TICK_LIMIT = 20;
  private static final int MINTED_LOCKS = 500;

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aStampedStackReadsBackTheIdItWasStampedWith(TestContext context) {
    final ItemStack lock = LockTestSupport.lock(LockMetal.IRON, LockTestSupport.FIRST);

    context.assertTrue(
        LockIdentity.of(lock).equals(java.util.Optional.of(LockTestSupport.FIRST)),
        "A stamped lock should read back the id it was stamped with");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anUnstampedLockCarriesNoIdAndIsOpenedByNothing(TestContext context) {
    final ItemStack blank = new ItemStack(LockItems.lock(LockMetal.IRON));

    context.assertTrue(LockIdentity.of(blank).isEmpty(), "A blank lock should carry no id");
    context.assertFalse(
        KeyAccess.grantsAccess(
            LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST),
            LockIdentity.of(blank).orElse(null)),
        "A blank lock should be opened by nothing");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKeyOpensOnlyTheLockItSharesAnIdWith(TestContext context) {
    context.assertTrue(
        LockIdentity.matches(
            LockTestSupport.key(LockMetal.GOLD, LockTestSupport.FIRST), LockTestSupport.FIRST),
        "A key sharing the lock's id should open it whatever metal either is");
    context.assertFalse(
        LockIdentity.matches(
            LockTestSupport.key(LockMetal.NETHERITE, LockTestSupport.SECOND),
            LockTestSupport.FIRST),
        "A key for another lock should never open this one");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anItemOutsideTheLockSystemCarriesNoId(TestContext context) {
    context.assertTrue(
        LockIdentity.of(new ItemStack(Items.STICK)).isEmpty(),
        "An unrelated item should carry no lock id");
    context.assertTrue(
        LockIdentity.of(ItemStack.EMPTY).isEmpty(), "An empty stack should carry no lock id");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void everyMintedLockGetsAnIdOfItsOwn(TestContext context) {
    final Set<UUID> minted = new HashSet<>();

    for (int lock = 0; lock < MINTED_LOCKS; lock++) {
      minted.add(LockMinting.mint(new ItemStack(LockItems.lock(LockMetal.GOLD))));
    }

    context.assertEquals(
        minted.size(), MINTED_LOCKS, "Two locks should never be minted with the same id");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void mintingLeavesAnAlreadyKeyedLockAlone(TestContext context) {
    final ItemStack lock = LockTestSupport.lock(LockMetal.IRON, LockTestSupport.FIRST);

    final UUID minted = LockMinting.mint(lock, () -> LockTestSupport.SECOND);

    context.assertTrue(
        minted.equals(LockTestSupport.FIRST), "Minting should not re-key an already keyed lock");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLocksMatchingKeySharesItsIdAndItsMetal(TestContext context) {
    for (final LockMetal metal : LockMetal.softestFirst()) {
      final ItemStack key = MatchingKey.forLock(LockTestSupport.lock(metal, LockTestSupport.FIRST));

      context.assertTrue(
          key.getItem() == LockItems.key(metal),
          "A " + metal.metal() + " lock should come with a " + metal.metal() + " key");
      context.assertTrue(
          LockIdentity.matches(key, LockTestSupport.FIRST),
          "A lock's matching key should carry the lock's id");
    }
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void nothingButAKeyedLockYieldsAKey(TestContext context) {
    context.assertTrue(
        MatchingKey.forLock(new ItemStack(LockItems.lock(LockMetal.IRON))).isEmpty(),
        "An unkeyed lock should yield no key");
    context.assertTrue(
        MatchingKey.forLock(new ItemStack(Items.STICK)).isEmpty(),
        "Something that is not a lock should yield no key");
    context.complete();
  }
}
