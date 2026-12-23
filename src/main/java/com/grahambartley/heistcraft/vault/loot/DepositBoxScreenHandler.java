package com.grahambartley.heistcraft.vault.loot;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

public final class DepositBoxScreenHandler extends GenericContainerScreenHandler {

  private final DepositBoxBlockEntity box;
  private final BoxShare share;
  private final int boxSlots;

  public DepositBoxScreenHandler(
      final int syncId,
      final PlayerInventory inventory,
      final DepositBoxBlockEntity box,
      final BoxShare share) {
    super(typeFor(share.rows()), syncId, inventory, share.shown(), share.rows());
    this.box = box;
    this.share = share;
    this.boxSlots = share.rows() * BoxScreenSize.SLOTS_PER_ROW;
    for (int index = 0; index < boxSlots; index++) {
      final Slot plain = slots.get(index);
      final Slot takeOnly = new TakeOnlySlot(share.shown(), index, plain.x, plain.y);
      takeOnly.id = index;
      slots.set(index, takeOnly);
    }
    box.opened(inventory.player);
  }

  private static ScreenHandlerType<?> typeFor(final int rows) {
    return switch (rows) {
      case 1 -> ScreenHandlerType.GENERIC_9X1;
      case 2 -> ScreenHandlerType.GENERIC_9X2;
      case 3 -> ScreenHandlerType.GENERIC_9X3;
      case 4 -> ScreenHandlerType.GENERIC_9X4;
      case 5 -> ScreenHandlerType.GENERIC_9X5;
      default -> ScreenHandlerType.GENERIC_9X6;
    };
  }

  public DepositBoxBlockEntity box() {
    return box;
  }

  @Override
  public boolean canUse(final PlayerEntity player) {
    return Inventory.canPlayerUse(box, player);
  }

  @Override
  public ItemStack quickMove(final PlayerEntity player, final int slot) {
    return slot < boxSlots ? super.quickMove(player, slot) : ItemStack.EMPTY;
  }

  @Override
  public void onSlotClick(
      final int slot, final int button, final SlotActionType action, final PlayerEntity player) {
    final int before = share.total();
    final int emeralds = share.emeralds();
    super.onSlotClick(slot, button, action, player);
    if (share.total() < before) {
      share.refill();
      box.taken(player, emeralds - share.emeralds());
    }
  }

  @Override
  public void onClosed(final PlayerEntity player) {
    super.onClosed(player);
    box.closed(player);
  }
}
