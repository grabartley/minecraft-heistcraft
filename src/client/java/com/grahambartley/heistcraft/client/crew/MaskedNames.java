package com.grahambartley.heistcraft.client.crew;

import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;

public final class MaskedNames {

  private MaskedNames() {}

  public static boolean shows(
      final LivingEntity entity, final boolean shown, final PlayerEntity viewer) {
    return shown && shows(entity, viewer, HeistGear.heistMask());
  }

  static boolean shows(final LivingEntity entity, final PlayerEntity viewer, final Item mask) {
    if (!(entity instanceof PlayerEntity player)) {
      return true;
    }
    return !hides(
        player.getEquippedStack(EquipmentSlot.HEAD).isOf(mask),
        player == viewer,
        CrewClient.isMate(player.getUuid()));
  }

  static boolean hides(final boolean masked, final boolean self, final boolean mate) {
    return masked && !self && !mate;
  }
}
