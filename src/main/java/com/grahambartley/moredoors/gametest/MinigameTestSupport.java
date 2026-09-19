package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.PickingConfig;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.PickAttempts;
import com.grahambartley.moredoors.lock.PuzzleAttempts;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class MinigameTestSupport {

  public static final int PICKS_CARRIED = 2;

  private static final BlockPos STAND = new BlockPos(2, 1, 3);

  private MinigameTestSupport() {}

  public static ServerPlayerEntity picker(final TestContext context) {
    final ConnectedTestPlayer joined = joinAt(context);
    context.addFinalTask(joined::close);
    return readyToPick(context, joined.player());
  }

  public static ConnectedTestPlayer joinAt(final TestContext context) {
    context.setBlockState(STAND.down(), Blocks.STONE);
    context.setBlockState(STAND, Blocks.AIR);
    return ConnectedTestPlayer.join(context);
  }

  public static ServerPlayerEntity readyToPick(
      final TestContext context, final ServerPlayerEntity player) {
    final BlockPos stand = context.getAbsolutePos(STAND);
    player.changeGameMode(GameMode.SURVIVAL);
    player.setNoGravity(true);
    player.refreshPositionAndAngles(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, 0f, 0f);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick(), PICKS_CARRIED));
    player.setSneaking(true);
    return player;
  }

  public static void lockedDoor(final TestContext context, final LockMetal metal) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, metal, true);
  }

  public static Optional<DoorLock> lockOn(final TestContext context) {
    return DoorLocks.store(context.getWorld())
        .get(context.getAbsolutePos(LockTestSupport.LOWER_HALF));
  }

  public static void use(final TestContext context, final ServerPlayerEntity player) {
    UseBlockCallback.EVENT
        .invoker()
        .interact(
            player,
            context.getWorld(),
            Hand.MAIN_HAND,
            DoorTestSupport.hitOn(context, LockTestSupport.LOWER_HALF));
  }

  public static void picking(final boolean minigameEnabled, final float breakChance) {
    PickAttempts.shared().clear();
    PuzzleAttempts.shared().clear();
    LockTestSupport.applyLockConfig(
        locks ->
            locks.withPicking(
                locks
                    .picking()
                    .withDurations(LockTestSupport.FAST_PICKS)
                    .withBreakChance(breakChance)
                    .withMinigameEnabled(minigameEnabled)));
  }

  public static void restore() {
    PickAttempts.shared().clear();
    PuzzleAttempts.shared().clear();
    LockTestSupport.applyLockConfig(locks -> locks.withPicking(PickingConfig.DEFAULT));
  }
}
