package com.grahambartley.heistcraft.lock;

import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

public class AlarmLockRecipe extends SpecialCraftingRecipe {

  public static final int SLOTS_NEEDED = 2;

  public AlarmLockRecipe(final CraftingRecipeCategory category) {
    super(category);
  }

  @Override
  public boolean matches(final CraftingRecipeInput input, final World world) {
    return lockIn(input).isPresent();
  }

  @Override
  public ItemStack craft(
      final CraftingRecipeInput input, final RegistryWrapper.WrapperLookup lookup) {
    return lockIn(input)
        .map(
            lock -> {
              final ItemStack alarmed = lock.copyWithCount(1);
              LockAlarms.fit(alarmed);
              return alarmed;
            })
        .orElse(ItemStack.EMPTY);
  }

  @Override
  public boolean fits(final int width, final int height) {
    return width * height >= SLOTS_NEEDED;
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return LockRecipes.alarmLock();
  }

  private static Optional<ItemStack> lockIn(final CraftingRecipeInput input) {
    ItemStack lock = ItemStack.EMPTY;
    int tumblers = 0;
    for (final ItemStack stack : input.getStacks()) {
      if (stack.isEmpty()) {
        continue;
      }
      if (stack.getItem() instanceof AlarmTumblerItem) {
        tumblers++;
      } else if (stack.getItem() instanceof LockItem && lock.isEmpty()) {
        lock = stack;
      } else {
        return Optional.empty();
      }
    }
    return tumblers == 1 && !lock.isEmpty() && !LockAlarms.isFitted(lock)
        ? Optional.of(lock)
        : Optional.empty();
  }
}
