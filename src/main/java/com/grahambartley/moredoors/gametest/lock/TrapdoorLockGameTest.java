package com.grahambartley.moredoors.gametest.lock;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.PickingConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.ServerConfigService;
import com.grahambartley.moredoors.gametest.ConnectedTestPlayer;
import com.grahambartley.moredoors.gametest.DoorTestSupport;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockIdentity;
import com.grahambartley.moredoors.lock.LockItem;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.pick.PickAttempts;
import com.grahambartley.moredoors.mixin.TrapdoorFlip;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FacingBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;

public final class TrapdoorLockGameTest implements FabricGameTest {

  private static final String BATCH = "trapdoor-locks";
  private static final String PICK_BATCH = "trapdoor-lock-picking";
  private static final int TICK_LIMIT = 80;
  private static final int SETTLE_TICKS = 10;
  private static final int PICK_START_TICK = 4;
  private static final int PICK_SETTLED_TICK = 40;
  private static final int PISTON_SETTLE_TICK = 30;
  private static final long POWERED_TICKS = 10L;
  private static final double DROP_REACH = 4.0;
  private static final int POCKET_SLOT = 8;
  private static final BlockPos TRAPDOOR = LockTestSupport.LOWER_HALF;
  private static final BlockPos SIGNAL = new BlockPos(1, 1, 2);
  private static final BlockPos PISTON_POWER = new BlockPos(0, 1, 2);
  private static final BlockPos PUSHED_TO = new BlockPos(3, 1, 2);
  private static final BlockPos STAND = new BlockPos(2, 1, 3);
  private static final Map<String, Block> TRAPDOORS =
      Map.of(
          "oak",
          Blocks.OAK_TRAPDOOR,
          "iron",
          Blocks.IRON_TRAPDOOR,
          "copper",
          Blocks.COPPER_TRAPDOOR);

  @BeforeBatch(batchId = PICK_BATCH)
  public void pickQuickly(ServerWorld world) {
    PickAttempts.shared().clear();
    LockTestSupport.applyLockConfig(
        locks ->
            locks.withPicking(
                locks
                    .picking()
                    .withDurations(LockTestSupport.FAST_PICKS)
                    .withMinigameEnabled(false)));
  }

  @AfterBatch(batchId = PICK_BATCH)
  public void putThePickingConfigBack(ServerWorld world) {
    PickAttempts.shared().clear();
    LockTestSupport.applyLockConfig(locks -> locks.withPicking(PickingConfig.DEFAULT));
  }

  @CustomTestProvider
  public Collection<TestFunction> everyRuleOnEveryTrapdoor() {
    final Map<String, BiConsumer<TestContext, Block>> rules =
        Map.ofEntries(
            Map.entry("fits", TrapdoorLockGameTest::aLockFitsAndTheBlockStaysWhatItWas),
            Map.entry("toggles", TrapdoorLockGameTest::theKeyLocksAndUnlocks),
            Map.entry("wrongkey", TrapdoorLockGameTest::anotherKeyDoesNothing),
            Map.entry("refuses", TrapdoorLockGameTest::aLockedTrapdoorRefusesADirectOpening),
            Map.entry("redstone", TrapdoorLockGameTest::aLockedTrapdoorRefusesRedstone),
            Map.entry("answers", TrapdoorLockGameTest::anUnlockedTrapdoorAnswersRedstone),
            Map.entry("settles", TrapdoorLockGameTest::unlockingUnderASignalOpensIt),
            Map.entry("shuts", TrapdoorLockGameTest::aLockedOpenTrapdoorCanStillBeShut),
            Map.entry("drops", TrapdoorLockGameTest::breakingHandsTheLockBack),
            Map.entry("creative", TrapdoorLockGameTest::breakingInCreativeDropsNothing),
            Map.entry("destroys", TrapdoorLockGameTest::droppingOffDestroysALockedLock),
            Map.entry("piston", TrapdoorLockGameTest::aPistonCarriesTheLockWithTheTrapdoor),
            Map.entry("off", TrapdoorLockGameTest::switchingOffSleepsTheLockAndKeepsIt),
            Map.entry("offfit", TrapdoorLockGameTest::switchingOffRefusesAFitting),
            Map.entry("sametick", TrapdoorLockGameTest::twoPlayersFittingInOneTickUseOneLock));
    final Stream<TestFunction> ruleTests =
        rules.entrySet().stream()
            .flatMap(
                rule ->
                    TRAPDOORS.entrySet().stream()
                        .map(
                            trapdoor ->
                                function(
                                    BATCH,
                                    rule.getKey() + "." + trapdoor.getKey(),
                                    trapdoor.getValue(),
                                    rule.getValue())));
    final Stream<TestFunction> pickTests =
        TRAPDOORS.entrySet().stream()
            .map(
                trapdoor ->
                    function(
                        PICK_BATCH,
                        "picks." + trapdoor.getKey(),
                        trapdoor.getValue(),
                        TrapdoorLockGameTest::aPickOpensTheLock));
    return Stream.concat(ruleTests, pickTests).toList();
  }

