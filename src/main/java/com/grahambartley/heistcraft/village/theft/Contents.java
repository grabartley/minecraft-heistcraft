package com.grahambartley.heistcraft.village.theft;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

record Contents<T>(Map<T, Integer> counts) {

  static Contents<ItemVariant> of(final Inventory inventory) {
    final Map<ItemVariant, Integer> counts = new HashMap<>();
    for (int slot = 0; slot < inventory.size(); slot++) {
      final ItemStack stack = inventory.getStack(slot);
      if (!stack.isEmpty()) {
        counts.merge(ItemVariant.of(stack), stack.getCount(), Integer::sum);
      }
    }
    return new Contents<>(counts);
  }

  boolean lostAnythingBy(final Contents<T> later) {
    return counts.entrySet().stream()
        .anyMatch(kept -> later.counts.getOrDefault(kept.getKey(), 0) < kept.getValue());
  }
}
