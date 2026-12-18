package com.grahambartley.heistcraft.client.crew;

import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class MaskedNames {

  private MaskedNames() {}

  public static boolean shows(final LivingEntity entity, final boolean shown) {
    if (!shown || !(entity instanceof PlayerEntity player)) {
      return shown;
    }
    return !hides(
        player.getEquippedStack(EquipmentSlot.HEAD).isOf(HeistGear.heistMask()),
        player == MinecraftClient.getInstance().player,
        CrewClient.isMate(player.getUuid()));
  }

  static boolean hides(final boolean masked, final boolean self, final boolean mate) {
    return masked && !self && !mate;
  }
}
