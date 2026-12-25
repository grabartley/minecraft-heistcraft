package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.config.PickDurations;
import com.grahambartley.heistcraft.config.PickingConfig;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.gametest.TestSettings;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.pick.PickAttempts;
import com.grahambartley.heistcraft.lock.pick.PickControl;
import com.grahambartley.heistcraft.lock.pick.PickPuzzle;
import com.grahambartley.heistcraft.lock.pick.PuzzleAttempt;
import com.grahambartley.heistcraft.lock.pick.PuzzleAttempts;
import com.grahambartley.heistcraft.lock.pick.PuzzlePicking;
import com.grahambartley.heistcraft.network.PickControlPayload;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class MinigameTestSupport {

  private static final BlockPos STAND = new BlockPos(2, 1, 3);

  private static TestSettings.Restore settings;

  private MinigameTestSupport() {}

  public static ServerPlayerEntity picker(final TestContext context) {
    final ConnectedTestPlayer joined = joinAt(context);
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
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));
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

  public static void picking(final ServerWorld world, final boolean minigameEnabled) {
    clearAttempts();
    settings =
        TestSettings.of(PickDurations.GOLD, LockTestSupport.FAST_PICKS.goldTicks())
            .and(PickDurations.COPPER, LockTestSupport.FAST_PICKS.copperTicks())
            .and(PickDurations.IRON, LockTestSupport.FAST_PICKS.ironTicks())
            .and(PickDurations.DIAMOND, LockTestSupport.FAST_PICKS.diamondTicks())
            .and(PickingConfig.MINIGAME_ENABLED, minigameEnabled)
            .apply(world);
  }

  public static void restore() {
    clearAttempts();
    settings.close();
  }

  private static void clearAttempts() {
    PickAttempts.shared().clear();
    PuzzleAttempts.shared().clear();
  }

  public static ServerPlayerEntity knownLockPicker(
      final TestContext context,
      final LockMetal metal,
      final PickPuzzle lock,
      final int startTick) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, metal);
    context.runAtTick(startTick, () -> use(context, player));
    context.runAtTick(startTick + 1, () -> knownLock(player, lock));
    return player;
  }

  public static void knownLock(final ServerPlayerEntity player, final PickPuzzle lock) {
    final PuzzleAttempt attempt = attemptOf(player);
    PuzzleAttempts.shared()
        .replace(
            player.getUuid(),
            PuzzleAttempt.starting(
                attempt.lockId(),
                attempt.world(),
                attempt.anchor(),
                attempt.origin(),
                lock,
                attempt.rating(),
                attempt.condition(),
                attempt.picksLeft()));
  }

  public static void steer(final ServerPlayerEntity player, final PickControl control) {
    PuzzlePicking.steer(
        player, new PickControlPayload(player.currentScreenHandler.syncId, control));
  }

  public static PuzzleAttempt attemptOf(final ServerPlayerEntity player) {
    return PuzzleAttempts.shared().of(player.getUuid()).orElseThrow();
  }
}