  private static TestFunction function(
      final String batch,
      final String name,
      final Block trapdoor,
      final BiConsumer<TestContext, Block> body) {
    return new TestFunction(
        batch,
        "trapdoorlockgametest." + name,
        LockTestSupport.DOOR_TEMPLATE,
        TICK_LIMIT,
        0L,
        true,
        context -> body.accept(context, trapdoor));
  }

  private static void aLockFitsAndTheBlockStaysWhatItWas(
      final TestContext context, final Block trapdoor) {
    context.setBlockState(TRAPDOOR, trapdoor);
    final BlockState before = context.getBlockState(TRAPDOOR);
    final PlayerEntity player = holdingALock(context);

    final ActionResult result = use(context, player);

    context.assertTrue(result == ActionResult.SUCCESS, "Fitting a lock should consume the use");
    context.assertTrue(lockOn(context).isPresent(), "The trapdoor should carry a lock");
    context.assertTrue(
        !lockOn(context).orElseThrow().locked(), "A fitted lock should start unlocked");
    context.assertTrue(
        player.getStackInHand(Hand.MAIN_HAND).isEmpty(), "The lock item should be used up");
    context.assertTrue(
        context.getBlockState(TRAPDOOR).equals(before),
        "A lock must leave the trapdoor's block and state alone");
    context.complete();
  }

  private static void theKeyLocksAndUnlocks(final TestContext context, final Block trapdoor) {
    fitted(context, trapdoor, false);
    final PlayerEntity player = sneakingWithKey(context, LockTestSupport.FIRST);

    use(context, player);
    context.assertTrue(lockOn(context).orElseThrow().locked(), "The key should lock it");

    use(context, player);
    context.assertTrue(!lockOn(context).orElseThrow().locked(), "The key should unlock it");
    context.complete();
  }

  private static void anotherKeyDoesNothing(final TestContext context, final Block trapdoor) {
    fitted(context, trapdoor, true);

    use(context, sneakingWithKey(context, LockTestSupport.SECOND));

    context.assertTrue(
        lockOn(context).orElseThrow().locked(), "Another lock's key should turn nothing");
    context.complete();
  }

  private static void aLockedTrapdoorRefusesADirectOpening(
      final TestContext context, final Block trapdoor) {
    fitted(context, trapdoor, true);

    context.assertTrue(
        use(context, DoorTestSupport.survivalPlayer(context)) == ActionResult.SUCCESS,
        "A locked trapdoor should claim the click");
    flip(context);

    context.assertTrue(!isOpen(context), "Nothing should open a locked trapdoor");
    context.complete();
  }

  private static void aLockedTrapdoorRefusesRedstone(
      final TestContext context, final Block trapdoor) {
    fitted(context, trapdoor, true);

    context.setBlockState(SIGNAL, Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        SETTLE_TICKS,
        () -> {
          context.assertTrue(!isOpen(context), "Redstone must not open a locked trapdoor");
          context.assertTrue(
              context.getBlockState(TRAPDOOR).get(TrapdoorBlock.POWERED),
              "The block state should still tell the truth about the signal");
          context.complete();
        });
  }

  private static void anUnlockedTrapdoorAnswersRedstone(
      final TestContext context, final Block trapdoor) {
    fitted(context, trapdoor, false);

    context.setBlockState(SIGNAL, Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        SETTLE_TICKS,
        () -> {
          context.assertTrue(isOpen(context), "An unlocked lock should not stop redstone");
          context.complete();
        });
  }

