package com.grahambartley.heistcraft.gunsmith.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.explosive.Explosives;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.stealth.StealthWeapons;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.minecraft.component.ComponentChanges;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunsmithingRecipeTest {

  private static final Path RECIPES =
      Path.of("src/main/resources/data/heistcraft/recipe/gunsmithing");
  private static final Map<String, GunsmithingRecipe> SHIPPED = new HashMap<>();

  @BeforeAll
  static void load() throws IOException {
    Gunsmithing.register();
    Explosives.register();
    StealthWeapons.register();
    try (Stream<Path> files = Files.list(RECIPES)) {
      for (final Path file : files.toList()) {
        final JsonElement json =
            JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
        assertEquals(
            "heistcraft:gunsmithing", json.getAsJsonObject().get("type").getAsString(), file + "");
        json.getAsJsonObject().remove("type");
        SHIPPED.put(
            file.getFileName().toString().replace(".json", ""),
            GunsmithingRecipe.CODEC
                .codec()
                .parse(JsonOps.INSTANCE, json)
                .getOrThrow(message -> new AssertionError(file + ": " + message)));
      }
    }
  }

  private static List<String> matching(final Ingredient ingredient) {
    return Stream.of(ingredient.getMatchingStacks())
        .map(stack -> Registries.ITEM.getId(stack.getItem()) + "x" + stack.getCount())
        .toList();
  }

  @Test
  @DisplayName("every shipped recipe survives the trip to the client unchanged")
  void packetRoundTrip() {
    final RegistryByteBuf buf =
        new RegistryByteBuf(Unpooled.buffer(), DynamicRegistryManager.of(Registries.REGISTRIES));
    SHIPPED.forEach(
        (name, recipe) -> {
          buf.clear();
          GunsmithingRecipe.PACKET_CODEC.encode(buf, recipe);
          final GunsmithingRecipe read = GunsmithingRecipe.PACKET_CODEC.decode(buf);
          assertTrue(ItemStack.areEqual(recipe.result(), read.result()), name);
          assertEquals(
              recipe.ingredients().stream().map(GunsmithingRecipeTest::matching).toList(),
              read.ingredients().stream().map(GunsmithingRecipeTest::matching).toList(),
              name);
          assertEquals(
              recipe.rounds().map(rounds -> matching(rounds.ingredient())),
              read.rounds().map(rounds -> matching(rounds.ingredient())),
              name);
          assertEquals(
              recipe.rounds().flatMap(RoundsUsed::count),
              read.rounds().flatMap(RoundsUsed::count),
              name);
        });
  }

  @Test
  @DisplayName("bench recipes stay out of the vanilla recipe book and show the bench as their icon")
  void recipeBook() {
    final GunsmithingRecipe recipe = SHIPPED.get("gun_frame");
    assertTrue(recipe.isIgnoredInRecipeBook());
    assertTrue(recipe.fits(1, 1));
    assertSame(Gunsmithing.benchItem(), recipe.createIcon().getItem());
    assertSame(Gunsmithing.recipeType(), recipe.getType());
    assertSame(Gunsmithing.recipeSerializer(), recipe.getSerializer());
  }

  private static GunsmithingInput input(final ItemStack... stacks) {
    final List<ItemStack> cells =
        new ArrayList<>(Collections.nCopies(GunsmithingInput.GRID_SIZE, ItemStack.EMPTY));
    for (int slot = 0; slot < stacks.length; slot++) {
      cells.set(slot, stacks[slot]);
    }
    return new GunsmithingInput(cells);
  }

  private static ItemStack rounds(final int count) {
    return new ItemStack(Gunsmithing.round(Round.PISTOL), count);
  }

  private static List<Integer> takenFrom(final BenchBatch batch, final int slots) {
    return batch.taken().subList(0, slots);
  }

  @Test
  @DisplayName("ingredients match in any slots and any order, one item from each slot")
  void shapeless() {
    final BenchBatch batch =
        SHIPPED
            .get("pistol_round")
            .batch(
                input(
                    new ItemStack(Items.IRON_NUGGET, 5),
                    ItemStack.EMPTY,
                    new ItemStack(Items.GUNPOWDER, 3),
                    new ItemStack(Items.IRON_NUGGET),
                    new ItemStack(Items.COPPER_INGOT, 2)))
            .orElseThrow();
    assertEquals(List.of(1, 0, 1, 1, 1), takenFrom(batch, 5));
    assertSame(Gunsmithing.round(Round.PISTOL), batch.output().getItem());
    assertEquals(12, batch.output().getCount());
  }

  @Test
  @DisplayName("a missing ingredient, or one too many, matches nothing")
  void wrongIngredients() {
    final GunsmithingRecipe spring = SHIPPED.get("gun_spring");
    final ItemStack nugget = new ItemStack(Items.IRON_NUGGET);
    assertTrue(spring.batch(input(nugget)).isEmpty());
    assertTrue(spring.batch(input(new ItemStack(Items.IRON_NUGGET, 2))).isEmpty());
    assertTrue(spring.batch(input(nugget, nugget, nugget)).isEmpty());
    assertTrue(spring.batch(input(nugget, new ItemStack(Items.STICK))).isEmpty());
    assertTrue(spring.batch(input(nugget, nugget)).isPresent());
  }

  private static ItemStack named(final Item item, final String name) {
    final ItemStack stack = new ItemStack(item);
    stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name));
    return stack;
  }

  private static Ingredient onlyNamed(final Item item, final String name) {
    return DefaultCustomIngredients.components(
        Ingredient.ofItems(item),
        ComponentChanges.builder().add(DataComponentTypes.CUSTOM_NAME, Text.literal(name)).build());
  }

  @Test
  @DisplayName("an ingredient that asks for components takes only items that have them")
  void componentIngredients() {
    final GunsmithingRecipe recipe =
        new GunsmithingRecipe(
            List.of(onlyNamed(Items.PAPER, "Permit"), Ingredient.ofItems(Items.PAPER)),
            Optional.empty(),
            new ItemStack(Items.BOOK));
    final ItemStack permit = named(Items.PAPER, "Permit");
    final ItemStack paper = new ItemStack(Items.PAPER);
    assertTrue(recipe.batch(input(permit, paper)).isPresent());
    assertTrue(recipe.batch(input(paper, permit)).isPresent());
    assertTrue(recipe.batch(input(paper, paper)).isEmpty());
    assertTrue(recipe.batch(input(named(Items.PAPER, "Receipt"), paper)).isEmpty());
  }

  @Test
  @DisplayName(
      "a lone ingredient that asks for components, and rounds beside it, work the same way")
  void componentIngredientWithRounds() {
    final GunsmithingRecipe recipe =
        new GunsmithingRecipe(
            List.of(onlyNamed(Items.PAPER, "Permit")),
            Optional.of(
                new RoundsUsed(
                    Ingredient.ofItems(Gunsmithing.round(Round.PISTOL)), Optional.empty())),
            new ItemStack(Items.ARROW, 24));
    assertTrue(recipe.batch(input(rounds(5), named(Items.PAPER, "Permit"))).isPresent());
    assertTrue(recipe.batch(input(rounds(5), new ItemStack(Items.PAPER))).isEmpty());
  }

  @ParameterizedTest
  @CsvSource({"1, 1", "23, 23", "24, 24", "25, 24", "64, 24"})
  @DisplayName("a conversion makes as many rounds as went in, up to a batch")
  void conversions(final int present, final int made) {
    final BenchBatch batch =
        SHIPPED
            .get("hollow_point_pistol_round")
            .batch(input(new ItemStack(Items.FLINT, 2), rounds(present)))
            .orElseThrow();
    assertEquals(made, batch.output().getCount());
    assertEquals(List.of(1, made), takenFrom(batch, 2));
  }

  @Test
  @DisplayName("rounds split over several slots count together, first slots first")
  void splitRounds() {
    final BenchBatch batch =
        SHIPPED
            .get("hollow_point_pistol_round")
            .batch(input(rounds(10), new ItemStack(Items.FLINT), rounds(10), rounds(10)))
            .orElseThrow();
    assertEquals(24, batch.output().getCount());
    assertEquals(List.of(10, 1, 10, 4), takenFrom(batch, 4));
  }

  @Test
  @DisplayName("a fixed batch needs all its rounds and uses no more")
  void fixedBatch() {
    final GunsmithingRecipe piercing = SHIPPED.get("armour_piercing_rifle_round");
    final ItemStack diamond = new ItemStack(Items.DIAMOND);
    final Item rifle = Gunsmithing.round(Round.RIFLE);
    assertTrue(piercing.batch(input(diamond, new ItemStack(rifle, 11))).isEmpty());
    final BenchBatch batch = piercing.batch(input(diamond, new ItemStack(rifle, 20))).orElseThrow();
    assertEquals(List.of(1, 12), takenFrom(batch, 2));
    assertEquals(12, batch.output().getCount());
  }

  @Test
  @DisplayName("a modifier without rounds, or rounds without a modifier, matches nothing")
  void halfAConversion() {
    final GunsmithingRecipe hollow = SHIPPED.get("hollow_point_pistol_round");
    assertTrue(hollow.batch(input(new ItemStack(Items.FLINT))).isEmpty());
    assertTrue(hollow.batch(input(rounds(24))).isEmpty());
  }

  @ParameterizedTest
  @CsvSource({
    "0, false, false",
    "1, false, true",
    "9, false, true",
    "10, false, false",
    "8, true, true",
    "9, true, false"
  })
  @DisplayName("a recipe must need something and fit the nine slots, counting one for its rounds")
  void validation(final int ingredients, final boolean rounds, final boolean valid) {
    final JsonObject json = new JsonObject();
    final JsonArray list = new JsonArray();
    for (int index = 0; index < ingredients; index++) {
      list.add(item("minecraft:stick"));
    }
    json.add("ingredients", list);
    if (rounds) {
      final JsonObject used = new JsonObject();
      used.add("ingredient", item("minecraft:arrow"));
      json.add("rounds", used);
    }
    final JsonObject result = new JsonObject();
    result.addProperty("id", "minecraft:torch");
    json.add("result", result);
    assertEquals(valid, GunsmithingRecipe.CODEC.codec().parse(JsonOps.INSTANCE, json).isSuccess());
  }

  private static JsonObject item(final String id) {
    final JsonObject json = new JsonObject();
    json.addProperty("item", id);
    return json;
  }
}
