package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.gate.GateLeverBlock;
import com.grahambartley.heistcraft.gate.GateLeverBlockEntity;
import com.grahambartley.heistcraft.gate.GateLeverLinks;
import com.grahambartley.heistcraft.gate.GateLeverStates;
import com.grahambartley.heistcraft.gate.GateLevers;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockLeaf;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.LockVisibility;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.WallMountedBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class GateLeverGameTest implements FabricGameTest {

  private static final String BATCH = "gate-levers";
  private static final String TEMPLATE = RisingTestSupport.TEMPLATE;
  private static final String GATE = RisingTestSupport.PORTCULLIS;
  private static final int TICK_LIMIT = 200;
  private static final BlockPos FIRST_LEVER = new BlockPos(1, 1, 6);
  private static final BlockPos SECOND_LEVER = new BlockPos(7, 1, 6);
  private static final BlockPos PLAYER_SPOT = new BlockPos(3, 1, 6);
  private static final BlockPos SECOND_PLAYER_SPOT = new BlockPos(5, 1, 6);

  private static BlockPos leverAt(
      final TestContext context, final BlockPos relative, final DoorStructure gate) {
    context.setBlockState(relative.down(), Blocks.STONE);
    context.setBlockState(
        relative,
        GateLevers.block().getDefaultState().with(WallMountedBlock.FACE, BlockFace.FLOOR));
    final BlockPos absolute = context.getAbsolutePos(relative);
    GateLeverStates.install(context.getWorld(), absolute, gate.origin());
    return absolute;
  }

  private static boolean raised(final TestContext context, final BlockPos absoluteLever) {
    return context.getWorld().getBlockState(absoluteLever).get(GateLeverBlock.RAISED);
  }

  private static void link(
      final TestContext context,
      final ServerPlayerEntity player,
      final ItemStack stack,
      final DoorStructure gate) {
    player.setStackInHand(Hand.MAIN_HAND, stack);
    player.setSneaking(true);
    GateLevers.item()
        .useOnBlock(
            new ItemUsageContext(
                player,
                Hand.MAIN_HAND,
                new BlockHitResult(
                    Vec3d.ofCenter(gate.origin()), Direction.SOUTH, gate.origin(), false)));
    player.setSneaking(false);
  }

  private static ActionResult place(
      final TestContext context,
      final ServerPlayerEntity player,
      final ItemStack stack,
      final BlockPos relativeSupport) {
    final BlockPos support = context.getAbsolutePos(relativeSupport);
    context.setBlockState(relativeSupport, Blocks.STONE);
    return GateLevers.item()
        .place(
            new ItemPlacementContext(
                player,
                Hand.MAIN_HAND,
                stack,
                new BlockHitResult(Vec3d.ofCenter(support.up()), Direction.UP, support, false)));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPadlockIsRefusedAndKept(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, GATE, 1, 2);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    final ItemStack padlock = new ItemStack(LockItems.lock(LockMetal.IRON));
    player.setStackInHand(Hand.MAIN_HAND, padlock);

    UseBlockCallback.EVENT
        .invoker()
        .interact(
            player,
            context.getWorld(),
            Hand.MAIN_HAND,
            new BlockHitResult(
                Vec3d.ofCenter(gate.origin()), Direction.SOUTH, gate.origin(), false));

    context.assertTrue(padlock.getCount() == 1, "The padlock should be kept");
    context.assertTrue(
        DoorLocks.at(context.getWorld(), gate.origin()).isEmpty(), "No lock should be fitted");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void twoPlayersWorkAGateWithNoRedstoneAndTheFirstEarnsGatekeeper(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, GATE, 1, 2);
    final int rise = RisingTestSupport.fullRiseTicks(context, gate);
    final BlockPos lever = leverAt(context, FIRST_LEVER, gate);
    final ServerPlayerEntity raiser = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    final ServerPlayerEntity lowerer =
        AdvancementTestSupport.survivorAt(context, SECOND_PLAYER_SPOT);

    context.useBlock(FIRST_LEVER, raiser);

    context.runAtTick(
        rise + 2L,
        () -> {
          context.assertTrue(
              RisingTestSupport.isSettled(context, gate, true), "The pull should raise the gate");
          context.assertTrue(raised(context, lever), "The lever should show the gate raised");
          context.assertTrue(
              AdvancementTestSupport.earned(context, raiser, "gatekeeper"),
              "Raising the gate should earn Gatekeeper");
          context.useBlock(FIRST_LEVER, lowerer);
        });
    context.runAtTick(
        2L * rise + 4L,
        () -> {
          context.assertTrue(
              RisingTestSupport.isSettled(context, gate, false),
              "The second pull should lower the gate");
          context.assertFalse(raised(context, lever), "The lever should show the gate lowered");
          context.assertFalse(
              AdvancementTestSupport.earned(context, lowerer, "gatekeeper"),
              "Lowering a gate should not earn Gatekeeper");
          context.getWorld().getServer().getPlayerManager().remove(lowerer);
          ConnectedTestPlayer.finish(context, raiser);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void twoPlayersPullingInOneTickMoveTheGateOnce(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, GATE, 1, 2);
    final BlockPos first = leverAt(context, FIRST_LEVER, gate);
    final BlockPos second = leverAt(context, SECOND_LEVER, gate);
    final ServerPlayerEntity one = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    final ServerPlayerEntity two = AdvancementTestSupport.survivorAt(context, SECOND_PLAYER_SPOT);

    context.useBlock(FIRST_LEVER, one);
    context.useBlock(SECOND_LEVER, two);

    context.assertTrue(
        DoorStructureToggle.isOpen(context.getWorld(), gate), "One pull should win, not cancel");
    context.assertTrue(raised(context, first) && raised(context, second), "Both levers follow");
    context.getWorld().getServer().getPlayerManager().remove(two);
    ConnectedTestPlayer.finish(context, one);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void twoLeversStayInStepWithThePullAndWithRedstone(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, GATE, 1, 2);
    final int rise = RisingTestSupport.fullRiseTicks(context, gate);
    final BlockPos first = leverAt(context, FIRST_LEVER, gate);
    final BlockPos second = leverAt(context, SECOND_LEVER, gate);
    final ServerPlayerEntity puller = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    final BlockPos beside = DoorTestSupport.relative(context, gate.origin()).south();

    context.useBlock(SECOND_LEVER, puller);
    context.assertTrue(raised(context, first), "The other lever should follow a pull");

    context.runAtTick(rise + 2L, () -> context.useBlock(FIRST_LEVER, puller));
    context.runAtTick(
        2L * rise + 4L,
        () -> {
          context.assertFalse(raised(context, second), "The other lever should follow back down");
          context.setBlockState(beside, Blocks.REDSTONE_BLOCK);
        });
    context.runAtTick(
        2L * rise + 8L,
        () -> {
          context.assertTrue(
              raised(context, first) && raised(context, second),
              "Both levers should follow redstone");
          ConnectedTestPlayer.finish(context, puller);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPullHoldsUntilTheSignalNextChanges(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, GATE, 1, 2);
    final int rise = RisingTestSupport.fullRiseTicks(context, gate);
    final BlockPos lever = leverAt(context, FIRST_LEVER, gate);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    final BlockPos beside = DoorTestSupport.relative(context, gate.origin()).south();
    context.setBlockState(beside, Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        rise + 2L,
        () -> {
          context.assertTrue(raised(context, lever), "Redstone should have raised the gate");
          context.useBlock(FIRST_LEVER, player);
        });
    context.runAtTick(
        2L * rise + 4L,
        () -> {
          context.assertFalse(
              DoorStructureToggle.isOpen(context.getWorld(), gate),
              "The pull should lower the gate under a live signal");
          context.setBlockState(beside, Blocks.STONE);
        });
    context.runAtTick(
        2L * rise + 8L,
        () -> {
          context.assertFalse(
              DoorStructureToggle.isOpen(context.getWorld(), gate),
              "The signal falling should leave it lowered");
          context.setBlockState(beside, Blocks.REDSTONE_BLOCK);
        });
    context.runAtTick(
        2L * rise + 12L,
        () -> {
          context.assertTrue(
              DoorStructureToggle.isOpen(context.getWorld(), gate),
              "A new signal should raise it again");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aGateClosingOntoSomeoneStopsAndReturnsAndTheLeverShowsIt(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, GATE, 1, 2);
    final int rise = RisingTestSupport.fullRiseTicks(context, gate);
    final BlockPos lever = leverAt(context, FIRST_LEVER, gate);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);

    context.useBlock(FIRST_LEVER, player);
    context.runAtTick(
        rise + 2L,
        () -> {
          final ArmorStandEntity standing =
              context.spawnEntity(
                  EntityType.ARMOR_STAND,
                  Vec3d.ofBottomCenter(DoorTestSupport.relative(context, gate.origin())));
          context.useBlock(FIRST_LEVER, player);
          context.runAtTick(
              3L * rise + 6L,
              () -> {
                context.assertTrue(
                    RisingTestSupport.isSettled(context, gate, true),
                    "The gate should have gone back up");
                context.assertTrue(raised(context, lever), "The lever should follow it back up");
                context.assertTrue(standing.isAlive(), "Nobody should be crushed");
                ConnectedTestPlayer.finish(context, player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockKeptFromAnOldSaveIsStillDrawnOnItsGate(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, GATE, 1, 2);
    DoorLocks.put(
        context.getWorld(), gate.origin(), new DoorLock(UUID.randomUUID(), LockMetal.IRON, true));
    final BlockState cell = context.getWorld().getBlockState(gate.origin());

    context.assertTrue(
        LockVisibility.isDrawn(cell, ServerConfigHolder.current()),
        "A lock holding a gate shut should not be invisible");
    context.assertEquals(
        gate.width(),
        LockLeaf.widthAt(context.getWorld(), gate.origin()),
        "The lock should be placed against the gate's real width");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedGateDoesNotRiseAndKeepsItsLock(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, GATE, 1, 2);
    final BlockPos lever = leverAt(context, FIRST_LEVER, gate);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    DoorLocks.put(
        context.getWorld(), gate.origin(), new DoorLock(UUID.randomUUID(), LockMetal.IRON, true));

    context.useBlock(FIRST_LEVER, player);

    context.assertFalse(DoorStructureToggle.isOpen(context.getWorld(), gate), "It should hold");
    context.assertFalse(raised(context, lever), "The lever should still show it lowered");
    context.assertTrue(
        DoorLocks.at(context.getWorld(), gate.origin()).isPresent(), "The lock should stay");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLeverWhoseGateIsGoneDoesNothing(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, GATE, 1, 2);
    final BlockPos lever = leverAt(context, FIRST_LEVER, gate);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    for (final BlockPos cell : gate.reservedPositions()) {
      context.getWorld().breakBlock(cell, false);
    }

    context.useBlock(FIRST_LEVER, player);

    context.assertFalse(raised(context, lever), "The lever should stay as it was");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void linkingAndPlacingOnlyEverUseUpOneLeverInRange(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, GATE, 1, 2);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    final ItemStack stack = new ItemStack(GateLevers.item(), 3);

    link(context, player, stack, gate);
    context.assertTrue(stack.getCount() == 3, "Linking should use nothing up");
    context.assertTrue(stack.contains(GateLevers.link()), "The stack should carry the link");

    final ActionResult placed = place(context, player, stack, FIRST_LEVER.down());
    final BlockPos lever = context.getAbsolutePos(FIRST_LEVER);

    context.assertTrue(placed.isAccepted(), "Placing in range should work, got " + placed);
    context.assertTrue(stack.getCount() == 2, "Placing should use exactly one");
    context.assertTrue(
        GateLeverLinks.of(context.getWorld()).leversOf(gate.origin()).contains(lever),
        "The world should know the lever follows this gate");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void placingOutOfRangeOrUnlinkedIsRefusedAndKeepsTheItem(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, GATE, 1, 2);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    final ItemStack unlinked = new ItemStack(GateLevers.item());
    final ItemStack linked = new ItemStack(GateLevers.item());
    link(context, player, linked, gate);
    final BlockPos far = new BlockPos(4, 0, 22);

    for (final ItemStack stack : List.of(unlinked, linked)) {
      final ActionResult placed = place(context, player, stack, far);
      context.assertTrue(placed == ActionResult.FAIL, "Placing should fail, got " + placed);
      context.assertTrue(stack.getCount() == 1, "The item should be kept");
    }
    context.expectBlock(Blocks.AIR, far.up());
    context.setBlockState(far, Blocks.AIR);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingALeverGivesBackOneUnlinkedLever(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, GATE, 1, 2);
    final BlockPos lever = leverAt(context, FIRST_LEVER, gate);

    context.getWorld().breakBlock(lever, true);

    final List<ItemEntity> drops =
        context.getWorld().getEntitiesByClass(ItemEntity.class, context.getTestBox(), item -> true);
    context.assertTrue(drops.size() == 1, "One drop expected, got " + drops);
    final ItemStack drop = drops.get(0).getStack();
    context.assertTrue(
        drop.isOf(GateLevers.item()) && drop.getCount() == 1, "One lever back, got " + drop);
    context.assertFalse(drop.contains(GateLevers.link()), "It should come back unlinked");
    context.assertTrue(
        GateLeverLinks.of(context.getWorld()).leversOf(gate.origin()).isEmpty(),
        "The gate should stop following a broken lever");
    context.killAllEntities(ItemEntity.class);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLeverKeepsItsLinkThroughARestartAndGivesNoSignal(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, GATE, 1, 2);
    final BlockPos lever = leverAt(context, FIRST_LEVER, gate);
    final BlockState state = context.getWorld().getBlockState(lever);
    final GateLeverBlockEntity entity = context.getBlockEntity(FIRST_LEVER);
    final NbtCompound saved = entity.createNbtWithId(context.getWorld().getRegistryManager());

    final BlockEntity restored =
        BlockEntity.createFromNbt(lever, state, saved, context.getWorld().getRegistryManager());

    context.assertTrue(
        restored instanceof GateLeverBlockEntity loaded
            && loaded.gate().filter(gate.origin()::equals).isPresent(),
        "The link should come back, got " + restored);
    context.assertFalse(state.emitsRedstonePower(), "A lever gives no redstone signal");
    context.complete();
  }
}