  private static void unlockingUnderASignalOpensIt(
      final TestContext context, final Block trapdoor) {
    fitted(context, trapdoor, true);
    context.setBlockState(SIGNAL, Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        SETTLE_TICKS,
        () -> {
          use(context, sneakingWithKey(context, LockTestSupport.FIRST));
          context.assertTrue(
              isOpen(context), "Unlocking under a live signal should open it there and then");
          context.complete();
        });
  }

  private static void aLockedOpenTrapdoorCanStillBeShut(
      final TestContext context, final Block trapdoor) {
    context.setBlockState(TRAPDOOR, trapdoor.getDefaultState().with(TrapdoorBlock.OPEN, true));
    LockTestSupport.fit(context, TRAPDOOR, true);

    flip(context);

    context.assertTrue(!isOpen(context), "A lock stops opening, it does not trap a trapdoor open");
    context.complete();
  }

  private static void breakingHandsTheLockBack(final TestContext context, final Block trapdoor) {
    final DoorLock lock = fitted(context, trapdoor, true);

    breakIt(context, DoorTestSupport.survivalPlayer(context));

    context.assertTrue(
        droppedLockIds(context).equals(List.of(lock.id())),
        "Breaking should drop exactly its lock, got " + droppedLockIds(context));
    context.assertTrue(lockOn(context).isEmpty(), "No lock should outlive its trapdoor");
    context.complete();
  }

  private static void breakingInCreativeDropsNothing(
      final TestContext context, final Block trapdoor) {
    fitted(context, trapdoor, true);

    breakIt(context, context.createMockPlayer(GameMode.CREATIVE));

    context.assertTrue(droppedLockIds(context).isEmpty(), "Creative breaking drops nothing");
    context.complete();
  }

  private static void droppingOffDestroysALockedLock(
      final TestContext context, final Block trapdoor) {
    fitted(context, trapdoor, true);

    LockTestSupport.withLockConfig(
        locks -> locks.withDropLockOnBreak(false),
        () -> breakIt(context, DoorTestSupport.survivalPlayer(context)));

    context.assertTrue(
        droppedLockIds(context).isEmpty(), "With dropping off, a locked lock is destroyed");
    context.complete();
  }

  private static void aPistonCarriesTheLockWithTheTrapdoor(
      final TestContext context, final Block trapdoor) {
    context.setBlockState(
        SIGNAL, Blocks.PISTON.getDefaultState().with(FacingBlock.FACING, Direction.EAST));
    final DoorLock lock = fitted(context, trapdoor, true);

    context.putAndRemoveRedstoneBlock(PISTON_POWER, POWERED_TICKS);

    context.runAtTick(
        PISTON_SETTLE_TICK,
        () -> {
          final BlockPos landed = context.getAbsolutePos(PUSHED_TO);
          context.assertTrue(
              context.getBlockState(PUSHED_TO).isOf(trapdoor), "A piston should push a trapdoor");
          context.assertTrue(
              DoorLocks.at(context.getWorld(), landed).equals(Optional.of(lock)),
              "The lock should travel with the trapdoor");
          context.assertTrue(droppedLockIds(context).isEmpty(), "A carried lock does not drop");
          context.complete();
        });
  }

  private static void switchingOffSleepsTheLockAndKeepsIt(
      final TestContext context, final Block trapdoor) {
    final DoorLock lock = fitted(context, trapdoor, true);

    withTrapdoorLocksOff(
        () -> {
          flip(context);
          context.assertTrue(isOpen(context), "With trapdoor locks off a lock stops nothing");
        });

    context.assertTrue(
        lockOn(context).equals(Optional.of(lock)), "Turning the setting off keeps the lock");
    context.complete();
  }

  private static void switchingOffRefusesAFitting(final TestContext context, final Block trapdoor) {
    context.setBlockState(TRAPDOOR, trapdoor);
    final PlayerEntity player = holdingALock(context);

    withTrapdoorLocksOff(() -> use(context, player));

    context.assertTrue(lockOn(context).isEmpty(), "With trapdoor locks off none can be fitted");
    context.assertTrue(!player.getStackInHand(Hand.MAIN_HAND).isEmpty(), "A refused lock is kept");
    context.complete();
  }

