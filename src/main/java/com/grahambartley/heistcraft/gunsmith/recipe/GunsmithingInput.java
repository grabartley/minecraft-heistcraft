package com.grahambartley.heistcraft.gunsmith.recipe;

import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.input.RecipeInput;

public record GunsmithingInput(GunsmithingRecipe.Kind kind, List<ItemStack> stacks, LoadMode mode)
    implements RecipeInput {

  public static final int GRID_SIZE = 9;
  public static final int CASING = 0;
  public static final int POWDER = 1;
  public static final int BULLET = 2;
  public static final int MODIFIER = 3;
  public static final int LOAD_SIZE = 4;

  public GunsmithingInput {
    stacks = List.copyOf(stacks);
  }

  public static GunsmithingInput assemble(final List<ItemStack> grid) {
    return new GunsmithingInput(GunsmithingRecipe.Kind.ASSEMBLE, grid, LoadMode.PISTOL);
  }

  public static GunsmithingInput load(final List<ItemStack> slots, final LoadMode mode) {
    return new GunsmithingInput(GunsmithingRecipe.Kind.LOAD, slots, mode);
  }

  @Override
  public ItemStack getStackInSlot(final int slot) {
    return slot >= 0 && slot < stacks.size() ? stacks.get(slot) : ItemStack.EMPTY;
  }

  @Override
  public int getSize() {
    return stacks.size();
  }
}
