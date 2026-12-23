package com.grahambartley.heistcraft.gunsmith.recipe;

import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.ShapelessRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

public record GunsmithingRecipe(
    List<Ingredient> ingredients, Optional<RoundsUsed> rounds, ItemStack result)
    implements Recipe<GunsmithingInput> {

  private static final MapCodec<GunsmithingRecipe> FIELDS =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Ingredient.DISALLOW_EMPTY_CODEC
                          .listOf()
                          .fieldOf("ingredients")
                          .forGetter(GunsmithingRecipe::ingredients),
                      RoundsUsed.CODEC
                          .optionalFieldOf("rounds")
                          .forGetter(GunsmithingRecipe::rounds),
                      ItemStack.VALIDATED_CODEC
                          .fieldOf("result")
                          .forGetter(GunsmithingRecipe::result))
                  .apply(instance, GunsmithingRecipe::new));

  public static final MapCodec<GunsmithingRecipe> CODEC =
      FIELDS.validate(GunsmithingRecipe::fitsTheGrid);

  public static final PacketCodec<RegistryByteBuf, GunsmithingRecipe> PACKET_CODEC =
      PacketCodec.tuple(
          Ingredient.PACKET_CODEC.collect(PacketCodecs.toList()),
          GunsmithingRecipe::ingredients,
          PacketCodecs.optional(RoundsUsed.PACKET_CODEC),
          GunsmithingRecipe::rounds,
          ItemStack.PACKET_CODEC,
          GunsmithingRecipe::result,
          GunsmithingRecipe::new);

  public GunsmithingRecipe {
    ingredients = List.copyOf(ingredients);
    result = result.copy();
  }

  @Override
  public ItemStack result() {
    return result.copy();
  }

  public Optional<BenchBatch> batch(final GunsmithingInput input) {
    final List<Integer> taken = new ArrayList<>(Collections.nCopies(input.getSize(), 0));
    final List<ItemStack> others =
        new ArrayList<>(Collections.nCopies(GunsmithingInput.GRID_SIZE, ItemStack.EMPTY));
    int present = 0;
    for (int slot = 0; slot < input.getSize(); slot++) {
      final ItemStack stack = input.getStackInSlot(slot);
      if (stack.isEmpty()) {
        continue;
      }
      if (isRound(stack)) {
        present += stack.getCount();
      } else {
        others.set(slot, stack);
        taken.set(slot, 1);
      }
    }
    if (!holdsTheIngredients(others)) {
      return Optional.empty();
    }
    if (rounds.isEmpty()) {
      return Optional.of(new BenchBatch(taken, result));
    }
    final int used = rounds.get().taken(present, result.getCount());
    if (used == 0) {
      return Optional.empty();
    }
    takeRounds(input, taken, used);
    return Optional.of(
        new BenchBatch(taken, result.copyWithCount(rounds.get().made(used, result.getCount()))));
  }

  private boolean holdsTheIngredients(final List<ItemStack> stacks) {
    final CraftingRecipeInput grid =
        CraftingRecipeInput.create(
            GunsmithingInput.GRID_WIDTH, GunsmithingInput.GRID_WIDTH, stacks);
    return new ShapelessRecipe("", CraftingRecipeCategory.MISC, result, getIngredients())
        .matches(grid, null);
  }

  private boolean isRound(final ItemStack stack) {
    return rounds.filter(wanted -> wanted.accepts(stack)).isPresent();
  }

  private void takeRounds(final GunsmithingInput input, final List<Integer> taken, final int used) {
    int left = used;
    for (int slot = 0; slot < input.getSize(); slot++) {
      final ItemStack stack = input.getStackInSlot(slot);
      if (isRound(stack)) {
        final int here = Math.min(left, stack.getCount());
        taken.set(slot, here);
        left -= here;
      }
    }
  }

  @Override
  public DefaultedList<Ingredient> getIngredients() {
    final DefaultedList<Ingredient> list = DefaultedList.of();
    list.addAll(ingredients);
    return list;
  }

  @Override
  public boolean matches(final GunsmithingInput input, final World world) {
    return batch(input).isPresent();
  }

  @Override
  public ItemStack craft(
      final GunsmithingInput input, final RegistryWrapper.WrapperLookup registries) {
    return batch(input).map(BenchBatch::output).orElse(ItemStack.EMPTY);
  }

  @Override
  public ItemStack getResult(final RegistryWrapper.WrapperLookup registries) {
    return result();
  }

  @Override
  public boolean fits(final int width, final int height) {
    return true;
  }

  @Override
  public boolean isIgnoredInRecipeBook() {
    return true;
  }

  @Override
  public ItemStack createIcon() {
    return new ItemStack(Gunsmithing.benchItem());
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return Gunsmithing.recipeSerializer();
  }

  @Override
  public RecipeType<?> getType() {
    return Gunsmithing.recipeType();
  }

  private static DataResult<GunsmithingRecipe> fitsTheGrid(final GunsmithingRecipe recipe) {
    if (recipe.ingredients().isEmpty()) {
      return DataResult.error(() -> "A gunsmithing recipe needs at least one ingredient");
    }
    final int slots = recipe.ingredients().size() + (recipe.rounds().isPresent() ? 1 : 0);
    if (slots > GunsmithingInput.GRID_SIZE) {
      return DataResult.error(
          () ->
              "A gunsmithing recipe fills at most "
                  + GunsmithingInput.GRID_SIZE
                  + " slots but this one needs "
                  + slots);
    }
    return DataResult.success(recipe);
  }
}
