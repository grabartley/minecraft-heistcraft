package com.grahambartley.heistcraft.gunsmith.menu;

import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

public final class BenchResultSlot extends TabSlot {

  private final PlayerEntity player;
  private final BiConsumer<PlayerEntity, ItemStack> taken;
  private int amount;

  public BenchResultSlot(
      final Inventory inventory,
      final GunsmithLayout.Point at,
      final GunsmithTab tab,
      final Supplier<GunsmithTab> showing,
      final PlayerEntity player,
      final BiConsumer<PlayerEntity, ItemStack> taken) {
    super(inventory, 0, at, tab, showing, stack -> false);
    this.player = player;
    this.taken = taken;
  }

  @Override
  public ItemStack takeStack(final int count) {
    if (hasStack()) {
      amount += Math.min(count, getStack().getCount());
    }
    return super.takeStack(count);
  }

  @Override
  protected void onCrafted(final ItemStack stack, final int count) {
    amount += count;
    onCrafted(stack);
  }

  @Override
  protected void onTake(final int count) {
    amount += count;
  }

  @Override
  protected void onCrafted(final ItemStack stack) {
    if (amount > 0) {
      stack.onCraftByPlayer(player.getWorld(), player, amount);
    }
    amount = 0;
  }

  @Override
  public void onTakeItem(final PlayerEntity taker, final ItemStack stack) {
    onCrafted(stack);
    taken.accept(taker, stack);
  }

  @Override
  public boolean disablesDynamicDisplay() {
    return true;
  }
}
