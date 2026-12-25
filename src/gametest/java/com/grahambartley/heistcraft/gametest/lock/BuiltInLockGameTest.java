package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.config.BuiltInLockConfig;
import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.config.WorldConfig;
import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.gametest.TestSettings;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.KeyItem;
import com.grahambartley.heistcraft.lock.LockAlarms;
import com.grahambartley.heistcraft.lock.LockComponents;
import com.grahambartley.heistcraft.lock.LockFitting;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockItem;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.LockOutcome;
import com.grahambartley.heistcraft.lock.LockUseDecision;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class BuiltInLockGameTest implements FabricGameTest {

  private static final String BATCH = "built-in-locks";
  private static final int TICK_LIMIT = 40;
  private static final String VAULT = "vault_door";
  private static final String NETHERITE = "netherite_door";
  private static final Direction FACING = Direction.NORTH;
  private static final double DROP_REACH = 4.0;

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aStackOfNewDoorsHasNoIdsAndStacks(TestContext context) {
    final ItemStack first = doorItem(VAULT, 1);
    final ItemStack second = doorItem(VAULT, 1);

    context.assertTrue(LockIdentity.of(first).isEmpty(), "A new door item has no id");
    context.assertTrue(
        ItemStack.areItemsAndComponentsEqual(first, second), "New door items should stack");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void placingANewDoorGivesItALockAndThePlacerOneKey(TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    final ItemStack stack = doorItem(VAULT, 3);

    final BlockPos anchor = place(context, player, stack);

    final DoorLock lock = DoorLocks.store(context.getWorld()).get(anchor).orElseThrow();
    context.assertTrue(lock.metal() == LockMetal.IRON, "A vault door's lock is iron by default");
    context.assertTrue(!lock.locked(), "A built-in lock starts unlocked by default");
    context.assertEquals(1, LockTestSupport.keysMatching(player, lock.id()), "One matching key");
    context.assertEquals(2, stack.getCount(), "One door should have left the stack");
    context.assertTrue(
        LockIdentity.of(stack).isEmpty(), "The doors left in the stack should stay unkeyed");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aNetheriteDoorIsNetheriteAndCannotBePicked(TestContext context) {
    final BlockPos anchor =
        place(context, DoorTestSupport.survivalPlayer(context), doorItem(NETHERITE, 1));
    final DoorLock lock = DoorLocks.store(context.getWorld()).get(anchor).orElseThrow().toggled();

    context.assertTrue(lock.metal() == LockMetal.NETHERITE, "A netherite door's lock is netherite");
    context.assertTrue(
        LockUseDecision.decide(
                new ItemStack(LockItems.lockpick()),
                Optional.of(lock),
                LockFitting.BUILT_IN,
                false,
                false,
                WorldConfig.current().locks())
            == LockOutcome.PICK_UNPICKABLE,
        "Netherite still cannot be picked");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void onlyItsOwnKeyTurnsTheLock(TestContext context) {
    final PlayerEntity placer = DoorTestSupport.survivalPlayer(context);
    final BlockPos anchor = place(context, placer, doorItem(VAULT, 1));
    final PlayerEntity stranger = DoorTestSupport.survivalPlayer(context);
    stranger.setStackInHand(
        Hand.MAIN_HAND, LockTestSupport.key(LockMetal.IRON, LockTestSupport.SECOND));
    LockTestSupport.holdKeyFor(placer, lockAt(context, anchor).id());

    use(context, stranger, anchor);
    context.assertTrue(!lockAt(context, anchor).locked(), "Another key should turn nothing");

    use(context, placer, anchor);
    context.assertTrue(lockAt(context, anchor).locked(), "Its key should lock it");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPadlockIsRefusedAndKept(TestContext context) {
    final BlockPos anchor =
        place(context, DoorTestSupport.survivalPlayer(context), doorItem(VAULT, 1));
    final DoorLock lock = lockAt(context, anchor);
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lock(LockMetal.GOLD)));

    use(context, player, anchor);

    context.assertTrue(lockAt(context, anchor).equals(lock), "The built-in lock should stay");
    context.assertTrue(
        !player.getStackInHand(Hand.MAIN_HAND).isEmpty(), "The padlock should be kept");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBreachingShellUnlocksItAndSwingsTheDoorOpen(TestContext context) {
    final BlockPos anchor =
        place(context, DoorTestSupport.survivalPlayer(context), doorItem(VAULT, 1));
    final DoorLock lock = lockAt(context, anchor).toggled();
    DoorLocks.put(context.getWorld(), anchor, lock);

    FirearmTestSupport.fireAtBlock(
        context,
        FirearmTestSupport.shooter(context),
        FirearmTestSupport.loaded(Firearm.PUMP_SHOTGUN, Round.BREACHING_SHELL),
        DoorTestSupport.relative(context, anchor));

    TestWaits.when(
        context,
        FirearmTestSupport.FLIGHT_TICKS,
        () ->
            DoorStructureToggle.isOpen(
                context.getWorld(), DoorStructures.at(context.getWorld(), anchor).orElseThrow()),
        "The door should swing open",
        () -> {
          context.assertTrue(
              lockAt(context, anchor).equals(lock.toggled()), "The lock should stay, unlocked");
          context.complete();
        });
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingReturnsTheDoorWithItsIdAndNoPadlock(TestContext context) {
    final BlockPos anchor =
        place(context, DoorTestSupport.survivalPlayer(context), doorItem(VAULT, 1));
    final DoorLock lock = lockAt(context, anchor);

    breakIt(context, anchor);

    final List<ItemStack> drops = drops(context, anchor);
    context.assertEquals(1, drops.size(), "Exactly one item should come back");
    context.assertTrue(
        LockIdentity.matches(drops.get(0), lock.id()), "The door should keep its lock id");
    context.assertTrue(
        drops.get(0).get(LockComponents.builtInMetal()) == lock.metal(),
        "The door should keep its metal");
    context.assertTrue(
        !(drops.get(0).getItem() instanceof LockItem), "No padlock should come back");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingKeepsTheTumblerOnTheDoorItem(TestContext context) {
    final BlockPos anchor =
        place(context, DoorTestSupport.survivalPlayer(context), doorItem(VAULT, 1));
    final DoorLock lock = lockAt(context, anchor);
    DoorLocks.put(
        context.getWorld(), anchor, new DoorLock(lock.id(), lock.metal(), lock.locked(), true));

    breakIt(context, anchor);

    final List<ItemStack> drops = drops(context, anchor);
    context.assertEquals(1, drops.size(), "Exactly one item should come back");
    context.assertTrue(LockAlarms.isFitted(drops.get(0)), "The door should keep its tumbler");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void placingAKeptDoorKeepsItsMetalAndGivesNoKey(TestContext context) {
    final ItemStack kept = doorItem(VAULT, 1);
    LockIdentity.stamp(kept, LockTestSupport.FIRST);
    kept.set(LockComponents.builtInMetal(), LockMetal.DIAMOND);
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);

    final BlockPos anchor = place(context, player, kept);

    final DoorLock lock = lockAt(context, anchor);
    context.assertTrue(lock.id().equals(LockTestSupport.FIRST), "The id should carry over");
    context.assertTrue(lock.metal() == LockMetal.DIAMOND, "The metal should carry over");
    context.assertEquals(0, LockTestSupport.keysMatching(player, lock.id()), "No new key");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void withDroppingOffALockedDoorLosesItsId(TestContext context) {
    final BlockPos anchor =
        place(context, DoorTestSupport.survivalPlayer(context), doorItem(VAULT, 1));
    DoorLocks.put(context.getWorld(), anchor, lockAt(context, anchor).toggled());

    TestSettings.of(LockConfig.DROP_LOCK_ON_BREAK, false)
        .during(context, () -> breakIt(context, anchor));

    final List<ItemStack> drops = drops(context, anchor);
    context.assertEquals(1, drops.size(), "The door itself should still come back");
    context.assertTrue(LockIdentity.of(drops.get(0)).isEmpty(), "A locked door loses its id");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void withDroppingOffAnUnlockedDoorKeepsItsId(TestContext context) {
    final BlockPos anchor =
        place(context, DoorTestSupport.survivalPlayer(context), doorItem(VAULT, 1));
    final DoorLock lock = lockAt(context, anchor);

    TestSettings.of(LockConfig.DROP_LOCK_ON_BREAK, false)
        .during(context, () -> breakIt(context, anchor));

    context.assertTrue(
        LockIdentity.matches(drops(context, anchor).get(0), lock.id()),
        "An unlocked door keeps its id, as an unlocked padlock comes back");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aStandingDoorWithAFittedLockTreatsItAsBuiltIn(TestContext context) {
    final BlockPos anchor = standingDoor(context);
    DoorLocks.put(
        context.getWorld(), anchor, new DoorLock(LockTestSupport.FIRST, LockMetal.GOLD, false));

    breakIt(context, anchor);

    final ItemStack drop = drops(context, anchor).get(0);
    context.assertTrue(
        LockIdentity.matches(drop, LockTestSupport.FIRST), "The fitted lock's id should stay");
    context.assertTrue(
        drop.get(LockComponents.builtInMetal()) == LockMetal.GOLD, "Its metal should stay too");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aStandingDoorWithNoLockGetsNoneAndRefusesAPadlock(TestContext context) {
    final BlockPos anchor = standingDoor(context);
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lock(LockMetal.GOLD)));

    use(context, player, anchor);

    context.assertTrue(
        DoorLocks.store(context.getWorld()).get(anchor).isEmpty(), "It should stay without one");
    context.assertTrue(
        !player.getStackInHand(Hand.MAIN_HAND).isEmpty(), "The padlock should be kept");
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void withTheFeatureOffADoorPlacesBareAndTakesAPadlock(TestContext context) {
    TestSettings.of(BuiltInLockConfig.BUILT_IN_LOCKS_ENABLED, false)
        .during(
            context,
            () -> {
              final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
              final BlockPos anchor = place(context, player, doorItem(VAULT, 1));
              context.assertTrue(
                  DoorLocks.store(context.getWorld()).get(anchor).isEmpty(),
                  "It should place bare");

              player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lock(LockMetal.GOLD)));
              use(context, player, anchor);

              context.assertTrue(
                  DoorLocks.store(context.getWorld()).get(anchor).isPresent(),
                  "It should take one");
            });
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theStartingStateAndMetalFollowTheSettings(TestContext context) {
    TestSettings.of(BuiltInLockConfig.BUILT_IN_STARTS_LOCKED, true)
        .and(BuiltInLockConfig.VAULT_DOOR_METAL, LockMetal.GOLD)
        .during(
            context,
            () -> {
              final BlockPos anchor =
                  place(context, DoorTestSupport.survivalPlayer(context), doorItem(VAULT, 1));
              context.assertTrue(lockAt(context, anchor).locked(), "It should start locked");
              context.assertTrue(
                  lockAt(context, anchor).metal() == LockMetal.GOLD, "It should be gold");
            });
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void twoPlayersPlacingInOneTickMakeOneDoorAndOneKey(TestContext context) {
    final PlayerEntity first = DoorTestSupport.survivalPlayer(context);
    final PlayerEntity second = DoorTestSupport.survivalPlayer(context);
    final ItemStack firstStack = doorItem(VAULT, 1);
    final ItemStack secondStack = doorItem(VAULT, 1);

    final BlockPos anchor = place(context, first, firstStack);
    placeAt(context, second, secondStack, anchor);

    final UUID id = lockAt(context, anchor).id();
    context.assertEquals(1, LockTestSupport.keysMatching(first, id), "The first placer gets a key");
    context.assertEquals(0, carriedKeys(second), "The second placer built nothing, so gets no key");
    context.assertEquals(1, secondStack.getCount(), "The second door should stay in hand");
    context.complete();
  }

  private static int carriedKeys(final PlayerEntity player) {
    return player.getInventory().main.stream()
        .filter(stack -> stack.getItem() instanceof KeyItem)
        .mapToInt(ItemStack::getCount)
        .sum();
  }

  private static ItemStack doorItem(final String style, final int count) {
    return new ItemStack(DoorTestSupport.doorNamed(style), count);
  }

  private static DoorLock lockAt(final TestContext context, final BlockPos anchor) {
    return DoorLocks.store(context.getWorld()).get(anchor).orElseThrow();
  }

  private static BlockPos place(
      final TestContext context, final PlayerEntity player, final ItemStack stack) {
    final BlockPos origin =
        context.getAbsolutePos(DoorTestSupport.buildWall(context, FACING, 1, 2));
    placeAt(context, player, stack, origin);
    return DoorStructures.at(context.getWorld(), origin).orElseThrow().origin();
  }

  private static void placeAt(
      final TestContext context,
      final PlayerEntity player,
      final ItemStack stack,
      final BlockPos pos) {
    player.setYaw(FACING.asRotation());
    player.setStackInHand(Hand.MAIN_HAND, stack);
    ((BlockItem) stack.getItem())
        .place(
            new ItemPlacementContext(
                context.getWorld(),
                player,
                Hand.MAIN_HAND,
                stack,
                new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false)));
  }

  private static BlockPos standingDoor(final TestContext context) {
    return TestSettings.of(BuiltInLockConfig.BUILT_IN_LOCKS_ENABLED, false)
        .returning(
            context,
            () -> place(context, DoorTestSupport.survivalPlayer(context), doorItem(VAULT, 1)));
  }

  private static void use(
      final TestContext context, final PlayerEntity player, final BlockPos anchor) {
    UseBlockCallback.EVENT
        .invoker()
        .interact(
            player,
            context.getWorld(),
            Hand.MAIN_HAND,
            new BlockHitResult(Vec3d.ofCenter(anchor), Direction.NORTH, anchor, false));
  }

  private static void breakIt(final TestContext context, final BlockPos anchor) {
    final ServerWorld world = context.getWorld();
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
    PlayerBlockBreakEvents.BEFORE
        .invoker()
        .beforeBlockBreak(
            world, player, anchor, world.getBlockState(anchor), world.getBlockEntity(anchor));
    world
        .getBlockState(anchor)
        .getBlock()
        .onBreak(world, anchor, world.getBlockState(anchor), player);
    PlayerBlockBreakEvents.AFTER
        .invoker()
        .afterBlockBreak(world, player, anchor, world.getBlockState(anchor), null);
  }

  private static List<ItemStack> drops(final TestContext context, final BlockPos pos) {
    return context
        .getWorld()
        .getEntitiesByClass(
            ItemEntity.class, Box.from(pos.toCenterPos()).expand(DROP_REACH), item -> true)
        .stream()
        .map(ItemEntity::getStack)
        .toList();
  }
}