  private static void twoPlayersFittingInOneTickUseOneLock(
      final TestContext context, final Block trapdoor) {
    context.setBlockState(TRAPDOOR, trapdoor);
    final PlayerEntity first = holdingALock(context);
    final PlayerEntity second = holdingALock(context);

    use(context, first);
    use(context, second);

    context.assertTrue(lockOn(context).isPresent(), "One of the two should have fitted a lock");
    context.assertTrue(
        first.getStackInHand(Hand.MAIN_HAND).isEmpty()
            && second.getStackInHand(Hand.MAIN_HAND).getCount() == 1,
        "Two locks went in, so one fitted and one in hand must come out");
    context.complete();
  }

  private static void aPickOpensTheLock(final TestContext context, final Block trapdoor) {
    fitted(context, trapdoor, true);
    context.setBlockState(STAND.down(), Blocks.STONE);
    context.setBlockState(STAND, Blocks.AIR);
    final ServerPlayerEntity player = ConnectedTestPlayer.join(context).player();
    final BlockPos stand = context.getAbsolutePos(STAND);
    player.changeGameMode(GameMode.SURVIVAL);
    player.setNoGravity(true);
    player.refreshPositionAndAngles(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, 0f, 0f);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));
    player.setSneaking(true);

    context.runAtTick(PICK_START_TICK, () -> use(context, player));
    context.runAtTick(
        PICK_SETTLED_TICK,
        () -> {
          context.assertTrue(
              !lockOn(context).orElseThrow().locked(), "The pick should have turned the lock");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  private static DoorLock fitted(
      final TestContext context, final Block trapdoor, final boolean locked) {
    context.setBlockState(TRAPDOOR, trapdoor);
    return LockTestSupport.fit(context, TRAPDOOR, locked);
  }

  private static void withTrapdoorLocksOff(final Runnable body) {
    final ServerConfigService service =
        ServerConfigHolder.service()
            .orElseThrow(
                () -> new IllegalStateException("A started server should have a config service"));
    final MoreDoorsConfig original = service.get();
    try {
      service.update(original.withHatches(original.hatches().withTrapdoorLocksEnabled(false)));
      body.run();
    } finally {
      service.update(original);
    }
  }

  private static PlayerEntity holdingALock(final TestContext context) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lock(LockMetal.IRON)));
    return player;
  }

  private static PlayerEntity sneakingWithKey(final TestContext context, final UUID id) {
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
    player.getInventory().setStack(POCKET_SLOT, LockTestSupport.key(LockMetal.IRON, id));
    player.setSneaking(true);
    return player;
  }

  private static ActionResult use(final TestContext context, final PlayerEntity player) {
    return UseBlockCallback.EVENT
        .invoker()
        .interact(
            player, context.getWorld(), Hand.MAIN_HAND, DoorTestSupport.hitOn(context, TRAPDOOR));
  }

  private static void flip(final TestContext context) {
    final BlockState state = context.getBlockState(TRAPDOOR);
    ((TrapdoorFlip) state.getBlock())
        .moreDoors$flip(state, context.getWorld(), context.getAbsolutePos(TRAPDOOR), null);
  }

  private static boolean isOpen(final TestContext context) {
    return context.getBlockState(TRAPDOOR).get(TrapdoorBlock.OPEN);
  }

  private static Optional<DoorLock> lockOn(final TestContext context) {
    return DoorLocks.store(context.getWorld()).get(context.getAbsolutePos(TRAPDOOR));
  }

  private static void breakIt(final TestContext context, final PlayerEntity player) {
    final ServerWorld world = context.getWorld();
    final BlockPos pos = context.getAbsolutePos(TRAPDOOR);
    PlayerBlockBreakEvents.BEFORE
        .invoker()
        .beforeBlockBreak(world, player, pos, world.getBlockState(pos), null);
    world.breakBlock(pos, !player.isCreative(), player);
    PlayerBlockBreakEvents.AFTER
        .invoker()
        .afterBlockBreak(world, player, pos, world.getBlockState(pos), null);
  }

  private static List<UUID> droppedLockIds(final TestContext context) {
    final BlockPos pos = context.getAbsolutePos(TRAPDOOR);
    return context
        .getWorld()
        .getEntitiesByClass(
            ItemEntity.class, Box.from(pos.toCenterPos()).expand(DROP_REACH), item -> true)
        .stream()
        .map(ItemEntity::getStack)
        .filter(stack -> stack.getItem() instanceof LockItem)
        .map(LockIdentity::of)
        .flatMap(Optional::stream)
        .toList();
  }
}
