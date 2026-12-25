package com.grahambartley.heistcraft.gunsmith.recipe;

import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.gunsmith.GunSettings;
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
    Identifier id, List<Input> inputs, ItemStack output, Optional<Text> note) {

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
  public static final int NOTE_Y = 57;
  public static final String UP_TO_KEY = "heistcraft.recipe_viewer.gunsmithing.up_to";

  public GunsmithingDisplay {
    inputs = List.copyOf(inputs);
    output = output.copy();
  }

  @Override
  public ItemStack output() {
    return output.copy();
  }

  public static GunsmithingDisplay of(final RecipeEntry<GunsmithingRecipe> entry) {
    final GunsmithingRecipe recipe = entry.value();
    final int most = recipe.result().getCount();
    final List<List<ItemStack>> cells = new ArrayList<>();
    recipe
        .rounds()
        .ifPresent(rounds -> cells.add(stacks(rounds.ingredient(), rounds.count().orElse(most))));
    recipe.ingredients().forEach(ingredient -> cells.add(stacks(ingredient, 1)));
    final List<Input> inputs = new ArrayList<>();
    for (int index = 0; index < cells.size(); index++) {
      inputs.add(
          new Input(
              cells.get(index),
              index % GunsmithingInput.GRID_WIDTH * SLOT,
              index / GunsmithingInput.GRID_WIDTH * SLOT));
    }
    return new GunsmithingDisplay(
        entry.id(),
        inputs,
        recipe.result(),
        recipe
            .rounds()
            .filter(rounds -> rounds.count().isEmpty())
            .map(rounds -> Text.translatable(UP_TO_KEY, most)));
  }

  public static List<GunsmithingDisplay> all(final RecipeManager recipes, final GunConfig guns) {
    return makeable(recipes.listAllOfType(Gunsmithing.recipeType()), guns);
  }

  public static List<GunsmithingDisplay> makeable(
      final List<RecipeEntry<GunsmithingRecipe>> entries, final GunConfig guns) {
    return entries.stream()
        .filter(entry -> GunSettings.canBeMade(entry.value().result(), guns))
        .sorted(Comparator.comparing(RecipeEntry::id))
        .map(GunsmithingDisplay::of)
        .filter(GunsmithingDisplay::canBeMade)
        .toList();
  }

  public boolean canBeMade() {
    return inputs.stream().noneMatch(input -> input.stacks().isEmpty());
  }

  private static List<ItemStack> stacks(final Ingredient ingredient, final int count) {
    return Arrays.stream(ingredient.getMatchingStacks())
        .map(stack -> stack.copyWithCount(count))
        .toList();
  }
}
