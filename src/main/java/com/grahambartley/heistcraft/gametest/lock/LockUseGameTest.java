package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class LockUseGameTest implements FabricGameTest {

  private static final String BATCH = "lock-use";
  private static final int SIGNAL_SETTLE_TICKS = 10;
  private static final int POCKET_SLOT = 8;

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void usingALockOnAVanillaDoorFitsIt(TestContext context) {
    final PlayerEntity player = holding(context, new ItemStack(LockItems.lock(LockMetal.IRON)));
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);

    final ActionResult result = use(context, player);

    context.assertTrue(result == ActionResult.SUCCESS, "Fitting a lock should consume the use");
    context.assertTrue(
        DoorLocks.at(context.getWorld(), absoluteDoor(context)).isPresent(),
        "The door should carry a lock afterwards");
    context.assertTrue(
        player.getStackInHand(Hand.MAIN_HAND).isEmpty(), "The lock item should have been used up");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aSaloonDoorRefusesALockAndKeepsTheItem(TestContext context) {
    final PlayerEntity player = holding(context, new ItemStack(LockItems.lock(LockMetal.IRON)));
    DoorTestSupport.placeDoor(
        context, DoorTestSupport.doorNamed("saloon_door"), LockTestSupport.LOWER_HALF);

    final ActionResult result = use(context, player);

    context.assertTrue(result == ActionResult.SUCCESS, "The refusal should consume the use");
    context.assertTrue(
        DoorLocks.at(context.getWorld(), absoluteDoor(context)).isEmpty(),
        "A saloon door should never end up carrying a lock");
    context.assertTrue(
        !player.getStackInHand(Hand.MAIN_HAND).isEmpty(),
        "A refused lock should stay in the player's hand");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aFittedLockStartsUnlocked(TestContext context) {
    final PlayerEntity player = holding(context, new ItemStack(LockItems.lock(LockMetal.IRON)));
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);

    use(context, player);

    context.assertTrue(
        !DoorLocks.at(context.getWorld(), absoluteDoor(context)).orElseThrow().locked(),
        "A freshly fitted lock should be open, not latched");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aSecondLockIsRefused(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final DoorLock first = LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, false);
    final PlayerEntity player = holding(context, new ItemStack(LockItems.lock(LockMetal.GOLD)));

    use(context, player);

    context.assertTrue(
        DoorLocks.at(context.getWorld(), absoluteDoor(context)).equals(Optional.of(first)),
        "The original lock should still be the one fitted");
    context.assertTrue(
        !player.getStackInHand(Hand.MAIN_HAND).isEmpty(),
        "A refused lock should stay in the player's hand");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void theOffHandFollowUpLeavesTheLockAloneSoOneUseIsOneToggle(TestContext context) {
    final PlayerEntity player = holdingKey(context);
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, false);

    use(context, player);
    useOffHand(context, player);

    context.assertTrue(
        DoorLocks.at(context.getWorld(), absoluteDoor(context)).orElseThrow().locked(),
        "The off hand a client sends after the main hand must not undo the toggle");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void usingTheMatchingKeyLocksAnUnlockedDoor(TestContext context) {
    final PlayerEntity player = holdingKey(context);
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, false);

    use(context, player);

    context.assertTrue(
        DoorLocks.at(context.getWorld(), absoluteDoor(context)).orElseThrow().locked(),
        "Using the key should latch the door");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aKeyInAPocketDoesNotTurnTheLock(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player
        .getInventory()
        .setStack(POCKET_SLOT, LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    context.assertTrue(use(context, player) == ActionResult.SUCCESS, "The refusal is consumed");
    context.assertTrue(
        DoorLocks.at(context.getWorld(), absoluteDoor(context)).orElseThrow().locked(),
        "The key has to be in hand to turn the lock");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aKeyringInHandTurnsTheLock(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player.setStackInHand(
        Hand.MAIN_HAND,
        LockTestSupport.keyring(
            LockTestSupport.key(LockMetal.GOLD, LockTestSupport.SECOND),
            LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST)));
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    use(context, player);

    context.assertTrue(
        !DoorLocks.at(context.getWorld(), absoluteDoor(context)).orElseThrow().locked(),
        "A keyring holding the key should turn the lock on a plain use");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void unlockingUnderAStandingSignalOpensTheDoorStraightAway(TestContext context) {
    final PlayerEntity player = holdingKey(context);
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);
    context.setBlockState(LockTestSupport.LOWER_HALF.west(), Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        SIGNAL_SETTLE_TICKS,
        () -> {
          context.assertTrue(
              !DoorTestSupport.isOpen(context, LockTestSupport.LOWER_HALF),
              "A locked door should ignore the signal while it stays locked");
          use(context, player);
          context.assertTrue(
              DoorTestSupport.isOpen(context, LockTestSupport.LOWER_HALF),
              "Unlocking under a standing signal should not need the signal cycling again");
          context.complete();
        });
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void lockingADoorThatStandsOpenLeavesItOpen(TestContext context) {
    final PlayerEntity player = holdingKey(context);
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, false);
    context.setBlockState(LockTestSupport.LOWER_HALF.west(), Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        SIGNAL_SETTLE_TICKS,
        () -> {
          context.assertTrue(
              DoorTestSupport.isOpen(context, LockTestSupport.LOWER_HALF),
              "An unlocked door should answer the signal");
          use(context, player);
          context.assertTrue(
              DoorTestSupport.isOpen(context, LockTestSupport.LOWER_HALF),
              "Locking a door that stands open should not slam it shut");
          context.complete();
        });
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void unlockingADoorThatStandsOpenLeavesItOpen(TestContext context) {
    final PlayerEntity player = holdingKey(context);
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);
    for (final BlockPos half :
        new BlockPos[] {LockTestSupport.LOWER_HALF, LockTestSupport.LOWER_HALF.up()}) {
      context.setBlockState(half, context.getBlockState(half).with(DoorBlock.OPEN, true));
    }

    use(context, player);

    context.assertTrue(
        DoorTestSupport.isOpen(context, LockTestSupport.LOWER_HALF),
        "Unlocking a door that stands open should leave it standing open");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void usingTheMatchingKeyUnlocksALockedDoor(TestContext context) {
    final PlayerEntity player = holdingKey(context);
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    use(context, player);

    context.assertTrue(
        !DoorLocks.at(context.getWorld(), absoluteDoor(context)).orElseThrow().locked(),
        "Using the key should unlatch the door");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void usingAnUnlockedDoorWithoutAKeyIsLeftAlone(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, false);

    context.assertTrue(
        use(context, player) == ActionResult.PASS,
        "A door left unlocked should not swallow the interaction");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void usingALockedDoorWithoutAKeyChangesNothing(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    final ActionResult result = use(context, player);

    context.assertTrue(result == ActionResult.SUCCESS, "The refusal should consume the use");
    context.assertTrue(
        DoorLocks.at(context.getWorld(), absoluteDoor(context)).orElseThrow().locked(),
        "A player with no key should not be able to unlatch the door");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aLockedDoorRefusesToOpenEvenForTheKeyHolder(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player.getInventory().setStack(0, LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    final ActionResult result = use(context, player);

    context.assertTrue(result == ActionResult.SUCCESS, "The rattle should consume the use");
    context.assertTrue(
        !DoorTestSupport.isOpen(context, LockTestSupport.LOWER_HALF),
        "Holding the key must not open a locked door in one action");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void anUnlockedDoorIsLeftToOpenNormally(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, false);

    context.assertTrue(
        use(context, player) == ActionResult.PASS,
        "An unlocked door should be left entirely to the door itself");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aDoorWithNoLockIsLeftAlone(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);

    context.assertTrue(
        use(context, player) == ActionResult.PASS, "An unfitted door should be left alone");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aBlockThatIsNotADoorIsLeftAlone(TestContext context) {
    final PlayerEntity player = holding(context, new ItemStack(LockItems.lock(LockMetal.IRON)));
    context.setBlockState(LockTestSupport.LOWER_HALF, Blocks.STONE);

    context.assertTrue(
        use(context, player) == ActionResult.PASS, "A lock belongs on a door, nowhere else");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void withTheSystemOffAnExistingLockStopsBeingEnforced(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    LockTestSupport.withLockConfig(
        locks -> locks.withLocksEnabled(false),
        () ->
            context.assertTrue(
                use(context, player) == ActionResult.PASS,
                "With locks off the door should open as any other door does"));
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void withTheSystemOffAnExistingLockIsStillRemembered(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final DoorLock lock = LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    LockTestSupport.withLockConfig(
        locks -> locks.withLocksEnabled(false),
        () ->
            context.assertTrue(
                DoorLocks.at(context.getWorld(), absoluteDoor(context)).equals(Optional.of(lock)),
                "Switching the system off must not quietly unlock every door on the server"));
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void withTheSystemOffNoNewLockCanBeFitted(TestContext context) {
    final PlayerEntity player = holding(context, new ItemStack(LockItems.lock(LockMetal.IRON)));
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);

    LockTestSupport.withLockConfig(
        locks -> locks.withLocksEnabled(false),
        () -> {
          use(context, player);
          context.assertTrue(
              DoorLocks.at(context.getWorld(), absoluteDoor(context)).isEmpty(),
              "With locks off no new lock should be fitted");
        });
    context.complete();
  }

  private static ActionResult useOffHand(final TestContext context, final PlayerEntity player) {
    return UseBlockCallback.EVENT
        .invoker()
        .interact(
            player,
            context.getWorld(),
            Hand.OFF_HAND,
            DoorTestSupport.hitOn(context, LockTestSupport.LOWER_HALF));
  }

  private static BlockPos absoluteDoor(final TestContext context) {
    return context.getAbsolutePos(LockTestSupport.LOWER_HALF);
  }

  private static PlayerEntity holding(final TestContext context, final ItemStack stack) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player.setStackInHand(Hand.MAIN_HAND, stack);
    return player;
  }

  private static PlayerEntity holdingKey(final TestContext context) {
    return holding(context, LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));
  }

  private static ActionResult use(final TestContext context, final PlayerEntity player) {
    final ServerWorld world = context.getWorld();
    return UseBlockCallback.EVENT
        .invoker()
        .interact(
            player,
            world,
            Hand.MAIN_HAND,
            DoorTestSupport.hitOn(context, LockTestSupport.LOWER_HALF));
  }
}
