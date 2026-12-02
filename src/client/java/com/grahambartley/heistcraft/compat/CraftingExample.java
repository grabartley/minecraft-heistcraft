package com.grahambartley.heistcraft.compat;

import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public record CraftingExample(Identifier id, List<List<ItemStack>> inputs, ItemStack output) {

  public CraftingExample {
    if (id == null) {
      throw new IllegalArgumentException("A crafting example needs an id");
    }
    if (inputs == null || inputs.isEmpty() || inputs.stream().anyMatch(List::isEmpty)) {
      throw new IllegalArgumentException("The crafting example " + id + " needs every input");
    }
    if (output == null || output.isEmpty()) {
      throw new IllegalArgumentException("The crafting example " + id + " needs an output");
    }
    inputs = inputs.stream().map(List::copyOf).toList();
  }
}
