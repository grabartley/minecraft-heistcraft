package com.grahambartley.moredoors.lock;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class LockBreakers {

  private static BlockPos anchor;
  private static boolean creative;

  private LockBreakers() {}

  public static void starts(
      final ServerWorld world, final PlayerEntity player, final BlockPos pos) {
    anchor = LockAnchor.of(world, pos).orElse(null);
    creative = player != null && player.isCreative();
  }

  public static void finishes() {
    anchor = null;
    creative = false;
  }

  public static boolean isCreativeAt(final BlockPos pos) {
    return creative && pos.equals(anchor);
  }
}
