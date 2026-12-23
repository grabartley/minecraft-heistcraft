package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.bag.HeavyLoot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

final class TakeOnlySlot extends Slot {

  TakeOnlySlot(final Inventory inventory, final int index, final int x, final int y) {
    super(inventory, index, x, y);
  }

  @Override
  public boolean canInsert(final ItemStack stack) {
    return false;
  }

  @Override
  public boolean canTakeItems(final PlayerEntity player) {
    return !HeavyLoot.needsBag(player, getStack());
  }
}
