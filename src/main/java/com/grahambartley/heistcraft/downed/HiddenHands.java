package com.grahambartley.heistcraft.downed;

import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.Hands;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public final class HiddenHands {

  private HiddenHands() {}

  public static boolean areTaken(final PlayerEntity player) {
    return BodyCarrying.isCarrying(player) || Downed.isDown(player);
  }

  public static boolean hides(final PlayerEntity player, final EquipmentSlot slot) {
    if (slot.getType() != EquipmentSlot.Type.HAND) {
      return false;
    }
    if (BodyCarrying.isCarrying(player)) {
      return true;
    }
    return Downed.isDown(player) && !(slot == EquipmentSlot.MAINHAND && holdsOneHandedGun(player));
  }

  private static boolean holdsOneHandedGun(final PlayerEntity player) {
    final ItemStack held = player.getInventory().getMainHandStack();
    return GunInfo.of(player.getWorld(), held).filter(gun -> gun.hands() == Hands.ONE).isPresent();
  }
}
