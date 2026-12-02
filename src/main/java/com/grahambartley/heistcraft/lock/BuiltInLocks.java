package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.attachment.DoorRemovalCause;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.hatch.ModHatches;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.vault.seal.SealedVaultDoorBlock;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class BuiltInLocks {

  private static final Map<Identifier, BuiltInLockSlot> SLOTS =
      Stream.concat(
              ModDoors.DEFINITIONS.stream()
                  .filter(definition -> definition.builtInLock().isPresent())
                  .map(door -> Map.entry(door.id(), door.builtInLock().orElseThrow())),
              ModHatches.DEFINITIONS.stream()
                  .filter(definition -> definition.builtInLock().isPresent())
                  .map(hatch -> Map.entry(hatch.id(), hatch.builtInLock().orElseThrow())))
          .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));

  private BuiltInLocks() {}

  public static Optional<BuiltInLockSlot> slotOf(final Block block) {
    return Optional.ofNullable(SLOTS.get(Registries.BLOCK.getId(block)));
  }

  public static boolean isBuiltIn(final Block block, final HeistCraftConfig config) {
    return block instanceof SealedVaultDoorBlock
        || (config.builtInLocks().builtInLocksEnabled() && slotOf(block).isPresent());
  }

  public static void onPlaced(
      final ServerWorld world,
      final BlockPos anchor,
      final Block door,
      final ItemStack stack,
      final PlayerEntity player) {
    slotOf(door)
        .flatMap(
            slot ->
                BuiltInLockPlacing.plan(
                    LockIdentity.of(stack),
                    Optional.ofNullable(stack.get(LockComponents.builtInMetal())),
                    LockAlarms.isFitted(stack),
                    slot,
                    ServerConfigHolder.current(),
                    () -> LockMinting.mint(stack.copyWithCount(1))))
        .ifPresent(placing -> place(world, anchor, placing, player));
  }

  public static ItemStack keptOnDrop(
      final ServerWorld world, final BlockPos anchor, final Block door, final ItemStack drop) {
    final HeistCraftConfig config = ServerConfigHolder.current();
    if (!isBuiltIn(door, config)) {
      return drop;
    }
    DoorLocks.store(world)
        .get(anchor)
        .filter(
            lock ->
                LockRemoval.dropsItem(
                    DoorRemovalCause.BROKEN,
                    false,
                    config.locks().dropLockOnBreak(),
                    lock.locked()))
        .ifPresent(lock -> stamp(drop, lock));
    return drop;
  }

  private static void place(
      final ServerWorld world,
      final BlockPos anchor,
      final BuiltInLockPlacing placing,
      final PlayerEntity player) {
    DoorLocks.put(world, anchor, placing.lock());
    if (placing.givesKey() && player != null) {
      MatchingKey.handTo(player, placing.lock().metal(), placing.lock().id());
    }
  }

  private static void stamp(final ItemStack drop, final DoorLock lock) {
    LockIdentity.stamp(drop, lock.id());
    drop.set(LockComponents.builtInMetal(), lock.metal());
    if (lock.alarmed()) {
      LockAlarms.fit(drop);
    }
  }
}
