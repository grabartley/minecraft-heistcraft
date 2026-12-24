package com.grahambartley.heistcraft.village.theft;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

record Contents<T>(Map<T, Integer> counts) {

  static Contents<ItemVariant> of(final List<? extends Inventory> inventories) {
    final Map<ItemVariant, Integer> counts = new HashMap<>();
    for (final Inventory inventory : inventories) {
      for (int slot = 0; slot < inventory.size(); slot++) {
        count(inventory.getStack(slot), counts);
      }
    }
    return new Contents<>(counts);
  }

  static Contents<ItemVariant> of(final ItemStack stack) {
    final Map<ItemVariant, Integer> counts = new HashMap<>();
    count(stack, counts);
    return new Contents<>(counts);
  }

  static <T> Contents<T> none() {
    return new Contents<>(Map.of());
  }

  int of(final T item) {
    return counts.getOrDefault(item, 0);
  }

  private static void count(final ItemStack stack, final Map<ItemVariant, Integer> counts) {
    if (!stack.isEmpty()) {
      counts.merge(ItemVariant.of(stack), stack.getCount(), Integer::sum);
    }
  }
}
