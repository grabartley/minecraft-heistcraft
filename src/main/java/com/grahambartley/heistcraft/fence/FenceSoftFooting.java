package com.grahambartley.heistcraft.fence;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;

public final class FenceSoftFooting {

  private FenceSoftFooting() {}

  public static boolean walksSoftly(final PlayerEntity player) {
    return player.getEquippedStack(EquipmentSlot.FEET).isOf(Fences.softBoots());
  }
}
