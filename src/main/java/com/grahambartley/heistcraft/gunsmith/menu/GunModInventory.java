package com.grahambartley.heistcraft.gunsmith.menu;

import com.grahambartley.heistcraft.gunsmith.GunModSlots;
import com.grahambartley.shared.guns.data.GunData;
import com.grahambartley.shared.guns.data.GunSpec;
import com.grahambartley.shared.guns.data.ModSpec;
import com.grahambartley.shared.guns.item.GunItem;
import com.grahambartley.shared.guns.item.GunMods;
import com.grahambartley.shared.guns.state.GunComponents;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

public final class GunModInventory implements Inventory {

  private final Inventory gun;
  private final Supplier<GunData> data;

  public GunModInventory(final Inventory gun, final Supplier<GunData> data) {
    this.gun = gun;
    this.data = data;
  }

  public static String slotName(final int index) {
    return GunModSlots.ALL.get(index);
  }

  public Optional<GunSpec> spec() {
    final ItemStack held = gun.getStack(0);
    return held.getItem() instanceof GunItem item ? data.get().gun(item.gun()) : Optional.empty();
  }

  public boolean has(final int index) {
    return spec().map(found -> found.modSlots().containsKey(slotName(index))).orElse(false);
  }

  public boolean fits(final int index, final ItemStack mod) {
    return spec()
        .flatMap(found -> GunMods.fitting(found, data.get(), mod))
        .map(ModSpec::slot)
        .filter(slotName(index)::equals)
        .isPresent();
  }

  public Optional<Integer> slotFor(final ItemStack mod) {
    return spec()
        .flatMap(found -> GunMods.fitting(found, data.get(), mod))
        .map(found -> GunModSlots.ALL.indexOf(found.slot()))
        .filter(index -> index >= 0);
  }

  @Override
  public int size() {
    return GunModSlots.ALL.size();
  }

  @Override
  public boolean isEmpty() {
    return GunComponents.state(gun.getStack(0)).mods().isEmpty();
  }

  @Override
  public ItemStack getStack(final int index) {
    final ItemStack held = gun.getStack(0);
    if (held.isEmpty()) {
      return ItemStack.EMPTY;
    }
    return GunComponents.state(held).mods().getOrDefault(slotName(index), ItemStack.EMPTY).copy();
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
    final ItemStack removed = GunMods.remove(held, slotName(index));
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
      GunMods.remove(held, slotName(index));
    } else if (fits(index, stack)) {
      GunMods.fit(held, stack, data.get());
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
