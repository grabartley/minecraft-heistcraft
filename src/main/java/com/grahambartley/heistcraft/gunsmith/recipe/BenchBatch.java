package com.grahambartley.heistcraft.gunsmith.recipe;

import java.util.List;
import net.minecraft.item.ItemStack;

public record BenchBatch(List<Integer> taken, ItemStack output) {

  public BenchBatch {
    taken = List.copyOf(taken);
    output = output.copy();
  }

  @Override
  public ItemStack output() {
    return output.copy();
  }
}
