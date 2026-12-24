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
import com.grahambartley.heistcraft.explosive.Grenade;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunMod;
import com.grahambartley.heistcraft.gunsmith.GunPart;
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
    Stream.of(Firearm.values()).filter(gun -> !gun.prize()).map(Firearm::id).forEach(expected::add);
    expected.add(Gunsmithing.SPEEDLOADER_NAME);
    Stream.of(Round.values()).map(Round::id).forEach(expected::add);
    Stream.of(Grenade.values()).map(Grenade::id).forEach(expected::add);
    expected.add(Explosives.STICKY_BOMB_NAME);
    expected.add(Explosives.DETONATOR_NAME);
    expected.add(StealthWeapons.COSH_NAME);
    expected.add(StealthWeapons.KNIFE_NAME);
    expected.add(StealthWeapons.WIRE_NAME);
    Stream.of(GunMod.values()).filter(GunMod::crafted).map(GunMod::id).forEach(expected::add);
    expected.add(GunMod.SUPPRESSOR.id());
    assertEquals(expected.stream().sorted().toList(), SHIPPED.keySet().stream().sorted().toList());
    SHIPPED.forEach(
        (name, recipe) ->
            assertEquals(Gunsmithing.id(name), Registries.ITEM.getId(recipe.result().getItem())));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "gun_frame | minecraft:iron_ingot minecraft:iron_ingot minecraft:iron_ingot minecraft:iron_ingot | 1",
        "short_barrel | minecraft:iron_ingot minecraft:iron_ingot minecraft:copper_ingot | 1",
        "long_barrel | minecraft:iron_ingot minecraft:iron_ingot minecraft:iron_ingot minecraft:copper_ingot | 1",
        "trigger_group | minecraft:iron_ingot minecraft:redstone minecraft:tripwire_hook | 1",
        "gun_spring | minecraft:iron_nugget minecraft:iron_nugget | 1",
        "gun_stock | #minecraft:planks #minecraft:planks #minecraft:planks minecraft:leather | 1",
        "service_pistol | heistcraft:gun_frame heistcraft:short_barrel heistcraft:trigger_group heistcraft:gun_spring | 1",
        "pocket_pistol | heistcraft:gun_frame heistcraft:short_barrel heistcraft:trigger_group | 1",
        "revolver | heistcraft:gun_frame heistcraft:short_barrel heistcraft:trigger_group minecraft:iron_ingot minecraft:iron_ingot | 1",
        "pump_shotgun | heistcraft:gun_frame heistcraft:long_barrel heistcraft:trigger_group heistcraft:gun_stock | 1",
        "submachine_gun | heistcraft:gun_frame heistcraft:short_barrel heistcraft:trigger_group heistcraft:automatic_sear heistcraft:gun_spring | 1",
        "carbine | heistcraft:gun_frame heistcraft:rifled_barrel heistcraft:trigger_group heistcraft:automatic_sear heistcraft:gun_stock | 1",
        "marksman_rifle | heistcraft:gun_frame heistcraft:rifled_barrel heistcraft:precision_bolt heistcraft:gun_stock | 1",
        "speedloader | minecraft:iron_ingot minecraft:leather | 1",
        "frag_grenade | minecraft:iron_ingot minecraft:gunpowder minecraft:gunpowder minecraft:tripwire_hook | 1",
        "flashbang | minecraft:iron_ingot minecraft:gunpowder minecraft:glowstone_dust | 1",
        "smoke_grenade | minecraft:iron_ingot minecraft:gunpowder minecraft:charcoal | 1",
        "sleep_gas_grenade | minecraft:iron_ingot minecraft:gunpowder minecraft:phantom_membrane | 1",
        "sticky_bomb | minecraft:tnt minecraft:slime_ball minecraft:redstone | 1",
        "detonator | minecraft:iron_ingot minecraft:copper_ingot minecraft:redstone_torch #minecraft:buttons | 1",
        "tranquilliser_pistol | heistcraft:gun_frame heistcraft:short_barrel heistcraft:trigger_group | 1",
        "sleep_dart | minecraft:arrow minecraft:fermented_spider_eye | 4",
        "throwing_knife | minecraft:iron_ingot minecraft:stick | 4",
        "fibre_wire | minecraft:string minecraft:string minecraft:string minecraft:string minecraft:iron_nugget minecraft:iron_nugget | 1",
        "cosh | minecraft:leather minecraft:leather minecraft:iron_ingot minecraft:stick | 1",
        "redstone_jammer | heistcraft:gun_frame heistcraft:short_barrel heistcraft:trigger_group minecraft:comparator | 1",
        "net_launcher | heistcraft:gun_frame heistcraft:long_barrel heistcraft:trigger_group heistcraft:gun_spring minecraft:lead | 1",
        "harpoon_gun | heistcraft:gun_frame heistcraft:long_barrel heistcraft:trigger_group heistcraft:gun_stock minecraft:lead | 1",
        "paint_marker | heistcraft:gun_frame heistcraft:short_barrel heistcraft:trigger_group heistcraft:gun_spring minecraft:glass_bottle | 1",
        "flare_gun | heistcraft:gun_frame heistcraft:short_barrel heistcraft:trigger_group minecraft:flint | 1",
        "gas_launcher | heistcraft:gun_frame heistcraft:long_barrel heistcraft:trigger_group heistcraft:gun_stock minecraft:copper_ingot minecraft:copper_ingot | 1",
        "jammer_dart | minecraft:redstone minecraft:copper_ingot minecraft:arrow | 2",
        "net | minecraft:string minecraft:string minecraft:string minecraft:string minecraft:slime_ball | 1",
        "harpoon | minecraft:iron_ingot minecraft:string | 1",
        "paint_pellet | #c:dyes | 8",
        "flare | minecraft:paper minecraft:gunpowder minecraft:glowstone_dust | 2",
        "compensator | minecraft:iron_ingot minecraft:iron_ingot minecraft:copper_ingot | 1",
        "flash_hider | minecraft:iron_ingot minecraft:iron_ingot minecraft:coal | 1",
        "choke | minecraft:iron_ingot minecraft:iron_ingot | 1",
        "red_dot | minecraft:iron_ingot minecraft:glass_pane minecraft:redstone | 1",
        "laser_sight | minecraft:iron_nugget minecraft:redstone minecraft:glass_pane | 1",
        "flashlight | minecraft:iron_ingot minecraft:glowstone_dust | 1",
        "weapon_grip | minecraft:stick minecraft:stick minecraft:leather | 1",
        "bayonet | minecraft:iron_ingot minecraft:iron_nugget | 1",
        "extended_magazine | minecraft:iron_ingot minecraft:iron_ingot minecraft:iron_ingot | 1",
        "long_barrel_kit | heistcraft:long_barrel | 1",
        "short_barrel_kit | heistcraft:short_barrel | 1",
        "folding_stock | minecraft:iron_ingot minecraft:iron_ingot | 1",
        "padded_stock | heistcraft:gun_stock #minecraft:wool | 1",
        "netherite_finish | minecraft:netherite_ingot minecraft:netherite_ingot minecraft:netherite_ingot minecraft:netherite_ingot | 1",
        "camo_finish | minecraft:green_dye minecraft:brown_dye | 1",
        "engraved_finish | minecraft:amethyst_shard | 1",
        "suppressor | heistcraft:worn_suppressor minecraft:iron_ingot minecraft:iron_ingot | 1",
        "pistol_round | minecraft:copper_ingot minecraft:gunpowder minecraft:iron_nugget minecraft:iron_nugget | 12",
        "rifle_round | minecraft:copper_ingot minecraft:gunpowder minecraft:iron_nugget minecraft:iron_nugget | 6",
        "shotgun_shell | minecraft:paper minecraft:gunpowder minecraft:iron_nugget minecraft:iron_nugget minecraft:iron_nugget minecraft:iron_nugget | 6"
      })
  @DisplayName(
      "each part, gun, mod and gear recipe takes the PRD's parts and makes the PRD's amount")
  void partsMatchThePrd(final String name, final String parts, final int made) {
    final GunsmithingRecipe recipe = SHIPPED.get(name);
    assertEquals(
        Stream.of(parts.split(" ")).sorted().toList(),
        recipe.ingredients().stream().flatMap(part -> names(part).stream()).sorted().toList());
    assertTrue(recipe.rounds().isEmpty());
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
    final GunsmithingRecipe recipe = SHIPPED.get(name);
    final RoundsUsed rounds = recipe.rounds().orElseThrow();
    assertEquals(List.of("heistcraft:" + from), names(rounds.ingredient()));
    assertEquals(converts ? Optional.empty() : Optional.of(made), rounds.count());
    assertEquals(1, recipe.ingredients().size());
    assertEquals(List.of(modifier), names(recipe.ingredients().getFirst()));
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
