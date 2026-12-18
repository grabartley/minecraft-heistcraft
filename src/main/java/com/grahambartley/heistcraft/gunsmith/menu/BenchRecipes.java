package com.grahambartley.heistcraft.gunsmith.menu;

import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.recipe.AssembleRecipe;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingInput;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingRecipe;
import com.grahambartley.heistcraft.gunsmith.recipe.LoadBatch;
import com.grahambartley.heistcraft.gunsmith.recipe.LoadRecipe;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.world.World;

public final class BenchRecipes {

  public record Load(RecipeEntry<GunsmithingRecipe> recipe, LoadBatch batch) {}

  private BenchRecipes() {}

  public static List<RecipeEntry<GunsmithingRecipe>> assembled(
      final World world, final GunsmithingInput grid) {
    if (grid.stacks().stream().allMatch(ItemStack::isEmpty)) {
      return List.of();
    }
    return world.getRecipeManager().getAllMatches(Gunsmithing.recipeType(), grid, world).stream()
        .filter(entry -> entry.value() instanceof AssembleRecipe)
        .sorted(Comparator.comparing(RecipeEntry::id))
        .toList();
  }

  public static Optional<Load> loaded(final World world, final GunsmithingInput slots) {
    return all(world)
        .flatMap(
            entry ->
                entry.value() instanceof LoadRecipe load
                    ? load.batch(slots).map(batch -> new Load(entry, batch)).stream()
                    : Stream.empty())
        .findFirst();
  }

  public static Optional<Integer> loadSlotFor(final World world, final ItemStack stack) {
    for (int slot = 0; slot < GunsmithingInput.LOAD_SIZE; slot++) {
      final int index = slot;
      final boolean wanted =
          all(world)
              .anyMatch(
                  entry ->
                      entry.value() instanceof LoadRecipe load
                          && load.slots()
                              .get(index)
                              .filter(want -> want.accepts(stack))
                              .isPresent());
      if (wanted) {
        return Optional.of(slot);
      }
    }
    return Optional.empty();
  }

  private static Stream<RecipeEntry<GunsmithingRecipe>> all(final World world) {
    return world.getRecipeManager().listAllOfType(Gunsmithing.recipeType()).stream()
        .sorted(Comparator.comparing(RecipeEntry::id));
  }
}
