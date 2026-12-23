package com.grahambartley.heistcraft.vault.twin;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.LockFeedback;
import com.grahambartley.heistcraft.lock.LockUse;
import com.grahambartley.heistcraft.lock.pick.Lockpicks;
import com.grahambartley.heistcraft.sound.ModSounds;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.clock.HeistClocks;
import com.grahambartley.heistcraft.vault.loot.BoxLock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class TwinKeyholeUse {

  public static final String WAITING_KEY = "heistcraft.twin_keyhole.waiting";
  public static final String SAME_HAND_KEY = "heistcraft.twin_keyhole.same_hand";
  public static final String OPENED_KEY = "heistcraft.twin_keyhole.opened";

  private TwinKeyholeUse() {}

  static void use(final ServerWorld world, final BlockPos pos, final ServerPlayerEntity player) {
    if (!(world.getBlockEntity(pos) instanceof TwinKeyholeBlockEntity keyhole)) {
      return;
    }
    final Optional<DoorLock> lock = keyhole.asLock().filter(fitted -> keyhole.isPickable());
    if (lock.isEmpty()) {
      return;
    }
    if (Lockpicks.isLockpick(player.getMainHandStack())) {
      LockFeedback.give(
          world,
          pos,
          player,
          LockUse.beginPicking(pos, player, lock.get(), ServerConfigHolder.current().locks()));
      return;
    }
    turn(world, pos, keyhole, new TwinTurn(player.getUuid(), world.getTime()), player);
  }

  private static void turn(
      final ServerWorld world,
      final BlockPos pos,
      final TwinKeyholeBlockEntity keyhole,
      final TwinTurn turn,
      final ServerPlayerEntity player) {
    final Optional<TwinTurn> partner =
        lockedBox(world, pos)
            .map(box -> TwinLayout.partnerOf(pos, box))
            .map(world::getBlockEntity)
            .filter(TwinKeyholeBlockEntity.class::isInstance)
            .map(TwinKeyholeBlockEntity.class::cast)
            .flatMap(other -> other.turnAt(turn.tick()));
    if (partner.filter(turn::opensWith).isPresent()) {
      open(world, pos, Set.of(turn.player(), partner.get().player()));
      player.sendMessage(Text.translatable(OPENED_KEY), true);
      return;
    }
    keyhole.turned(turn);
    show(world, pos, true);
    world.scheduleBlockTick(pos, TwinKeyholes.block(), TwinTurn.WINDOW_TICKS + 1);
    click(world, pos, ModSounds.lock());
    player.sendMessage(Text.translatable(partner.isPresent() ? SAME_HAND_KEY : WAITING_KEY), true);
  }

  static void open(final ServerWorld world, final BlockPos pos, final Set<UUID> hands) {
    lockedBox(world, pos)
        .ifPresent(
            box -> {
              HeistClocks.start(world, box, hands);
              show(world, pos, true);
              show(world, TwinLayout.partnerOf(pos, box), true);
              if (world.getBlockEntity(box) instanceof DepositBoxBlockEntity unlocked) {
                unlocked.unlock(hands);
              }
              final VaultSites sites = VaultSites.of(world);
              sites
                  .activeAt(box)
                  .ifPresent(site -> sites.updateRun(site.key(), run -> run.withTeam(hands)));
              click(world, box, ModSounds.unlock());
            });
  }

  static void springBack(final ServerWorld world, final BlockPos pos, final BlockState state) {
    if (!state.get(TwinKeyholeBlock.TURNED)
        || lockedBox(world, pos).isEmpty()
        || !(world.getBlockEntity(pos) instanceof TwinKeyholeBlockEntity keyhole)) {
      return;
    }
    if (keyhole.turnAt(world.getTime()).isPresent()) {
      world.scheduleBlockTick(pos, TwinKeyholes.block(), 1);
      return;
    }
    show(world, pos, false);
    click(world, pos, ModSounds.rattle());
  }

  static Optional<BlockPos> lockedBox(final ServerWorld world, final BlockPos keyhole) {
    final BlockState state = world.getBlockState(keyhole);
    if (!(state.getBlock() instanceof TwinKeyholeBlock)) {
      return Optional.empty();
    }
    final Direction facing = state.get(TwinKeyholeBlock.FACING);
    return TwinLayout.boxSpotsOf(keyhole, facing).stream()
        .filter(spot -> isLockedCrewBox(world.getBlockState(spot)))
        .findFirst();
  }

  private static boolean isLockedCrewBox(final BlockState state) {
    return state.getBlock() instanceof DepositBoxBlock
        && state.get(DepositBoxBlock.KIND) == DepositBoxKind.CREW
        && state.get(DepositBoxBlock.LOCK) == BoxLock.TWIN;
  }

  private static void show(final ServerWorld world, final BlockPos pos, final boolean turned) {
    final BlockState state = world.getBlockState(pos);
    if (state.getBlock() instanceof TwinKeyholeBlock
        && state.get(TwinKeyholeBlock.TURNED) != turned) {
      world.setBlockState(pos, state.with(TwinKeyholeBlock.TURNED, turned));
    }
  }

  private static void click(final ServerWorld world, final BlockPos pos, final SoundEvent sound) {
    SoundPlayer.shared()
        .atBlock(world, pos, SoundCue.block(sound, LockFeedback.VOLUME, LockFeedback.PITCH));
  }
}
