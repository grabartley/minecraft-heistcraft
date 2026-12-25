package com.grahambartley.heistcraft.lock;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class LockBreakers {

  private static final Break NONE = new Break(null, null, false, null, false);
  private static final Deque<Break> INTERRUPTED = new ArrayDeque<>();

  private static Break current = NONE;

  private LockBreakers() {}

  public static void starts(
      final ServerWorld world, final PlayerEntity player, final BlockPos pos) {
    current =
        new Break(
            world.getRegistryKey(),
            LockAnchor.of(world, pos).orElse(null),
            player != null && player.isCreative(),
            player,
            false);
  }

  public static void finishes() {
    current = NONE;
  }

  public static void blastStarts(final ServerWorld world, final Entity culprit) {
    INTERRUPTED.push(current);
    current =
        new Break(
            world.getRegistryKey(),
            null,
            false,
            culprit instanceof PlayerEntity player ? player : null,
            true);
  }

  public static void blastFinishes() {
    current = INTERRUPTED.isEmpty() ? NONE : INTERRUPTED.pop();
  }

  static void forgetAll() {
    INTERRUPTED.clear();
    finishes();
  }

  static Optional<PlayerEntity> breakerIn(final ServerWorld world) {
    return Optional.ofNullable(current.breaker())
        .filter(player -> world.getRegistryKey().equals(current.dimension()));
  }

  static Optional<PlayerEntity> blasterIn(final ServerWorld world) {
    return breakerIn(world).filter(player -> current.blast());
  }

  public static boolean consumeCreativeAt(final ServerWorld world, final BlockPos pos) {
    if (!current.creative()
        || !world.getRegistryKey().equals(current.dimension())
        || !pos.equals(current.anchor())) {
      return false;
    }
    finishes();
    return true;
  }

  private record Break(
      RegistryKey<World> dimension,
      BlockPos anchor,
      boolean creative,
      PlayerEntity breaker,
      boolean blast) {}
}
