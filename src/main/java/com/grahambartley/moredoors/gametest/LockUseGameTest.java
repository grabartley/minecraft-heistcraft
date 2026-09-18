package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class LockUseGameTest implements FabricGameTest {

  private static final String TEMPLATE = "more-doors:door_pad";
  private static final String BATCH = "lock-use";
  private static final int TICK_LIMIT = 40;
  private static final BlockPos LOWER_HALF = new BlockPos(2, 1, 2);

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void usingALockOnAVanillaDoorFitsIt(TestContext context) {
    final PlayerEntity player = holding(context, new ItemStack(LockItems.lock(LockMetal.IRON)));
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);

    final ActionResult result = use(context, player);

    context.assertTrue(result == ActionResult.SUCCESS, "Fitting a lock should consume the use");
    context.assertTrue(
        DoorLocks.at(context.getWorld(), absoluteDoor(context)).isPresent(),
        "The door should carry a lock afterwards");
    context.assertTrue(
        player.getStackInHand(Hand.MAIN_HAND).isEmpty(), "The lock item should have been used up");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aFittedLockStartsUnlocked(TestContext context) {
    final PlayerEntity player = holding(context, new ItemStack(LockItems.lock(LockMetal.IRON)));
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);

    use(context, player);

    context.assertTrue(
        !DoorLocks.at(context.getWorld(), absoluteDoor(context)).orElseThrow().locked(),
        "A freshly fitted lock should be open, not latched");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSecondLockIsRefused(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    final DoorLock first = LockTestSupport.fit(context, LOWER_HALF, false);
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

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void sneakingWithTheMatchingKeyLocksAnUnlockedDoor(TestContext context) {
    final PlayerEntity player = sneakingWithKey(context);
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    LockTestSupport.fit(context, LOWER_HALF, false);

    use(context, player);

    context.assertTrue(
        DoorLocks.at(context.getWorld(), absoluteDoor(context)).orElseThrow().locked(),
        "Sneaking with the key should latch the door");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void sneakingWithTheMatchingKeyUnlocksALockedDoor(TestContext context) {
    final PlayerEntity player = sneakingWithKey(context);
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    LockTestSupport.fit(context, LOWER_HALF, true);

    use(context, player);

    context.assertTrue(
        !DoorLocks.at(context.getWorld(), absoluteDoor(context)).orElseThrow().locked(),
        "Sneaking with the key should unlatch the door");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void sneakingWithoutAKeyChangesNothing(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player.setSneaking(true);
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    LockTestSupport.fit(context, LOWER_HALF, true);

    final ActionResult result = use(context, player);

    context.assertTrue(result == ActionResult.SUCCESS, "The refusal should consume the use");
    context.assertTrue(
        DoorLocks.at(context.getWorld(), absoluteDoor(context)).orElseThrow().locked(),
        "A player with no key should not be able to unlatch the door");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedDoorRefusesToOpenEvenForTheKeyHolder(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player.getInventory().setStack(0, LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    LockTestSupport.fit(context, LOWER_HALF, true);

    final ActionResult result = use(context, player);

    context.assertTrue(result == ActionResult.SUCCESS, "The rattle should consume the use");
    context.assertTrue(
        !DoorTestSupport.isOpen(context, LOWER_HALF),
        "Holding the key must not open a locked door in one action");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anUnlockedDoorIsLeftToOpenNormally(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    LockTestSupport.fit(context, LOWER_HALF, false);

    context.assertTrue(
        use(context, player) == ActionResult.PASS,
        "An unlocked door should be left entirely to the door itself");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorWithNoLockIsLeftAlone(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);

    context.assertTrue(
        use(context, player) == ActionResult.PASS, "An unfitted door should be left alone");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBlockThatIsNotADoorIsLeftAlone(TestContext context) {
    final PlayerEntity player = holding(context, new ItemStack(LockItems.lock(LockMetal.IRON)));
    context.setBlockState(LOWER_HALF, Blocks.STONE);

    context.assertTrue(
        use(context, player) == ActionResult.PASS, "A lock belongs on a door, nowhere else");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void withTheSystemOffAnExistingLockStopsBeingEnforced(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    LockTestSupport.fit(context, LOWER_HALF, true);

    LockTestSupport.withLockConfig(
        locks -> locks.withLocksEnabled(false),
        () ->
            context.assertTrue(
                use(context, player) == ActionResult.PASS,
                "With locks off the door should open as any other door does"));
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void withTheSystemOffAnExistingLockIsStillRemembered(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    final DoorLock lock = LockTestSupport.fit(context, LOWER_HALF, true);

    LockTestSupport.withLockConfig(
        locks -> locks.withLocksEnabled(false),
        () ->
            context.assertTrue(
                DoorLocks.at(context.getWorld(), absoluteDoor(context)).equals(Optional.of(lock)),
                "Switching the system off must not quietly unlock every door on the server"));
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void withTheSystemOffNoNewLockCanBeFitted(TestContext context) {
    final PlayerEntity player = holding(context, new ItemStack(LockItems.lock(LockMetal.IRON)));
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);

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

  private static BlockPos absoluteDoor(final TestContext context) {
    return context.getAbsolutePos(LOWER_HALF);
  }

  private static PlayerEntity holding(final TestContext context, final ItemStack stack) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player.setStackInHand(Hand.MAIN_HAND, stack);
    return player;
  }

  private static PlayerEntity sneakingWithKey(final TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player.getInventory().setStack(0, LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));
    player.setSneaking(true);
    return player;
  }

  private static ActionResult use(final TestContext context, final PlayerEntity player) {
    final ServerWorld world = context.getWorld();
    return UseBlockCallback.EVENT
        .invoker()
        .interact(player, world, Hand.MAIN_HAND, DoorTestSupport.hitOn(context, LOWER_HALF));
  }
}
