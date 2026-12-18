package com.grahambartley.heistcraft.gunsmith.recipe;

import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public record GunsmithingDisplay(
    Identifier id,
    GunsmithingRecipe.Kind tab,
    List<Input> inputs,
    ItemStack output,
    Optional<Text> note) {

  public record Input(List<ItemStack> stacks, int x, int y) {

    public Input {
      stacks = List.copyOf(stacks);
    }
  }

  public static final int WIDTH = 120;
  public static final int HEIGHT = 66;
  public static final int SLOT = 18;
  public static final int ARROW_X = 60;
  public static final int ARROW_Y = 18;
  public static final int OUTPUT_X = 98;
  public static final int OUTPUT_Y = 18;
  public static final int MODIFIER_X = 30;
  public static final int NOTE_Y = 57;
  public static final String KEY = "heistcraft.recipe_viewer.gunsmithing.";

  public GunsmithingDisplay {
    inputs = List.copyOf(inputs);
    output = output.copy();
  }

  @Override
  public ItemStack output() {
    return output.copy();
  }

  public static GunsmithingDisplay of(final RecipeEntry<GunsmithingRecipe> entry) {
    return switch (entry.value()) {
      case AssembleRecipe assemble -> assembled(entry.id(), assemble);
      case LoadRecipe load -> loaded(entry.id(), load);
    };
  }

  public static List<GunsmithingDisplay> all(final RecipeManager recipes) {
    return makeable(recipes.listAllOfType(Gunsmithing.recipeType()));
  }

  public static List<GunsmithingDisplay> makeable(
      final List<RecipeEntry<GunsmithingRecipe>> entries) {
    return entries.stream()
        .sorted(Comparator.comparing(RecipeEntry::id))
        .map(GunsmithingDisplay::of)
        .filter(GunsmithingDisplay::canBeMade)
        .toList();
  }

  public boolean canBeMade() {
    return inputs.stream().noneMatch(input -> input.stacks().isEmpty());
  }

  static GunsmithingDisplay assembled(final Identifier id, final AssembleRecipe recipe) {
    final List<Input> inputs = new ArrayList<>();
    for (int index = 0; index < recipe.parts().size(); index++) {
      inputs.add(
          new Input(stacks(recipe.parts().get(index), 1), index % 3 * SLOT, index / 3 * SLOT));
    }
    final Optional<Text> note = recipe.returns().map(given -> Text.translatable(KEY + "returns"));
    return new GunsmithingDisplay(id, recipe.kind(), inputs, recipe.result(), note);
  }

  static GunsmithingDisplay loaded(final Identifier id, final LoadRecipe recipe) {
    final List<Input> inputs = new ArrayList<>();
    final int[][] at = {{0, 0}, {0, SLOT}, {0, 2 * SLOT}, {MODIFIER_X, SLOT}};
    final List<Optional<CountedIngredient>> slots = recipe.slots();
    for (int slot = 0; slot < slots.size(); slot++) {
      final int[] point = at[slot];
      final boolean bulletRun = recipe.converts() && slot == GunsmithingInput.BULLET;
      slots
          .get(slot)
          .ifPresent(
              want ->
                  inputs.add(
                      new Input(
                          stacks(
                              want.ingredient(),
                              bulletRun ? recipe.result().getCount() : want.count()),
                          point[0],
                          point[1])));
    }
    return new GunsmithingDisplay(id, recipe.kind(), inputs, recipe.result(), loadNote(recipe));
  }

  private static Optional<Text> loadNote(final LoadRecipe recipe) {
    if (recipe.converts()) {
      return Optional.of(Text.translatable(KEY + "converts", recipe.result().getCount()));
    }
    return recipe.mode().map(mode -> Text.translatable(KEY + "mode." + mode.asString()));
  }

  private static List<ItemStack> stacks(final Ingredient ingredient, final int count) {
    return Arrays.stream(ingredient.getMatchingStacks())
        .map(stack -> stack.copyWithCount(count))
        .toList();
  }
}
