package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;

public final class HeistMasks {

  private HeistMasks() {}

  public static boolean hides(final PlayerEntity player) {
    return player.getEquippedStack(EquipmentSlot.HEAD).isOf(HeistGear.heistMask());
  }
}
