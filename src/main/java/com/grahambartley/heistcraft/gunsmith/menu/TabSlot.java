package com.grahambartley.heistcraft.gunsmith.menu;

import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class TabSlot extends Slot {

  private final GunsmithTab tab;
  private final Supplier<GunsmithTab> showing;
  private final Predicate<ItemStack> accepts;

  public TabSlot(
      final Inventory inventory,
      final int index,
      final GunsmithLayout.Point at,
      final GunsmithTab tab,
      final Supplier<GunsmithTab> showing,
      final Predicate<ItemStack> accepts) {
    super(inventory, index, at.x(), at.y());
    this.tab = tab;
    this.showing = showing;
    this.accepts = accepts;
  }

  public GunsmithTab tab() {
    return tab;
  }

  @Override
  public boolean isEnabled() {
    return showing.get() == tab;
  }

  @Override
  public boolean canInsert(final ItemStack stack) {
    return accepts.test(stack);
  }
}
