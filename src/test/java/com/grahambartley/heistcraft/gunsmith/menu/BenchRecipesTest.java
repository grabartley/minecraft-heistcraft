package com.grahambartley.heistcraft.gunsmith.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.recipe.AssembleRecipe;
import com.grahambartley.heistcraft.gunsmith.recipe.CountedIngredient;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingInput;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingRecipe;
import com.grahambartley.heistcraft.gunsmith.recipe.LoadMode;
import com.grahambartley.heistcraft.gunsmith.recipe.LoadRecipe;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BenchRecipesTest {

  @BeforeAll
  static void register() {
    Gunsmithing.register();
  }

  private static RecipeEntry<GunsmithingRecipe> entry(
      final String path, final GunsmithingRecipe recipe) {
    return new RecipeEntry<>(Identifier.of("heistcraft", path), recipe);
  }

  private static RecipeEntry<GunsmithingRecipe> assemble(final String path, final Item result) {
    return entry(
        path,
        new AssembleRecipe(
            List.of(Ingredient.ofItems(Items.IRON_INGOT)),
            Optional.empty(),
            new ItemStack(result)));
  }

  private static Optional<CountedIngredient> want(final Item item) {
    return Optional.of(new CountedIngredient(Ingredient.ofItems(item), 1));
  }

  private static RecipeEntry<GunsmithingRecipe> pistol(final String path, final Item result) {
    return entry(
        path,
        new LoadRecipe(
            Optional.of(LoadMode.PISTOL),
            want(Items.COPPER_INGOT),
            want(Items.GUNPOWDER),
            want(Items.IRON_NUGGET),
            Optional.empty(),
            false,
            new ItemStack(result, 12)));
  }

  private static RecipeEntry<GunsmithingRecipe> subsonic(final String path) {
    return entry(
        path,
        new LoadRecipe(
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            want(Items.ARROW),
            want(Items.WHITE_WOOL),
            true,
            new ItemStack(Items.SPECTRAL_ARROW, 24)));
  }

  private static World world(
      final List<RecipeEntry<GunsmithingRecipe>> all,
      final GunsmithingInput input,
      final List<RecipeEntry<GunsmithingRecipe>> matches) {
    final World world = mock(World.class);
    final RecipeManager recipes = mock(RecipeManager.class);
    when(world.getRecipeManager()).thenReturn(recipes);
    when(recipes.listAllOfType(Gunsmithing.recipeType())).thenReturn(all);
    when(recipes.getAllMatches(Gunsmithing.recipeType(), input, world)).thenReturn(matches);
    return world;
  }

  private static GunsmithingInput grid(final Item item) {
    final List<ItemStack> cells = new ArrayList<>(Collections.nCopies(9, ItemStack.EMPTY));
    cells.set(0, new ItemStack(item));
    return GunsmithingInput.assemble(cells);
  }

  private static GunsmithingInput pistolSlots(final int copper) {
    return GunsmithingInput.load(
        List.of(
            copper == 0 ? ItemStack.EMPTY : new ItemStack(Items.COPPER_INGOT, copper),
            new ItemStack(Items.GUNPOWDER, 4),
            new ItemStack(Items.IRON_NUGGET, 8),
            ItemStack.EMPTY),
        LoadMode.PISTOL);
  }

  @Test
  @DisplayName("an empty grid matches nothing and never asks the recipe manager")
  void emptyGridMatchesNothing() {
    final World world = mock(World.class);
    assertTrue(
        BenchRecipes.assembled(
                world, GunsmithingInput.assemble(Collections.nCopies(9, ItemStack.EMPTY)))
            .isEmpty());
    verifyNoInteractions(world);
  }

  @Test
  @DisplayName("assembling keeps only assemble recipes, ordered by id")
  void assembledKeepsAssembleRecipesInIdOrder() {
    final GunsmithingInput input = grid(Items.IRON_INGOT);
    final RecipeEntry<GunsmithingRecipe> second = assemble("b_frame", Items.STICK);
    final RecipeEntry<GunsmithingRecipe> first = assemble("a_frame", Items.PAPER);
    final World world =
        world(List.of(), input, List.of(second, pistol("a_rounds", Items.ARROW), first));
    assertEquals(List.of(first, second), BenchRecipes.assembled(world, input));
  }

  @Test
  @DisplayName("loading picks the first load recipe by id that makes a batch")
  void loadedPicksTheFirstMatchingLoadById() {
    final RecipeEntry<GunsmithingRecipe> later = pistol("z_rounds", Items.ARROW);
    final RecipeEntry<GunsmithingRecipe> earlier = pistol("m_rounds", Items.TIPPED_ARROW);
    final World world =
        world(
            List.of(later, assemble("a_frame", Items.STICK), subsonic("a_subsonic"), earlier),
            null,
            List.of());
    final BenchRecipes.Load load = BenchRecipes.loaded(world, pistolSlots(1)).orElseThrow();
    assertEquals(earlier, load.recipe());
    assertEquals(Items.TIPPED_ARROW, load.batch().output().getItem());
    assertEquals(List.of(1, 1, 1, 0), load.batch().taken());
  }

  @Test
  @DisplayName("loading finds nothing when no load recipe makes a batch")
  void loadedIsEmptyWithoutABatch() {
    final World world = world(List.of(pistol("rounds", Items.ARROW)), null, List.of());
    assertTrue(BenchRecipes.loaded(world, pistolSlots(0)).isEmpty());
  }

  @ParameterizedTest
  @CsvSource({
    "copper_ingot, 0",
    "gunpowder, 1",
    "iron_nugget, 2",
    "arrow, 2",
    "white_wool, 3",
    "dirt, -1"
  })
  @DisplayName("a stack goes to the first load slot any load recipe wants it in")
  void loadSlotForAStack(final String item, final int slot) {
    final World world =
        world(List.of(pistol("rounds", Items.ARROW), subsonic("subsonic")), null, List.of());
    assertEquals(
        slot,
        BenchRecipes.loadSlotFor(
                world, new ItemStack(Registries.ITEM.get(Identifier.ofVanilla(item))))
            .orElse(-1));
  }
}
