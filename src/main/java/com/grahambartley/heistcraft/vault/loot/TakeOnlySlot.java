package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.bag.HeavyLoot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.math.BlockPos;

final class TakeOnlySlot extends Slot {

  private final BlockPos box;

  TakeOnlySlot(
      final BlockPos box, final Inventory inventory, final int index, final int x, final int y) {
    super(inventory, index, x, y);
    this.box = box;
  }

  @Override
  public boolean canInsert(final ItemStack stack) {
    return false;
  }

  @Override
  public boolean canTakeItems(final PlayerEntity player) {
    return !HeavyLoot.needsBagAt(box, player, getStack());
  }
}
