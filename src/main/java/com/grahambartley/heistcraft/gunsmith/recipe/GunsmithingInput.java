package com.grahambartley.heistcraft.gunsmith.recipe;

import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.input.RecipeInput;

public record GunsmithingInput(List<ItemStack> grid) implements RecipeInput {

  public static final int GRID_WIDTH = 3;
  public static final int GRID_SIZE = GRID_WIDTH * GRID_WIDTH;

  public GunsmithingInput {
    grid = List.copyOf(grid);
  }

  @Override
  public ItemStack getStackInSlot(final int slot) {
    return slot >= 0 && slot < grid.size() ? grid.get(slot) : ItemStack.EMPTY;
  }

  @Override
  public int getSize() {
    return grid.size();
  }
}
