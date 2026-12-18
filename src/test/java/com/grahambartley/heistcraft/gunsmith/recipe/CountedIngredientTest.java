package com.grahambartley.heistcraft.gunsmith.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class CountedIngredientTest {

  private static final CountedIngredient TWO_NUGGETS =
      new CountedIngredient(Ingredient.ofItems(Items.IRON_NUGGET), 2);

  @Test
  @DisplayName("accepts any amount of the right item, but never an empty slot")
  void accepts() {
    assertTrue(TWO_NUGGETS.accepts(new ItemStack(Items.IRON_NUGGET)));
    assertFalse(TWO_NUGGETS.accepts(new ItemStack(Items.GOLD_NUGGET, 5)));
    assertFalse(TWO_NUGGETS.accepts(ItemStack.EMPTY));
  }

  @Test
  @DisplayName("tests true only with at least the count")
  void testNeedsCount() {
    assertFalse(TWO_NUGGETS.test(new ItemStack(Items.IRON_NUGGET, 1)));
    assertTrue(TWO_NUGGETS.test(new ItemStack(Items.IRON_NUGGET, 2)));
    assertTrue(TWO_NUGGETS.test(new ItemStack(Items.IRON_NUGGET, 64)));
  }

  @Test
  @DisplayName("count defaults to 1 in JSON")
  void countDefaults() {
    assertEquals(1, parse("{\"ingredient\":{\"item\":\"minecraft:stick\"}}").orElseThrow().count());
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 65, -1})
  @DisplayName("a count outside 1 to 64 is rejected")
  void countRange(final int count) {
    assertTrue(
        parse("{\"ingredient\":{\"item\":\"minecraft:stick\"},\"count\":" + count + "}").isEmpty());
  }

  private static Optional<CountedIngredient> parse(final String json) {
    return CountedIngredient.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).result();
  }

  @ParameterizedTest
  @ValueSource(ints = {0, -1, 65})
  @DisplayName("a count outside 1 to 64 is refused when built in code, as the codec refuses it")
  void refusesACountOutOfRange(final int count) {
    assertThrows(
        IllegalArgumentException.class,
        () -> new CountedIngredient(Ingredient.ofItems(Items.FLINT), count));
  }
}
