package com.grahambartley.moredoors.lock;

import net.minecraft.entity.player.PlayerEntity;

public final class LockBreakers {

  private static PlayerEntity breaking;

  private LockBreakers() {}

  public static void starts(final PlayerEntity player) {
    breaking = player;
  }

  public static void finishes() {
    breaking = null;
  }

  public static boolean isCreative() {
    return breaking != null && breaking.isCreative();
  }
}
