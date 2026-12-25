package com.grahambartley.heistcraft.gunsmith.menu;

import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.gunsmith.GunSettings;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingInput;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingRecipe;
import com.grahambartley.shared.guns.api.FittedMods;
import java.util.Comparator;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.world.World;

public final class BenchRecipes {

  private BenchRecipes() {}

  public static List<RecipeEntry<GunsmithingRecipe>> matching(
      final World world, final GunsmithingInput input) {
    if (input.grid().stream().allMatch(ItemStack::isEmpty)
        || input.grid().stream().anyMatch(stack -> !FittedMods.list(stack).isEmpty())) {
      return List.of();
    }
    final GunConfig guns = GunSettings.in(world);
    return world.getRecipeManager().getAllMatches(Gunsmithing.recipeType(), input, world).stream()
        .filter(entry -> GunSettings.canBeMade(entry.value().result(), guns))
        .sorted(Comparator.comparing(RecipeEntry::id))
        .toList();
  }

  public static int keepPick(
      final List<RecipeEntry<GunsmithingRecipe>> before,
      final int picked,
      final List<RecipeEntry<GunsmithingRecipe>> after) {
    if (picked < 0 || picked >= before.size()) {
      return 0;
    }
    final List<?> ids = after.stream().map(RecipeEntry::id).toList();
    return Math.max(0, ids.indexOf(before.get(picked).id()));
  }
}
