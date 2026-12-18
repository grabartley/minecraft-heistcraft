package com.grahambartley.heistcraft.gunsmith.recipe;

import java.util.List;
import net.minecraft.item.ItemStack;

public record LoadBatch(List<Integer> taken, ItemStack output) {

  public LoadBatch {
    taken = List.copyOf(taken);
    output = output.copy();
  }

  @Override
  public ItemStack output() {
    return output.copy();
  }
}
