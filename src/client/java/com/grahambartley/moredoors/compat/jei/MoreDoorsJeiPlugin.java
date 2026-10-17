package com.grahambartley.moredoors.compat.jei;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.compat.CraftingExample;
import com.grahambartley.moredoors.compat.DoorDyeingExamples;
import com.grahambartley.moredoors.compat.ExampleStacks;
import com.grahambartley.moredoors.compat.MinecraftExampleStacks;
import com.grahambartley.moredoors.compat.RecipeViewerInfo;
import com.grahambartley.moredoors.lock.KeyCopyingRecipe;
import com.grahambartley.moredoors.registry.ModDoors;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.item.DyeItem;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.ShapelessRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;

@JeiPlugin
public final class MoreDoorsJeiPlugin implements IModPlugin {

  private static final Identifier PLUGIN_ID = Identifier.of(MoreDoors.MOD_ID, "jei_plugin");
  private static final String NO_GROUP = "";

  private final Supplier<List<RegisteredDoor>> doors;
  private final Function<DyeColor, DyeItem> dyes;
  private final ExampleStacks stacks;

  public MoreDoorsJeiPlugin() {
    this(ModDoors::doors, DyeItem::byColor, new MinecraftExampleStacks());
  }

  MoreDoorsJeiPlugin(
      final Supplier<List<RegisteredDoor>> doors,
      final Function<DyeColor, DyeItem> dyes,
      final ExampleStacks stacks) {
    this.doors = doors;
    this.dyes = dyes;
    this.stacks = stacks;
  }

  @Override
  public Identifier getPluginUid() {
    return PLUGIN_ID;
  }

  @Override
  public void registerVanillaCategoryExtensions(
      final IVanillaCategoryExtensionRegistration registration) {
    registration
        .getCraftingCategory()
        .addExtension(KeyCopyingRecipe.class, new KeyCopyingJeiExtension(stacks));
  }

  @Override
  public void registerRecipes(final IRecipeRegistration registration) {
    for (final RecipeViewerInfo info : RecipeViewerInfo.forDoors(doors.get())) {
      registration.addIngredientInfo(info.item(), info.lines().toArray(Text[]::new));
    }
    final List<RecipeEntry<CraftingRecipe>> dyeing =
        DoorDyeingExamples.forDoors(doors.get(), dyes, stacks).stream()
            .map(MoreDoorsJeiPlugin::shapeless)
            .toList();
    if (!dyeing.isEmpty()) {
      registration.addRecipes(RecipeTypes.CRAFTING, dyeing);
    }
  }

  private static RecipeEntry<CraftingRecipe> shapeless(final CraftingExample example) {
    final DefaultedList<Ingredient> ingredients =
        DefaultedList.copyOf(
            Ingredient.EMPTY,
            example.inputs().stream()
                .map(stacks -> Ingredient.ofStacks(stacks.stream()))
                .toArray(Ingredient[]::new));
    return new RecipeEntry<>(
        example.id(),
        new ShapelessRecipe(NO_GROUP, CraftingRecipeCategory.MISC, example.output(), ingredients));
  }
}
