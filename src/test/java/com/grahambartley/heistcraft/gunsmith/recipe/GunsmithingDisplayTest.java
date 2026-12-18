package com.grahambartley.heistcraft.gunsmith.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunsmithingDisplayTest {

  private static final Identifier ID = Identifier.of("heistcraft", "gunsmithing/test");

  private static Optional<CountedIngredient> want(final Item item, final int count) {
    return Optional.of(new CountedIngredient(Ingredient.ofItems(item), count));
  }

  private static String key(final GunsmithingDisplay display) {
    return ((TranslatableTextContent) display.note().orElseThrow().getContent()).getKey();
  }

  @Test
  @DisplayName("assemble parts fill a 3 by 3 grid left to right, top to bottom, one each")
  void assembleGrid() {
    final List<Ingredient> parts =
        List.of(
            Ingredient.ofItems(Items.IRON_INGOT),
            Ingredient.ofItems(Items.STICK),
            Ingredient.ofItems(Items.LEATHER),
            Ingredient.ofItems(Items.REDSTONE));
    final GunsmithingDisplay display =
        GunsmithingDisplay.assembled(
            ID, new AssembleRecipe(parts, Optional.empty(), new ItemStack(Items.CROSSBOW)));
    assertEquals(GunsmithingRecipe.Kind.ASSEMBLE, display.tab());
    assertEquals(4, display.inputs().size());
    assertEquals(0, display.inputs().get(0).x());
    assertEquals(36, display.inputs().get(2).x());
    assertEquals(0, display.inputs().get(3).x());
    assertEquals(18, display.inputs().get(3).y());
    assertEquals(Items.REDSTONE, display.inputs().get(3).stacks().get(0).getItem());
    assertEquals(1, display.inputs().get(0).stacks().get(0).getCount());
    assertEquals(Items.CROSSBOW, display.output().getItem());
    assertTrue(display.note().isEmpty());
  }

  @Test
  @DisplayName("a recipe that gives the gun back says so")
  void returnsNote() {
    final GunsmithingDisplay display =
        GunsmithingDisplay.assembled(
            ID,
            new AssembleRecipe(
                List.of(Ingredient.ofItems(Items.CROSSBOW), Ingredient.ofItems(Items.IRON_INGOT)),
                Optional.of(Ingredient.ofItems(Items.CROSSBOW)),
                new ItemStack(Items.ARROW)));
    assertEquals(GunsmithingDisplay.KEY + "returns", key(display));
  }

  @Test
  @DisplayName(
      "load inputs sit in the casing, powder, bullet column with counts, and note the mode")
  void loadLayout() {
    final LoadRecipe recipe =
        new LoadRecipe(
            Optional.of(LoadMode.RIFLE),
            want(Items.COPPER_INGOT, 1),
            want(Items.GUNPOWDER, 1),
            want(Items.IRON_NUGGET, 2),
            Optional.empty(),
            false,
            new ItemStack(Items.ARROW, 6));
    final GunsmithingDisplay display = GunsmithingDisplay.loaded(ID, recipe);
    assertEquals(3, display.inputs().size());
    assertEquals(
        List.of(0, 18, 36), display.inputs().stream().map(GunsmithingDisplay.Input::y).toList());
    assertEquals(2, display.inputs().get(2).stacks().get(0).getCount());
    assertEquals(6, display.output().getCount());
    assertEquals(GunsmithingDisplay.KEY + "mode.rifle", key(display));
  }

  @Test
  @DisplayName(
      "a conversion shows a full batch of rounds beside the modifier and says how it counts")
  void conversion() {
    final LoadRecipe recipe =
        new LoadRecipe(
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            want(Items.ARROW, 1),
            want(Items.SLIME_BALL, 1),
            true,
            new ItemStack(Items.SPECTRAL_ARROW, 24));
    final GunsmithingDisplay display = GunsmithingDisplay.loaded(ID, recipe);
    assertEquals(2, display.inputs().size());
    final GunsmithingDisplay.Input bullet = display.inputs().get(0);
    final GunsmithingDisplay.Input modifier = display.inputs().get(1);
    assertEquals(24, bullet.stacks().get(0).getCount());
    assertEquals(36, bullet.y());
    assertEquals(GunsmithingDisplay.MODIFIER_X, modifier.x());
    assertEquals(1, modifier.stacks().get(0).getCount());
    assertEquals(GunsmithingDisplay.KEY + "converts", key(display));
  }

  @Test
  @DisplayName("a load recipe with no mode and no conversion has no note")
  void noLoadNote() {
    final LoadRecipe recipe =
        new LoadRecipe(
            Optional.empty(),
            want(Items.PAPER, 1),
            want(Items.GUNPOWDER, 1),
            want(Items.IRON_NUGGET, 4),
            Optional.empty(),
            false,
            new ItemStack(Items.ARROW, 6));
    assertTrue(GunsmithingDisplay.loaded(ID, recipe).note().isEmpty());
  }

  @Test
  @DisplayName("recipes are listed by id, and any with an ingredient nothing matches are left out")
  void makeable() {
    final TagKey<Item> nothing = TagKey.of(RegistryKeys.ITEM, Identifier.of("c", "nuggets/silver"));
    final RecipeEntry<GunsmithingRecipe> silver =
        new RecipeEntry<>(
            Identifier.of("heistcraft", "gunsmithing/a_silver"),
            new LoadRecipe(
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                want(Items.ARROW, 1),
                Optional.of(new CountedIngredient(Ingredient.fromTag(nothing), 1)),
                true,
                new ItemStack(Items.SPECTRAL_ARROW, 24)));
    final RecipeEntry<GunsmithingRecipe> second =
        new RecipeEntry<>(
            Identifier.of("heistcraft", "gunsmithing/c"),
            new AssembleRecipe(
                List.of(Ingredient.ofItems(Items.STICK)),
                Optional.empty(),
                new ItemStack(Items.TORCH)));
    final RecipeEntry<GunsmithingRecipe> first =
        new RecipeEntry<>(
            Identifier.of("heistcraft", "gunsmithing/b"),
            new AssembleRecipe(
                List.of(Ingredient.ofItems(Items.COAL)),
                Optional.empty(),
                new ItemStack(Items.TORCH)));
    final List<GunsmithingDisplay> shown =
        GunsmithingDisplay.makeable(List.of(second, silver, first));
    assertEquals(
        List.of(first.id(), second.id()), shown.stream().map(GunsmithingDisplay::id).toList());
    assertFalse(GunsmithingDisplay.of(silver).canBeMade());
    assertTrue(GunsmithingDisplay.of(first).canBeMade());
  }

  @Test
  @DisplayName("the output and inputs cannot be changed from outside")
  void defensiveCopies() {
    final ItemStack output = new ItemStack(Items.ARROW, 6);
    final GunsmithingDisplay display =
        new GunsmithingDisplay(
            ID, GunsmithingRecipe.Kind.LOAD, List.of(), output, Optional.empty());
    output.setCount(1);
    display.output().setCount(2);
    assertEquals(6, display.output().getCount());
  }
}
