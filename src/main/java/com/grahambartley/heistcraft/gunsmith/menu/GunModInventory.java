package com.grahambartley.heistcraft.gunsmith.menu;

import com.grahambartley.heistcraft.gunsmith.GunModSlots;
import com.grahambartley.shared.guns.api.FittedMods;
import com.grahambartley.shared.guns.api.GunInfo;
import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

public final class GunModInventory implements Inventory {

  private final PlayerEntity player;
  private final Inventory gun;

  public GunModInventory(final PlayerEntity player, final Inventory gun) {
    this.player = player;
    this.gun = gun;
  }

  public static String slotName(final int index) {
    return GunModSlots.ALL.get(index);
  }

  public boolean has(final int index) {
    return GunInfo.of(player.getWorld(), gun.getStack(0))
        .map(found -> found.modSlots().contains(slotName(index)))
        .orElse(false);
  }

  public boolean fits(final int index, final ItemStack mod) {
    return slotFor(mod).filter(slot -> slot == index).isPresent();
  }

  public Optional<Integer> slotFor(final ItemStack mod) {
    return FittedMods.slotFor(player.getWorld(), gun.getStack(0), mod)
        .map(GunModSlots.ALL::indexOf)
        .filter(index -> index >= 0);
  }

  @Override
  public int size() {
    return GunModSlots.ALL.size();
  }

  @Override
  public boolean isEmpty() {
    return FittedMods.list(gun.getStack(0)).isEmpty();
  }

  @Override
  public ItemStack getStack(final int index) {
    final ItemStack held = gun.getStack(0);
    if (held.isEmpty()) {
      return ItemStack.EMPTY;
    }
    return FittedMods.list(held).getOrDefault(slotName(index), ItemStack.EMPTY);
  }

  @Override
  public ItemStack removeStack(final int index, final int amount) {
    if (amount <= 0) {
      return ItemStack.EMPTY;
    }
    return removeStack(index);
  }

  @Override
  public ItemStack removeStack(final int index) {
    final ItemStack held = gun.getStack(0);
    if (held.isEmpty()) {
      return ItemStack.EMPTY;
    }
    final ItemStack removed = FittedMods.takeOff(player, held, slotName(index));
    markDirty();
    return removed;
  }

  @Override
  public void setStack(final int index, final ItemStack stack) {
    final ItemStack held = gun.getStack(0);
    if (held.isEmpty()) {
      return;
    }
    if (stack.isEmpty()) {
      FittedMods.takeOff(player, held, slotName(index));
    } else if (fits(index, stack)) {
      FittedMods.fit(player, held, stack);
    }
    markDirty();
  }

  @Override
  public int getMaxCountPerStack() {
    return 1;
  }

  @Override
  public void markDirty() {
    gun.markDirty();
  }

  @Override
  public boolean canPlayerUse(final PlayerEntity player) {
    return true;
  }

  @Override
  public void clear() {
    for (int index = 0; index < size(); index++) {
      removeStack(index);
    }
  }
}
