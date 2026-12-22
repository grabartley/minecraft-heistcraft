package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.config.PickingConfig;
import com.grahambartley.heistcraft.gametest.AdvancementTestSupport;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.RisingTestSupport;
import com.grahambartley.heistcraft.keyhole.KeyholeSwitchBlock;
import com.grahambartley.heistcraft.keyhole.KeyholeSwitchBlockEntity;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.pick.PickAttempts;
import com.grahambartley.heistcraft.lock.pick.PuzzleAttempts;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class KeyholePickingGameTest implements FabricGameTest {

  private static final String BATCH = "keyhole-picking";
  private static final String TEMPLATE = RisingTestSupport.TEMPLATE;
  private static final int TICK_LIMIT = 80;
  private static final BlockPos PLATE = new BlockPos(2, 1, 6);
  private static final BlockPos PLAYER_SPOT = new BlockPos(4, 1, 6);

  @BeforeBatch(batchId = BATCH)
  public void pickQuickly(ServerWorld world) {
    PickAttempts.shared().clear();
    PuzzleAttempts.shared().clear();
    LockTestSupport.applyLockConfig(
        locks ->
            locks.withPicking(
                locks
                    .picking()
                    .withDurations(LockTestSupport.FAST_PICKS)
                    .withMinigameEnabled(false)));
  }

  @AfterBatch(batchId = BATCH)
  public void putThePickingConfigBack(ServerWorld world) {
    PickAttempts.shared().clear();
    LockTestSupport.applyLockConfig((LockConfig locks) -> locks.withPicking(PickingConfig.DEFAULT));
  }

  private static ServerPlayerEntity picker(final TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));
    return player;
  }

  private static void bound(final TestContext context, final LockMetal metal) {
    KeyholeSwitchGameTest.plate(context, PLATE, metal);
    final KeyholeSwitchBlockEntity entity = context.getBlockEntity(PLATE);
    entity.bind(LockTestSupport.FIRST);
  }

  private static boolean powered(final TestContext context) {
    return context.getBlockState(PLATE).get(KeyholeSwitchBlock.POWERED);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aFinishedPickGivesOnePulse(TestContext context) {
    bound(context, LockMetal.GOLD);
    final ServerPlayerEntity player = picker(context);

    KeyholeSwitchGameTest.use(context, player, PLATE);
    context.assertTrue(
        PickAttempts.shared().isPickingAt(player.getUuid(), context.getAbsolutePos(PLATE)),
        "A lockpick should start picking at the plate");

    context.runAtTick(
        LockTestSupport.FAST_PICKS.goldTicks() + 3L,
        () -> {
          context.assertTrue(powered(context), "A finished pick should pulse");
          context.assertTrue(
              PickAttempts.shared().of(player.getUuid()).isEmpty(), "The attempt should be over");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPickThatIsPutAwayGivesNoPulse(TestContext context) {
    bound(context, LockMetal.DIAMOND);
    final ServerPlayerEntity player = picker(context);

    KeyholeSwitchGameTest.use(context, player, PLATE);
    player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);

    context.runAtTick(
        LockTestSupport.FAST_PICKS.diamondTicks() + 3L,
        () -> {
          context.assertFalse(powered(context), "Giving up should not pulse");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void netheriteRefusesAPick(TestContext context) {
    bound(context, LockMetal.NETHERITE);
    final ServerPlayerEntity player = picker(context);

    KeyholeSwitchGameTest.use(context, player, PLATE);

    context.assertTrue(
        PickAttempts.shared().of(player.getUuid()).isEmpty(), "Netherite cannot be picked");
    ConnectedTestPlayer.finish(context, player);
  }
}
