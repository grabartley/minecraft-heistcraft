package com.grahambartley.heistcraft.gunsmith.menu;

import com.grahambartley.shared.guns.api.FittedMods;
import com.grahambartley.shared.guns.api.GunItem;
import java.util.List;
import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public record LoneGun(ItemStack gun) {

  public static Optional<LoneGun> in(final List<ItemStack> grid) {
    final List<ItemStack> filled = grid.stream().filter(stack -> !stack.isEmpty()).toList();
    return filled.size() == 1 && filled.getFirst().getItem() instanceof GunItem
        ? Optional.of(new LoneGun(filled.getFirst()))
        : Optional.empty();
  }

  public List<ItemStack> mods() {
    return List.copyOf(FittedMods.list(gun).values());
  }

  public ItemStack takeOff(final PlayerEntity player, final int index) {
    final List<String> slots = List.copyOf(FittedMods.list(gun).keySet());
    return index >= 0 && index < slots.size()
        ? FittedMods.takeOff(player, gun, slots.get(index))
        : ItemStack.EMPTY;
  }
}
