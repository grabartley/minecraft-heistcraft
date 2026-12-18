package com.grahambartley.heistcraft.gunsmith.recipe;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeMatcher;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

public record AssembleRecipe(List<Ingredient> parts, Optional<Ingredient> returns, ItemStack result)
    implements GunsmithingRecipe {

  public static final MapCodec<AssembleRecipe> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Ingredient.DISALLOW_EMPTY_CODEC
                          .listOf()
                          .validate(AssembleRecipe::fitsTheGrid)
                          .fieldOf("ingredients")
                          .forGetter(AssembleRecipe::parts),
                      Ingredient.DISALLOW_EMPTY_CODEC
                          .optionalFieldOf("returns")
                          .forGetter(AssembleRecipe::returns),
                      ItemStack.VALIDATED_CODEC.fieldOf("result").forGetter(AssembleRecipe::result))
                  .apply(instance, AssembleRecipe::new));

  public static final PacketCodec<RegistryByteBuf, AssembleRecipe> PACKET_CODEC =
      PacketCodec.tuple(
          Ingredient.PACKET_CODEC.collect(PacketCodecs.toList()),
          AssembleRecipe::parts,
          PacketCodecs.optional(Ingredient.PACKET_CODEC),
          AssembleRecipe::returns,
          ItemStack.PACKET_CODEC,
          AssembleRecipe::result,
          AssembleRecipe::new);

  public AssembleRecipe {
    parts = List.copyOf(parts);
    result = result.copy();
  }

  @Override
  public Kind kind() {
    return Kind.ASSEMBLE;
  }

  @Override
  public ItemStack result() {
    return result.copy();
  }

  @Override
  public DefaultedList<Ingredient> getIngredients() {
    final DefaultedList<Ingredient> list = DefaultedList.of();
    list.addAll(parts);
    return list;
  }

  @Override
  public boolean matches(final GunsmithingInput input, final World world) {
    if (input.kind() != Kind.ASSEMBLE) {
      return false;
    }
    final RecipeMatcher matcher = new RecipeMatcher();
    int filled = 0;
    for (final ItemStack stack : input.stacks()) {
      if (!stack.isEmpty()) {
        filled++;
        matcher.addInput(stack, 1);
      }
    }
    return filled == parts.size() && matcher.match(this, null);
  }

  @Override
  public ItemStack craft(
      final GunsmithingInput input, final RegistryWrapper.WrapperLookup registries) {
    return result();
  }

  @Override
  public DefaultedList<ItemStack> getRemainder(final GunsmithingInput input) {
    final DefaultedList<ItemStack> left = DefaultedList.ofSize(input.getSize(), ItemStack.EMPTY);
    boolean returned = false;
    for (int slot = 0; slot < input.getSize(); slot++) {
      final ItemStack stack = input.getStackInSlot(slot);
      if (stack.isEmpty()) {
        continue;
      }
      if (!returned && returns.isPresent() && returns.get().test(stack)) {
        left.set(slot, stack.copyWithCount(1));
        returned = true;
      } else if (stack.getItem().hasRecipeRemainder()) {
        left.set(slot, new ItemStack(stack.getItem().getRecipeRemainder()));
      }
    }
    return left;
  }

  private static DataResult<List<Ingredient>> fitsTheGrid(final List<Ingredient> parts) {
    if (parts.isEmpty()) {
      return DataResult.error(() -> "An assemble recipe needs at least one ingredient");
    }
    if (parts.size() > GunsmithingInput.GRID_SIZE) {
      return DataResult.error(
          () -> "An assemble recipe takes at most " + GunsmithingInput.GRID_SIZE + " ingredients");
    }
    return DataResult.success(parts);
  }
}
