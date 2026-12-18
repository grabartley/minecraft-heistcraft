package com.grahambartley.heistcraft.gunsmith.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;

public record CountedIngredient(Ingredient ingredient, int count) {

  public static final int MOST = 64;

  public static final Codec<CountedIngredient> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Ingredient.DISALLOW_EMPTY_CODEC
                          .fieldOf("ingredient")
                          .forGetter(CountedIngredient::ingredient),
                      Codec.intRange(1, MOST)
                          .optionalFieldOf("count", 1)
                          .forGetter(CountedIngredient::count))
                  .apply(instance, CountedIngredient::new));

  public static final PacketCodec<RegistryByteBuf, CountedIngredient> PACKET_CODEC =
      PacketCodec.tuple(
          Ingredient.PACKET_CODEC,
          CountedIngredient::ingredient,
          PacketCodecs.VAR_INT,
          CountedIngredient::count,
          CountedIngredient::new);

  public CountedIngredient {
    Objects.requireNonNull(ingredient, "ingredient");
    if (count < 1 || count > MOST) {
      throw new IllegalArgumentException(
          "Ingredient count must be between 1 and " + MOST + " but was " + count);
    }
  }

  public boolean accepts(final ItemStack stack) {
    return !stack.isEmpty() && ingredient.test(stack);
  }

  public boolean test(final ItemStack stack) {
    return accepts(stack) && stack.getCount() >= count;
  }
}
