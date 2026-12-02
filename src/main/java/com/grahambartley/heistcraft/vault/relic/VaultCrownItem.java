package com.grahambartley.heistcraft.vault.relic;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Equipment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class VaultCrownItem extends Item implements Equipment {

  public VaultCrownItem(final Settings settings) {
    super(settings);
  }

  @Override
  public EquipmentSlot getSlotType() {
    return EquipmentSlot.HEAD;
  }

  @Override
  public RegistryEntry<SoundEvent> getEquipSound() {
    return SoundEvents.ITEM_ARMOR_EQUIP_GOLD;
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    return equipAndSwap(this, world, user, hand);
  }
}
