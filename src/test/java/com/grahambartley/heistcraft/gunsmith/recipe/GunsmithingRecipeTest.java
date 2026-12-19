package com.grahambartley.heistcraft.gunsmith.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.explosive.Explosives;
import com.grahambartley.heistcraft.explosive.Grenade;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunPart;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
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

  static List<String> names(final Ingredient ingredient) {
    if (ingredient.isEmpty()) {
      return List.of();
    }
    final JsonElement json =
        Ingredient.DISALLOW_EMPTY_CODEC.encodeStart(JsonOps.INSTANCE, ingredient).getOrThrow();
    final List<JsonElement> entries = new ArrayList<>();
    if (json.isJsonArray()) {
      json.getAsJsonArray().forEach(entries::add);
    } else {
      entries.add(json);
    }
    return entries.stream()
        .map(JsonElement::getAsJsonObject)
        .map(
            entry ->
                entry.has("tag")
                    ? "#" + entry.get("tag").getAsString()
                    : entry.get("item").getAsString())
        .toList();
  }

  private static List<String> matching(final Ingredient ingredient) {
    return Stream.of(ingredient.getMatchingStacks())
        .map(stack -> Registries.ITEM.getId(stack.getItem()) + "x" + stack.getCount())
        .toList();
  }

  @Test
  @DisplayName("every item the bench makes has exactly one shipped recipe, named after it")
  void oneRecipePerItem() {
    final List<String> expected = new ArrayList<>();
    Stream.of(GunPart.values()).filter(GunPart::crafted).map(GunPart::id).forEach(expected::add);
    for (final Firearm gun : Firearm.values()) {
      expected.add(gun.id());
      gun.magazineId().ifPresent(expected::add);
    }
    expected.add(Gunsmithing.SPEEDLOADER_NAME);
    Stream.of(Round.values()).map(Round::id).forEach(expected::add);
    Stream.of(Grenade.values()).map(Grenade::id).forEach(expected::add);
    expected.add(Explosives.STICKY_BOMB_NAME);
    expected.add(Explosives.DETONATOR_NAME);
    assertEquals(expected.stream().sorted().toList(), SHIPPED.keySet().stream().sorted().toList());
    SHIPPED.forEach(
        (name, recipe) ->
            assertEquals(Gunsmithing.id(name), Registries.ITEM.getId(recipe.result().getItem())));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "gun_frame | minecraft:iron_ingot minecraft:iron_ingot minecraft:iron_ingot minecraft:iron_ingot",
        "short_barrel | minecraft:iron_ingot minecraft:iron_ingot minecraft:copper_ingot",
        "long_barrel | minecraft:iron_ingot minecraft:iron_ingot minecraft:iron_ingot minecraft:copper_ingot",
        "trigger_group | minecraft:iron_ingot minecraft:redstone minecraft:tripwire_hook",
        "gun_spring | minecraft:iron_nugget minecraft:iron_nugget",
        "gun_stock | #minecraft:planks #minecraft:planks #minecraft:planks minecraft:leather",
        "service_pistol | heistcraft:gun_frame heistcraft:short_barrel heistcraft:trigger_group heistcraft:gun_spring",
        "pocket_pistol | heistcraft:gun_frame heistcraft:short_barrel heistcraft:trigger_group",
        "revolver | heistcraft:gun_frame heistcraft:short_barrel heistcraft:trigger_group minecraft:iron_ingot minecraft:iron_ingot",
        "pump_shotgun | heistcraft:gun_frame heistcraft:long_barrel heistcraft:trigger_group heistcraft:gun_stock",
        "submachine_gun | heistcraft:gun_frame heistcraft:short_barrel heistcraft:trigger_group heistcraft:automatic_sear heistcraft:gun_spring",
        "carbine | heistcraft:gun_frame heistcraft:rifled_barrel heistcraft:trigger_group heistcraft:automatic_sear heistcraft:gun_stock",
        "marksman_rifle | heistcraft:gun_frame heistcraft:rifled_barrel heistcraft:precision_bolt heistcraft:gun_stock",
        "speedloader | minecraft:iron_ingot minecraft:leather",
        "frag_grenade | minecraft:iron_ingot minecraft:gunpowder minecraft:gunpowder minecraft:tripwire_hook",
        "flashbang | minecraft:iron_ingot minecraft:gunpowder minecraft:glowstone_dust",
        "smoke_grenade | minecraft:iron_ingot minecraft:gunpowder minecraft:charcoal",
        "sleep_gas_grenade | minecraft:iron_ingot minecraft:gunpowder minecraft:phantom_membrane",
        "sticky_bomb | minecraft:tnt minecraft:slime_ball minecraft:redstone",
        "detonator | minecraft:iron_ingot minecraft:copper_ingot minecraft:redstone_torch #minecraft:buttons"
      })
  @DisplayName("each assemble recipe takes the PRD's parts and gives nothing back")
  void assembleMatchesThePrd(final String name, final String parts) {
    final AssembleRecipe recipe = assertInstanceOf(AssembleRecipe.class, SHIPPED.get(name));
    assertEquals(
        Stream.of(parts.split(" ")).sorted().toList(),
        recipe.parts().stream().flatMap(part -> names(part).stream()).sorted().toList());
    assertTrue(recipe.returns().isEmpty());
    assertEquals(1, recipe.result().getCount());
  }

  @ParameterizedTest
  @CsvSource({"service_pistol", "submachine_gun", "carbine", "marksman_rifle"})
  @DisplayName("a magazine takes its gun and 2 iron ingots, and the gun comes back")
  void magazinesReturnTheGun(final String gun) {
    final AssembleRecipe recipe =
        assertInstanceOf(AssembleRecipe.class, SHIPPED.get(gun + "_magazine"));
    assertEquals(
        List.of("heistcraft:" + gun, "minecraft:iron_ingot", "minecraft:iron_ingot"),
        recipe.parts().stream().flatMap(part -> names(part).stream()).sorted().toList());
    assertEquals(List.of("heistcraft:" + gun), names(recipe.returns().orElseThrow()));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "pistol_round | pistol | minecraft:copper_ingot | minecraft:gunpowder | minecraft:iron_nugget | 2 | 12",
        "rifle_round | rifle | minecraft:copper_ingot | minecraft:gunpowder | minecraft:iron_nugget | 2 | 6",
        "shotgun_shell | | minecraft:paper | minecraft:gunpowder | minecraft:iron_nugget | 4 | 6"
      })
  @DisplayName("standard rounds take a casing, powder and bullets, in the PRD's mode and amount")
  void standardRounds(
      final String name,
      final String mode,
      final String casing,
      final String powder,
      final String bullet,
      final int bullets,
      final int made) {
    final LoadRecipe recipe = assertInstanceOf(LoadRecipe.class, SHIPPED.get(name));
    assertEquals(
        Optional.ofNullable(mode)
            .map(wanted -> LoadMode.valueOf(wanted.toUpperCase(java.util.Locale.ROOT))),
        recipe.mode());
    assertEquals(List.of(casing), names(recipe.casing().orElseThrow().ingredient()));
    assertEquals(List.of(powder), names(recipe.powder().orElseThrow().ingredient()));
    assertEquals(List.of(bullet), names(recipe.bullet().orElseThrow().ingredient()));
    assertEquals(bullets, recipe.bullet().orElseThrow().count());
    assertTrue(recipe.modifier().isEmpty());
    assertEquals(made, recipe.result().getCount());
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "subsonic_pistol_round | pistol_round | minecraft:slime_ball | true | 24",
        "subsonic_rifle_round | rifle_round | minecraft:slime_ball | true | 24",
        "hollow_point_pistol_round | pistol_round | minecraft:flint | true | 24",
        "hollow_point_rifle_round | rifle_round | minecraft:flint | true | 24",
        "armour_piercing_rifle_round | rifle_round | minecraft:diamond | false | 12",
        "rubber_pistol_round | pistol_round | minecraft:kelp | true | 24",
        "rubber_shotgun_shell | shotgun_shell | minecraft:kelp | true | 24",
        "breaching_shotgun_shell | shotgun_shell | minecraft:fire_charge | false | 4",
        "tracer_rifle_round | rifle_round | minecraft:glowstone_dust | true | 24",
        "silver_pistol_round | pistol_round | #c:nuggets/silver | true | 24",
        "silver_rifle_round | rifle_round | #c:nuggets/silver | true | 24",
        "silver_shotgun_shell | shotgun_shell | #c:nuggets/silver | true | 24"
      })
  @DisplayName("variant rounds take standard rounds and one modifier, as the PRD says")
  void variantRounds(
      final String name,
      final String from,
      final String modifier,
      final boolean converts,
      final int made) {
    final LoadRecipe recipe = assertInstanceOf(LoadRecipe.class, SHIPPED.get(name));
    assertTrue(recipe.casing().isEmpty());
    assertTrue(recipe.powder().isEmpty());
    assertTrue(recipe.mode().isEmpty());
    assertEquals(List.of("heistcraft:" + from), names(recipe.bullet().orElseThrow().ingredient()));
    assertEquals(converts ? 1 : made, recipe.bullet().orElseThrow().count());
    assertEquals(List.of(modifier), names(recipe.modifier().orElseThrow().ingredient()));
    assertEquals(1, recipe.modifier().orElseThrow().count());
    assertEquals(converts, recipe.converts());
    assertEquals(made, recipe.result().getCount());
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
          assertSame(recipe.getClass(), read.getClass(), name);
          assertEquals(recipe.kind(), read.kind(), name);
          assertTrue(ItemStack.areEqual(recipe.result(), read.result()), name);
          assertEquals(
              recipe.getIngredients().stream().map(GunsmithingRecipeTest::matching).toList(),
              read.getIngredients().stream().map(GunsmithingRecipeTest::matching).toList(),
              name);
          if (recipe instanceof LoadRecipe load) {
            final LoadRecipe back = (LoadRecipe) read;
            assertEquals(load.mode(), back.mode(), name);
            assertEquals(load.converts(), back.converts(), name);
            assertEquals(
                load.slots().stream().map(slot -> slot.map(CountedIngredient::count)).toList(),
                back.slots().stream().map(slot -> slot.map(CountedIngredient::count)).toList(),
                name);
          }
          if (recipe instanceof AssembleRecipe assemble) {
            assertEquals(
                assemble.returns().map(GunsmithingRecipeTest::matching),
                ((AssembleRecipe) read).returns().map(GunsmithingRecipeTest::matching),
                name);
          }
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
}
