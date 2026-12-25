package com.grahambartley.heistcraft.gunsmith.menu;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.gunsmith.GunSettings;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingInput;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingRecipe;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BenchRecipesTest {

  @BeforeAll
  static void register() {
    Gunsmithing.register();
  }

  @AfterEach
  void forgetTheClient() {
    GunSettings.useClientSettings(() -> GunConfig.DEFAULT);
  }

  private static RecipeEntry<GunsmithingRecipe> entry(final String path) {
    return entry(path, Items.STICK);
  }

  private static RecipeEntry<GunsmithingRecipe> entry(final String path, final Item made) {
    return new RecipeEntry<>(
        Identifier.of("heistcraft", path),
        new GunsmithingRecipe(
            List.of(Ingredient.ofItems(Items.IRON_INGOT)), Optional.empty(), new ItemStack(made)));
  }

  @Test
  @DisplayName("an empty grid matches nothing and never asks the recipe manager")
  void emptyGridMatchesNothing() {
    final World world = mock(World.class);
    assertTrue(
        BenchRecipes.matching(world, new GunsmithingInput(Collections.nCopies(9, ItemStack.EMPTY)))
            .isEmpty());
    verifyNoInteractions(world);
  }

  @Test
  @DisplayName("matches are listed by recipe id, so every player sees the same order")
  void matchesAreOrderedById() {
    final GunsmithingInput input = new GunsmithingInput(List.of(new ItemStack(Items.IRON_INGOT)));
    final RecipeEntry<GunsmithingRecipe> second = entry("b_frame");
    final RecipeEntry<GunsmithingRecipe> first = entry("a_frame");
    final World world = mock(World.class);
    final RecipeManager recipes = mock(RecipeManager.class);
    when(world.getRecipeManager()).thenReturn(recipes);
    when(recipes.getAllMatches(Gunsmithing.recipeType(), input, world))
        .thenReturn(List.of(second, first));
    assertEquals(List.of(first, second), BenchRecipes.matching(world, input));
  }

  @ParameterizedTest(name = "guns enabled {0}")
  @ValueSource(booleans = {true, false})
  @DisplayName("with guns off the bench offers no recipe that makes a gun, round or mod")
  void gunsOff(final boolean enabled) {
    GunSettings.useClientSettings(() -> with(GunConfig.GUNS_ENABLED, enabled).guns());
    final GunsmithingInput input = new GunsmithingInput(List.of(new ItemStack(Items.IRON_INGOT)));
    final RecipeEntry<GunsmithingRecipe> round = entry("round", Gunsmithing.round(Round.PISTOL));
    final World world = mock(World.class);
    final RecipeManager recipes = mock(RecipeManager.class);
    when(world.isClient()).thenReturn(true);
    when(world.getRecipeManager()).thenReturn(recipes);
    when(recipes.getAllMatches(Gunsmithing.recipeType(), input, world)).thenReturn(List.of(round));
    assertEquals(enabled ? List.of(round) : List.of(), BenchRecipes.matching(world, input));
  }

  private static List<RecipeEntry<GunsmithingRecipe>> entries(final String paths) {
    return paths == null
        ? List.of()
        : Stream.of(paths.split(" ")).map(BenchRecipesTest::entry).toList();
  }

  @ParameterizedTest(name = "{1} of [{0}] becomes {3} of [{2}]")
  @CsvSource({
    "pistol rifle, 1, pistol rifle, 1",
    "pistol rifle, 1, armour pistol rifle, 2",
    "pistol rifle, 1, pistol, 0",
    "pistol rifle, 1, , 0",
    ", 0, pistol rifle, 0",
    "pistol, -1, pistol rifle, 0",
    "pistol, 5, pistol rifle, 0"
  })
  @DisplayName("the picked recipe stays picked while the grid still matches it, else the first is")
  void keepsThePick(final String before, final int picked, final String after, final int expected) {
    assertEquals(expected, BenchRecipes.keepPick(entries(before), picked, entries(after)));
  }
}
