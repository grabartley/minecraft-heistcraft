package com.grahambartley.heistcraft.gunsmith;

import com.grahambartley.heistcraft.config.WorldConfig;
import com.grahambartley.heistcraft.lock.BuiltInLocks;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLockBroadcaster;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockAnchor;
import com.grahambartley.heistcraft.lock.LockUseEvents;
import com.grahambartley.heistcraft.protection.BreakRights;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.shared.guns.api.GunEvents;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class BreachingShells {

  public static final double REACH = 4.0;
  public static final TagKey<Block> BREACHABLE_DOORS =
      TagKey.of(RegistryKeys.BLOCK, Gunsmithing.id("breachable_doors"));

  private static final float LOCK_VOLUME = 1.0f;
  private static final float LOCK_PITCH = 0.8f;

  private BreachingShells() {}

  public static void register() {
    GunEvents.BLOCK_HIT.register(BreachingShells::hit);
  }

  public static boolean breaches(final ItemStack round, final Vec3d from, final Vec3d at) {
    return Gunsmithing.roundOf(round.getItem()).filter(Round.BREACHING_SHELL::equals).isPresent()
        && from.isInRange(at, REACH);
  }

  public static boolean mayBreach(
      final ServerWorld world,
      final LivingEntity shooter,
      final BlockPos struck,
      final BlockPos anchor) {
    return !(shooter instanceof ServerPlayerEntity player)
        || Stream.of(struck, anchor)
            .distinct()
            .allMatch(pos -> BreakRights.couldBreak(world, player, pos));
  }

  private static void hit(final GunEvents.BlockHit hit) {
    if (!breaches(hit.round(), hit.from(), hit.hit().getPos())
        || !(hit.shooter().getWorld() instanceof ServerWorld world)
        || !world.getBlockState(hit.hit().getBlockPos()).isIn(BREACHABLE_DOORS)) {
      return;
    }
    final BlockPos struck = hit.hit().getBlockPos();
    LockAnchor.of(world, struck)
        .filter(anchor -> mayBreach(world, hit.shooter(), struck, anchor))
        .ifPresent(
            anchor -> {
              DoorLocks.store(world)
                  .get(anchor)
                  .ifPresent(lock -> undo(world, anchor, lock, hit.shooter()));
              swingOpen(world, anchor, hit.shooter());
            });
  }

  private static void undo(
      final ServerWorld world,
      final BlockPos anchor,
      final DoorLock lock,
      final LivingEntity shooter) {
    final Optional<PlayerEntity> intruder =
        lock.locked() && shooter instanceof PlayerEntity player
            ? Optional.of(player)
            : Optional.empty();
    intruder.ifPresent(player -> LockUseEvents.OPENED.invoker().onOpened(world, anchor, player));
    if (!BuiltInLocks.isBuiltIn(world.getBlockState(anchor).getBlock(), WorldConfig.current())) {
      shatter(world, anchor);
    } else if (lock.locked()) {
      DoorLocks.put(world, anchor, lock.toggled());
    }
    intruder.ifPresent(player -> LockUseEvents.FORCED.invoker().onOpened(world, anchor, player));
  }

  private static void shatter(final ServerWorld world, final BlockPos anchor) {
    DoorLocks.store(world).detach(anchor);
    DoorLockBroadcaster.shared().lockChanged(world, anchor, Optional.empty());
    SoundPlayer.shared()
        .atBlock(
            world, anchor, SoundCue.block(SoundEvents.ENTITY_ITEM_BREAK, LOCK_VOLUME, LOCK_PITCH));
  }

  private static void swingOpen(
      final ServerWorld world, final BlockPos anchor, final LivingEntity opener) {
    final Optional<DoorStructure> structure = DoorStructures.at(world, anchor);
    if (structure.isPresent()) {
      if (!DoorStructureToggle.isOpen(world, structure.get())
          && !DoorStructureToggle.setOpen(world, structure.get(), true, opener)) {
        DoorStructureToggle.tellIfNoRoomToSwing(world, structure.get(), opener);
      }
      return;
    }
    final BlockState state = world.getBlockState(anchor);
    if (state.getBlock() instanceof DoorBlock door && !door.isOpen(state)) {
      door.setOpen(opener, world, state, anchor, true);
    }
  }
}
