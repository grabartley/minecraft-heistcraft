package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class HeistMasks {

  public static final TagKey<Item> MASKS =
      TagKey.of(RegistryKeys.ITEM, Identifier.of(HeistCraft.MOD_ID, "heist_masks"));

  private HeistMasks() {}

  public static boolean hides(final PlayerEntity player) {
    return player.getEquippedStack(EquipmentSlot.HEAD).isIn(MASKS);
  }
}
