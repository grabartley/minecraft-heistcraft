package com.grahambartley.heistcraft.lock;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class LockBreakers {

  private static RegistryKey<World> dimension;
  private static BlockPos anchor;
  private static boolean creative;

  private LockBreakers() {}

  public static void starts(
      final ServerWorld world, final PlayerEntity player, final BlockPos pos) {
    dimension = world.getRegistryKey();
    anchor = LockAnchor.of(world, pos).orElse(null);
    creative = player != null && player.isCreative();
  }

  public static void finishes() {
    dimension = null;
    anchor = null;
    creative = false;
  }

  public static boolean consumeCreativeAt(final ServerWorld world, final BlockPos pos) {
    if (!creative || !world.getRegistryKey().equals(dimension) || !pos.equals(anchor)) {
      return false;
    }
    finishes();
    return true;
  }
}
