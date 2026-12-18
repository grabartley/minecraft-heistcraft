package com.grahambartley.heistcraft.gunsmith.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LoadRecipeTest {

  private static final LoadRecipe PISTOL =
      new LoadRecipe(
          Optional.of(LoadMode.PISTOL),
          want(Items.COPPER_INGOT, 1),
          want(Items.GUNPOWDER, 1),
          want(Items.IRON_NUGGET, 2),
          Optional.empty(),
          false,
          new ItemStack(Items.ARROW, 12));

  private static final LoadRecipe SUBSONIC =
      new LoadRecipe(
          Optional.empty(),
          Optional.empty(),
          Optional.empty(),
          want(Items.ARROW, 1),
          want(Items.WHITE_WOOL, 1),
          true,
          new ItemStack(Items.SPECTRAL_ARROW, 24));

  private static Optional<CountedIngredient> want(final Item item, final int count) {
    return Optional.of(new CountedIngredient(Ingredient.ofItems(item), count));
  }

  private static ItemStack stack(final Item item, final int count) {
    return count == 0 ? ItemStack.EMPTY : new ItemStack(item, count);
  }

  private static GunsmithingInput load(
      final LoadMode mode,
      final ItemStack casing,
      final ItemStack powder,
      final ItemStack bullet,
      final ItemStack modifier) {
    return GunsmithingInput.load(List.of(casing, powder, bullet, modifier), mode);
  }

  private static GunsmithingInput pistolInput(
      final int copper, final int powder, final int nuggets) {
    return load(
        LoadMode.PISTOL,
        stack(Items.COPPER_INGOT, copper),
        stack(Items.GUNPOWDER, powder),
        stack(Items.IRON_NUGGET, nuggets),
        ItemStack.EMPTY);
  }

  @Test
  @DisplayName("one casing, one powder and two nuggets make 12 pistol rounds and take exactly that")
  void basicBatch() {
    final LoadBatch batch = PISTOL.batch(pistolInput(5, 5, 5)).orElseThrow();
    assertEquals(List.of(1, 1, 2, 0), batch.taken());
    assertEquals(12, batch.output().getCount());
    assertEquals(Items.ARROW, batch.output().getItem());
  }

  @Test
  @DisplayName("too few of any input, or something in an unused slot, makes nothing")
  void shortOrStray() {
    assertTrue(PISTOL.batch(pistolInput(1, 1, 1)).isEmpty());
    assertTrue(PISTOL.batch(pistolInput(0, 1, 2)).isEmpty());
    assertTrue(
        PISTOL
            .batch(
                load(
                    LoadMode.PISTOL,
                    stack(Items.COPPER_INGOT, 1),
                    stack(Items.GUNPOWDER, 1),
                    stack(Items.IRON_NUGGET, 2),
                    stack(Items.WHITE_WOOL, 1)))
            .isEmpty());
  }

  @Test
  @DisplayName("a recipe with a mode only matches in that mode")
  void modeMatters() {
    final GunsmithingInput rifle =
        load(
            LoadMode.RIFLE,
            stack(Items.COPPER_INGOT, 1),
            stack(Items.GUNPOWDER, 1),
            stack(Items.IRON_NUGGET, 2),
            ItemStack.EMPTY);
    assertFalse(PISTOL.matches(rifle, null));
    assertTrue(PISTOL.matches(pistolInput(1, 1, 2), null));
  }

  @Test
  @DisplayName("a recipe with no mode matches in either mode")
  void noModeMatchesBoth() {
    for (final LoadMode mode : LoadMode.values()) {
      assertTrue(
          SUBSONIC.matches(
              load(
                  mode,
                  ItemStack.EMPTY,
                  ItemStack.EMPTY,
                  stack(Items.ARROW, 3),
                  stack(Items.WHITE_WOOL, 1)),
              null));
    }
  }

  @ParameterizedTest
  @CsvSource({"1,1", "7,7", "24,24", "64,24"})
  @DisplayName(
      "converting makes one for each round put in, up to the batch size, and takes only those")
  void convertsOneForOne(final int rounds, final int made) {
    final LoadBatch batch =
        SUBSONIC
            .batch(
                load(
                    LoadMode.PISTOL,
                    ItemStack.EMPTY,
                    ItemStack.EMPTY,
                    stack(Items.ARROW, rounds),
                    stack(Items.WHITE_WOOL, 3)))
            .orElseThrow();
    assertEquals(made, batch.output().getCount());
    assertEquals(List.of(0, 0, made, 1), batch.taken());
  }

  @Test
  @DisplayName("crafting gives the batch output, or nothing when it does not match")
  void craft() {
    assertEquals(12, PISTOL.craft(pistolInput(1, 1, 2), null).getCount());
    assertTrue(PISTOL.craft(pistolInput(0, 0, 0), null).isEmpty());
  }

  @Test
  @DisplayName("an assemble input never matches a load recipe")
  void assembleInputNeverMatches() {
    assertFalse(
        PISTOL.matches(
            GunsmithingInput.assemble(
                List.of(
                    stack(Items.COPPER_INGOT, 1),
                    stack(Items.GUNPOWDER, 1),
                    stack(Items.IRON_NUGGET, 2),
                    ItemStack.EMPTY)),
            null));
  }

  @Test
  @DisplayName("the ingredient list has one entry per load slot, empty where unused")
  void ingredients() {
    assertEquals(4, PISTOL.getIngredients().size());
    assertTrue(PISTOL.getIngredients().get(GunsmithingInput.MODIFIER).isEmpty());
    assertTrue(SUBSONIC.getIngredients().get(GunsmithingInput.CASING).isEmpty());
    assertEquals(GunsmithingRecipe.Kind.LOAD, PISTOL.kind());
  }

  @Test
  @DisplayName("the codec needs a filled slot, and a conversion takes single rounds as its bullet")
  void codecChecks() {
    assertTrue(parse("{\"result\":{\"id\":\"minecraft:arrow\"}}").isEmpty());
    assertTrue(
        parse(
                "{\"converts\":true,\"modifier\":{\"ingredient\":{\"item\":\"minecraft:white_wool\"}},"
                    + "\"result\":{\"id\":\"minecraft:arrow\"}}")
            .isEmpty());
    assertTrue(
        parse(
                "{\"converts\":true,\"bullet\":{\"ingredient\":{\"item\":\"minecraft:arrow\"},\"count\":2},"
                    + "\"result\":{\"id\":\"minecraft:arrow\"}}")
            .isEmpty());
    final LoadRecipe parsed =
        parse(
                "{\"mode\":\"rifle\",\"bullet\":{\"ingredient\":{\"item\":\"minecraft:arrow\"},\"count\":3},"
                    + "\"result\":{\"id\":\"minecraft:arrow\",\"count\":6}}")
            .orElseThrow();
    assertEquals(Optional.of(LoadMode.RIFLE), parsed.mode());
    assertEquals(3, parsed.bullet().orElseThrow().count());
    assertFalse(parsed.converts());
  }

  private static Optional<LoadRecipe> parse(final String json) {
    return LoadRecipe.CODEC.codec().parse(JsonOps.INSTANCE, JsonParser.parseString(json)).result();
  }
}
