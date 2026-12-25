package com.grahambartley.heistcraft.gunsmith.recipe;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunsmithingDisplayTest {

  private static final Identifier ID = Identifier.of("heistcraft", "gunsmithing/test");
  private static final int WIDEST_LETTER = 6;
  private static final int WIDEST_IDEOGRAPH = 9;

  private static GunsmithingRecipe recipe(final ItemStack result, final Item... ingredients) {
    return new GunsmithingRecipe(
        Stream.of(ingredients).map(Ingredient::ofItems).toList(), Optional.empty(), result);
  }

  private static GunsmithingRecipe conversion(
      final Ingredient modifier, final Optional<Integer> count) {
    return new GunsmithingRecipe(
        List.of(modifier),
        Optional.of(new RoundsUsed(Ingredient.ofItems(Items.ARROW), count)),
        new ItemStack(Items.SPECTRAL_ARROW, 24));
  }

  private static GunsmithingDisplay display(final GunsmithingRecipe recipe) {
    return GunsmithingDisplay.of(new RecipeEntry<>(ID, recipe));
  }

  private static String key(final GunsmithingDisplay display) {
    return ((TranslatableTextContent) display.note().orElseThrow().getContent()).getKey();
  }

  @Test
  @DisplayName("ingredients fill a 3 by 3 grid left to right, top to bottom, one each")
  void grid() {
    final GunsmithingDisplay display =
        display(
            recipe(
                new ItemStack(Items.CROSSBOW),
                Items.IRON_INGOT,
                Items.STICK,
                Items.LEATHER,
                Items.REDSTONE));
    assertEquals(
        List.of(0, 18, 36, 0), display.inputs().stream().map(GunsmithingDisplay.Input::x).toList());
    assertEquals(
        List.of(0, 0, 0, 18), display.inputs().stream().map(GunsmithingDisplay.Input::y).toList());
    assertEquals(Items.REDSTONE, display.inputs().get(3).stacks().getFirst().getItem());
    assertTrue(
        display.inputs().stream().allMatch(input -> input.stacks().getFirst().getCount() == 1));
    assertEquals(Items.CROSSBOW, display.output().getItem());
    assertTrue(display.note().isEmpty());
  }

  @Test
  @DisplayName(
      "a conversion shows a full batch of rounds, then the modifier, and says how it counts")
  void conversion() {
    final GunsmithingDisplay display =
        display(conversion(Ingredient.ofItems(Items.SLIME_BALL), Optional.empty()));
    assertEquals(2, display.inputs().size());
    final ItemStack rounds = display.inputs().get(0).stacks().getFirst();
    final ItemStack modifier = display.inputs().get(1).stacks().getFirst();
    assertEquals(Items.ARROW, rounds.getItem());
    assertEquals(24, rounds.getCount());
    assertEquals(Items.SLIME_BALL, modifier.getItem());
    assertEquals(1, modifier.getCount());
    assertEquals(GunsmithingDisplay.UP_TO_KEY, key(display));
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"de_de", "en_us", "es_es", "fr_fr", "pt_br", "ru_ru", "zh_cn"})
  @DisplayName("the note under a conversion fits on one line of the panel in every language")
  void noteFits(final String language) throws IOException {
    final String note =
        JsonParser.parseString(
                Files.readString(
                    Path.of("src/main/resources/assets/heistcraft/lang", language + ".json")))
            .getAsJsonObject()
            .get(GunsmithingDisplay.UP_TO_KEY)
            .getAsString()
            .formatted(24);
    final int widest =
        note.codePoints()
            .map(letter -> Character.isIdeographic(letter) ? WIDEST_IDEOGRAPH : WIDEST_LETTER)
            .sum();
    assertTrue(widest <= GunsmithingDisplay.WIDTH, note + " can be " + widest + " wide");
  }

  @Test
  @DisplayName("a fixed batch shows its own count of rounds and needs no note")
  void fixedBatch() {
    final GunsmithingDisplay display =
        display(conversion(Ingredient.ofItems(Items.SLIME_BALL), Optional.of(4)));
    assertEquals(4, display.inputs().getFirst().stacks().getFirst().getCount());
    assertTrue(display.note().isEmpty());
  }

  @Test
  @DisplayName("recipes are listed by id, and any with an ingredient nothing matches are left out")
  void makeable() {
    final TagKey<Item> nothing = TagKey.of(RegistryKeys.ITEM, Identifier.of("c", "nuggets/silver"));
    final RecipeEntry<GunsmithingRecipe> silver =
        new RecipeEntry<>(
            Identifier.of("heistcraft", "gunsmithing/a_silver"),
            conversion(Ingredient.fromTag(nothing), Optional.empty()));
    final RecipeEntry<GunsmithingRecipe> second =
        new RecipeEntry<>(
            Identifier.of("heistcraft", "gunsmithing/c"),
            recipe(new ItemStack(Items.TORCH), Items.STICK));
    final RecipeEntry<GunsmithingRecipe> first =
        new RecipeEntry<>(
            Identifier.of("heistcraft", "gunsmithing/b"),
            recipe(new ItemStack(Items.TORCH), Items.COAL));
    final List<GunsmithingDisplay> shown =
        GunsmithingDisplay.makeable(List.of(second, silver, first), GunConfig.DEFAULT);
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
        new GunsmithingDisplay(ID, List.of(), output, Optional.empty());
    output.setCount(1);
    display.output().setCount(2);
    assertEquals(6, display.output().getCount());
  }

  @ParameterizedTest(name = "guns enabled {0}")
  @ValueSource(booleans = {true, false})
  @DisplayName("with guns off only recipes that make something else are shown")
  void gunsOff(final boolean enabled) {
    final RecipeEntry<GunsmithingRecipe> torch =
        new RecipeEntry<>(
            Identifier.of("heistcraft", "gunsmithing/a"),
            recipe(new ItemStack(Items.TORCH), Items.STICK));
    Gunsmithing.register();
    final RecipeEntry<GunsmithingRecipe> pistol =
        new RecipeEntry<>(
            Identifier.of("heistcraft", "gunsmithing/b"),
            recipe(new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL)), Items.STICK));
    assertEquals(
        enabled ? List.of(torch.id(), pistol.id()) : List.of(torch.id()),
        GunsmithingDisplay.makeable(
                List.of(torch, pistol), with(GunConfig.GUNS_ENABLED, enabled).guns())
            .stream()
            .map(GunsmithingDisplay::id)
            .toList());
  }
}
