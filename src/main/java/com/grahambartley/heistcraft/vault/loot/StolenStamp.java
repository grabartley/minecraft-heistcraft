package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.shared.menus.api.ItemStore;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Unit;

public final class StolenStamp {

  private StolenStamp() {}

  public static void stamp(final ItemStack stack) {
    stack.set(VaultItems.stolen(), Unit.INSTANCE);
  }

  public static void stampLoot(final ItemStack stack) {
    if (stack.isOf(Items.EMERALD)) {
      stamp(stack);
    }
  }

  static List<ItemStack> stacksOf(final int emeralds) {
    final List<ItemStack> stacks = new ArrayList<>();
    for (int left = emeralds; left > 0; left -= Items.EMERALD.getMaxCount()) {
      final ItemStack stack =
          new ItemStack(Items.EMERALD, Math.min(left, Items.EMERALD.getMaxCount()));
      stamp(stack);
      stacks.add(stack);
    }
    return stacks;
  }

  public static boolean isStolen(final ItemStack stack) {
    return stack.contains(VaultItems.stolen());
  }

  public static int emeraldsIn(final Collection<ItemStack> stacks) {
    return stacks.stream()
        .filter(stack -> stack.isOf(Items.EMERALD))
        .mapToInt(ItemStack::getCount)
        .sum();
  }

  public static int carriedBy(final PlayerEntity player) {
    final PlayerInventory inventory = player.getInventory();
    int stolen = 0;
    for (int slot = 0; slot < inventory.size(); slot++) {
      final ItemStack stack = inventory.getStack(slot);
      stolen += stolenIn(stack);
      for (final ItemStack held : ItemStore.contents(stack)) {
        stolen += stolenIn(held);
      }
    }
    return stolen;
  }

  private static int stolenIn(final ItemStack stack) {
    return isStolen(stack) ? stack.getCount() : 0;
  }
}
