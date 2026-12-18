package com.grahambartley.heistcraft.gunsmith.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.util.collection.DefaultedList;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class AssembleRecipeTest {

  private static final AssembleRecipe FRAME =
      new AssembleRecipe(
          List.of(
              Ingredient.ofItems(Items.IRON_INGOT),
              Ingredient.ofItems(Items.IRON_INGOT),
              Ingredient.ofItems(Items.STICK)),
          Optional.empty(),
          new ItemStack(Items.IRON_BARS));

  private static final AssembleRecipe RETURNING =
      new AssembleRecipe(
          List.of(
              Ingredient.ofItems(Items.CROSSBOW),
              Ingredient.ofItems(Items.IRON_INGOT),
              Ingredient.ofItems(Items.IRON_INGOT)),
          Optional.of(Ingredient.ofItems(Items.CROSSBOW)),
          new ItemStack(Items.ARROW));

  private static GunsmithingInput grid(final Object... cells) {
    final List<ItemStack> stacks = new ArrayList<>();
    for (final Object cell : cells) {
      stacks.add(cell instanceof ItemStack stack ? stack : new ItemStack((Item) cell));
    }
    while (stacks.size() < GunsmithingInput.GRID_SIZE) {
      stacks.add(ItemStack.EMPTY);
    }
    return GunsmithingInput.assemble(stacks);
  }

  @Test
  @DisplayName("the parts match in any arrangement, gaps included")
  void matchesShapeless() {
    assertTrue(FRAME.matches(grid(Items.IRON_INGOT, Items.IRON_INGOT, Items.STICK), null));
    assertTrue(
        FRAME.matches(
            grid(ItemStack.EMPTY, Items.STICK, ItemStack.EMPTY, Items.IRON_INGOT, Items.IRON_INGOT),
            null));
  }

  @Test
  @DisplayName("a stack of several counts as one part, so a 64-stack is still one ingot")
  void stackCountsOnce() {
    assertTrue(
        FRAME.matches(
            grid(
                new ItemStack(Items.IRON_INGOT, 64),
                new ItemStack(Items.IRON_INGOT, 3),
                Items.STICK),
            null));
    assertFalse(FRAME.matches(grid(new ItemStack(Items.IRON_INGOT, 2), Items.STICK), null));
  }

  @Test
  @DisplayName("a missing part, an extra part or a wrong part makes nothing")
  void wrongGrids() {
    assertFalse(FRAME.matches(grid(Items.IRON_INGOT, Items.STICK), null));
    assertFalse(
        FRAME.matches(grid(Items.IRON_INGOT, Items.IRON_INGOT, Items.STICK, Items.STICK), null));
    assertFalse(FRAME.matches(grid(Items.IRON_INGOT, Items.GOLD_INGOT, Items.STICK), null));
    assertFalse(FRAME.matches(grid(), null));
  }

  @Test
  @DisplayName("a load input never matches an assemble recipe")
  void loadInputNeverMatches() {
    final List<ItemStack> stacks =
        List.of(
            new ItemStack(Items.IRON_INGOT),
            new ItemStack(Items.IRON_INGOT),
            new ItemStack(Items.STICK));
    assertFalse(FRAME.matches(GunsmithingInput.load(stacks, LoadMode.PISTOL), null));
  }

  @Test
  @DisplayName("crafting gives a fresh copy of the result each time")
  void craftCopiesResult() {
    final ItemStack first =
        FRAME.craft(grid(Items.IRON_INGOT, Items.IRON_INGOT, Items.STICK), null);
    first.setCount(0);
    assertEquals(1, FRAME.result().getCount());
    assertEquals(Items.IRON_BARS, FRAME.getResult(null).getItem());
  }

  @Test
  @DisplayName("the returned item comes back once, in the slot it sat in, as one item")
  void returnsTheGun() {
    final GunsmithingInput input =
        grid(ItemStack.EMPTY, Items.IRON_INGOT, Items.CROSSBOW, Items.IRON_INGOT);
    final DefaultedList<ItemStack> left = RETURNING.getRemainder(input);
    assertEquals(Items.CROSSBOW, left.get(2).getItem());
    assertEquals(1, left.get(2).getCount());
    assertTrue(left.get(1).isEmpty());
    assertTrue(left.get(3).isEmpty());
  }

  @Test
  @DisplayName("without a returned item only vanilla remainders come back, like a bucket")
  void vanillaRemainders() {
    final AssembleRecipe bucketed =
        new AssembleRecipe(
            List.of(Ingredient.ofItems(Items.WATER_BUCKET)),
            Optional.empty(),
            new ItemStack(Items.ICE));
    final DefaultedList<ItemStack> left = bucketed.getRemainder(grid(Items.WATER_BUCKET));
    assertEquals(Items.BUCKET, left.get(0).getItem());
    assertTrue(
        FRAME.getRemainder(grid(Items.IRON_INGOT, Items.IRON_INGOT, Items.STICK)).stream()
            .allMatch(ItemStack::isEmpty));
  }

  @Test
  @DisplayName("the ingredient list is the parts in order")
  void ingredients() {
    assertEquals(FRAME.parts(), List.copyOf(FRAME.getIngredients()));
    assertEquals(GunsmithingRecipe.Kind.ASSEMBLE, FRAME.kind());
  }

  @Test
  @DisplayName("the codec rejects an empty ingredient list and one too big for the grid")
  void codecLimits() {
    final String ten =
        "{\"ingredients\":["
            + String.join(",", java.util.Collections.nCopies(10, "{\"item\":\"minecraft:stick\"}"))
            + "],\"result\":{\"id\":\"minecraft:stick\"}}";
    final String none = "{\"ingredients\":[],\"result\":{\"id\":\"minecraft:stick\"}}";
    final String nine =
        "{\"ingredients\":["
            + String.join(",", java.util.Collections.nCopies(9, "{\"item\":\"minecraft:stick\"}"))
            + "],\"result\":{\"id\":\"minecraft:stick\"}}";
    assertTrue(parse(ten).isEmpty());
    assertTrue(parse(none).isEmpty());
    assertEquals(9, parse(nine).orElseThrow().parts().size());
  }

  private static Optional<AssembleRecipe> parse(final String json) {
    return AssembleRecipe.CODEC
        .codec()
        .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
        .result();
  }
}
