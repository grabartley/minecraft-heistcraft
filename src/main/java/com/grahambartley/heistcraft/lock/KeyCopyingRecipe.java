package com.grahambartley.heistcraft.lock;

import java.util.Optional;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

public class KeyCopyingRecipe implements CraftingRecipe {

  public static final int SLOTS_NEEDED = 2;

  private final CraftingRecipeCategory category;
  private final Ingredient metal;
  private final KeyItem result;

  public KeyCopyingRecipe(
      final CraftingRecipeCategory category, final Ingredient metal, final KeyItem result) {
    if (category == null || metal == null || result == null) {
      throw new IllegalArgumentException("Key copying needs a category, a metal, and a key to cut");
    }
    this.category = category;
    this.metal = metal;
    this.result = result;
  }

  public Ingredient metal() {
    return metal;
  }

  public KeyItem result() {
    return result;
  }

  @Override
  public CraftingRecipeCategory getCategory() {
    return category;
  }

  @Override
  public boolean matches(final CraftingRecipeInput input, final World world) {
    return original(input).isPresent();
  }

  @Override
  public ItemStack craft(
      final CraftingRecipeInput input, final RegistryWrapper.WrapperLookup lookup) {
    return original(input)
        .flatMap(LockIdentity::of)
        .map(id -> MatchingKey.cut(result.metal(), id))
        .orElse(ItemStack.EMPTY);
  }

  @Override
  public DefaultedList<ItemStack> getRemainder(final CraftingRecipeInput input) {
    final DefaultedList<ItemStack> remainder =
        DefaultedList.ofSize(input.getSize(), ItemStack.EMPTY);
    for (int slot = 0; slot < input.getSize(); slot++) {
      final ItemStack stack = input.getStackInSlot(slot);
      if (KeyringContents.isKey(stack)) {
        remainder.set(slot, stack.copyWithCount(1));
      }
    }
    return remainder;
  }

  @Override
  public DefaultedList<Ingredient> getIngredients() {
    final DefaultedList<Ingredient> ingredients =
        DefaultedList.ofSize(SLOTS_NEEDED, Ingredient.EMPTY);
    ingredients.set(0, Ingredient.ofItems(LockItems.keys().toArray(Item[]::new)));
    ingredients.set(1, metal);
    return ingredients;
  }

  @Override
  public boolean fits(final int width, final int height) {
    return width * height >= SLOTS_NEEDED;
  }

  @Override
  public ItemStack getResult(final RegistryWrapper.WrapperLookup lookup) {
    return new ItemStack(result);
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return LockRecipes.keyCopying();
  }

  public static boolean isCopyable(final ItemStack stack) {
    return stack.getItem() instanceof KeyItem key
        && key.canBeCopied()
        && LockIdentity.of(stack).isPresent();
  }

  private Optional<ItemStack> original(final CraftingRecipeInput input) {
    ItemStack key = ItemStack.EMPTY;
    ItemStack bar = ItemStack.EMPTY;
    for (final ItemStack stack : input.getStacks()) {
      if (stack.isEmpty()) {
        continue;
      }
      if (key.isEmpty() && isCopyable(stack)) {
        key = stack;
      } else if (bar.isEmpty() && metal.test(stack)) {
        bar = stack;
      } else {
        return Optional.empty();
      }
    }
    return key.isEmpty() || bar.isEmpty() ? Optional.empty() : Optional.of(key);
  }
}
