package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.shared.guns.api.GunItem;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunsmithingTest {

  @BeforeAll
  static void register() {
    Gunsmithing.register();
  }

  @Test
  @DisplayName("the bench registers as a block and an item under heistcraft:gunsmith_bench")
  void benchRegisters() {
    assertSame(Gunsmithing.bench(), Registries.BLOCK.get(Gunsmithing.BENCH_ID));
    assertSame(Gunsmithing.benchItem(), Registries.ITEM.get(Gunsmithing.BENCH_ID));
    assertSame(Gunsmithing.bench(), ((BlockItem) Gunsmithing.benchItem()).getBlock());
  }

  @Test
  @DisplayName("registering twice changes nothing")
  void registerIsIdempotent() {
    final Item bench = Gunsmithing.benchItem();
    Gunsmithing.register();
    assertSame(bench, Gunsmithing.benchItem());
  }

  @ParameterizedTest
  @EnumSource(GunPart.class)
  @DisplayName("every gun part is an item under its own name")
  void partsRegister(final GunPart part) {
    assertSame(Gunsmithing.part(part), Registries.ITEM.get(Gunsmithing.id(part.id())));
  }

  @ParameterizedTest
  @EnumSource(GunMod.class)
  @DisplayName("every weapon mod is an item under its own name")
  void modsRegister(final GunMod mod) {
    assertSame(Gunsmithing.mod(mod), Registries.ITEM.get(Gunsmithing.id(mod.id())));
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("every gun is a shared-library gun item that wears out after its durability")
  void gunsRegister(final Firearm gun) {
    final Item item = Gunsmithing.gun(gun);
    assertSame(item, Registries.ITEM.get(Gunsmithing.id(gun.id())));
    final GunItem gunItem = assertInstanceOf(GunItem.class, item);
    assertEquals(Gunsmithing.id(gun.id()), gunItem.gun());
    assertEquals(
        gun.durability(),
        item.getComponents().get(net.minecraft.component.DataComponentTypes.MAX_DAMAGE));
  }

  @ParameterizedTest
  @EnumSource(Round.class)
  @DisplayName("every round stacks to 64")
  void roundsRegister(final Round round) {
    final Item item = Gunsmithing.round(round);
    assertSame(item, Registries.ITEM.get(Gunsmithing.id(round.id())));
    assertEquals(Gunsmithing.ROUND_STACK, item.getMaxCount());
  }

  @ParameterizedTest
  @EnumSource(Firearm.class)
  @DisplayName("a gun's item names its gun and no round")
  void firearmOf(final Firearm gun) {
    assertEquals(Optional.of(gun), Gunsmithing.firearmOf(Gunsmithing.gun(gun)));
    assertEquals(Optional.empty(), Gunsmithing.roundOf(Gunsmithing.gun(gun)));
  }

  @ParameterizedTest
  @EnumSource(Round.class)
  @DisplayName("a round's item names its round and no gun")
  void roundOf(final Round round) {
    assertEquals(Optional.of(round), Gunsmithing.roundOf(Gunsmithing.round(round)));
    assertEquals(Optional.empty(), Gunsmithing.firearmOf(Gunsmithing.round(round)));
  }

  @Test
  @DisplayName("the speedloader stacks to 16")
  void speedloaderRegisters() {
    assertSame(
        Gunsmithing.speedloader(),
        Registries.ITEM.get(Gunsmithing.id(Gunsmithing.SPEEDLOADER_NAME)));
    assertEquals(Gunsmithing.SPEEDLOADER_STACK, Gunsmithing.speedloader().getMaxCount());
  }

  @Test
  @DisplayName("the creative list holds the bench first and every item once")
  void allListsEveryItemOnce() {
    final List<Item> all = Gunsmithing.all();
    final int expected =
        1
            + GunPart.values().length
            + Firearm.values().length
            + 2
            + Round.values().length
            + GunMod.values().length;
    assertSame(Gunsmithing.benchItem(), all.get(0));
    assertEquals(expected, all.size());
    assertEquals(expected, new HashSet<>(all).size());
    assertTrue(all.contains(Gunsmithing.speedloader()));
    assertTrue(all.contains(Gunsmithing.gunOil()));
  }

  @Test
  @DisplayName("the recipe type and serializer register under heistcraft:gunsmithing")
  void recipeTypeRegisters() {
    assertSame(Gunsmithing.recipeType(), Registries.RECIPE_TYPE.get(Gunsmithing.RECIPE_ID));
    assertSame(
        Gunsmithing.recipeSerializer(), Registries.RECIPE_SERIALIZER.get(Gunsmithing.RECIPE_ID));
    assertEquals(Gunsmithing.RECIPE_ID.toString(), Gunsmithing.recipeType().toString());
  }

  @Test
  @DisplayName(
      "BENCH-1: 3 iron ingots on top, a plank, a smithing table and a plank, then 3 planks")
  void benchRecipeIsBench1() throws IOException {
    final JsonObject recipe = data("recipe/gunsmith_bench.json");
    final JsonArray pattern = recipe.getAsJsonArray("pattern");
    final JsonObject key = recipe.getAsJsonObject("key");
    final List<String> cells = new ArrayList<>();
    for (int row = 0; row < pattern.size(); row++) {
      for (final char symbol : pattern.get(row).getAsString().toCharArray()) {
        final JsonObject ingredient = key.getAsJsonObject(String.valueOf(symbol));
        cells.add(
            ingredient.has("tag")
                ? "#" + ingredient.get("tag").getAsString()
                : ingredient.get("item").getAsString());
      }
    }

    final String iron = "minecraft:iron_ingot";
    final String plank = "#minecraft:planks";
    assertEquals("minecraft:crafting_shaped", recipe.get("type").getAsString());
    assertEquals(
        List.of(iron, iron, iron, plank, "minecraft:smithing_table", plank, plank, plank, plank),
        cells);
    assertEquals(
        "heistcraft:gunsmith_bench", recipe.getAsJsonObject("result").get("id").getAsString());
  }

  @Test
  @DisplayName("holding a smithing table unlocks the bench recipe in the recipe book")
  void benchRecipeUnlocksFromASmithingTable() throws IOException {
    final JsonObject unlock = data("advancement/recipes/misc/gunsmith_bench.json");

    assertEquals(
        "minecraft:smithing_table",
        unlock
            .getAsJsonObject("criteria")
            .getAsJsonObject("has_ingredient")
            .getAsJsonObject("conditions")
            .getAsJsonArray("items")
            .get(0)
            .getAsJsonObject()
            .get("items")
            .getAsString());
    assertEquals(
        "heistcraft:gunsmith_bench",
        unlock.getAsJsonObject("rewards").getAsJsonArray("recipes").get(0).getAsString());
  }

  private static JsonObject data(final String file) throws IOException {
    return JsonParser.parseString(
            Files.readString(Path.of("src/main/resources/data/heistcraft").resolve(file)))
        .getAsJsonObject();
  }
}
