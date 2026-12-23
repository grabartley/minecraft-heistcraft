package com.grahambartley.heistcraft.gunsmith.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;

public record RoundsUsed(Ingredient ingredient, Optional<Integer> count) {

  public static final int MOST = 64;

  public static final Codec<RoundsUsed> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Ingredient.DISALLOW_EMPTY_CODEC
                          .fieldOf("ingredient")
                          .forGetter(RoundsUsed::ingredient),
                      Codec.intRange(1, MOST).optionalFieldOf("count").forGetter(RoundsUsed::count))
                  .apply(instance, RoundsUsed::new));

  public static final PacketCodec<RegistryByteBuf, RoundsUsed> PACKET_CODEC =
      PacketCodec.tuple(
          Ingredient.PACKET_CODEC,
          RoundsUsed::ingredient,
          PacketCodecs.optional(PacketCodecs.VAR_INT),
          RoundsUsed::count,
          RoundsUsed::new);

  public RoundsUsed {
    Objects.requireNonNull(ingredient, "ingredient");
    if (count.filter(fixed -> fixed < 1 || fixed > MOST).isPresent()) {
      throw new IllegalArgumentException(
          "Round count must be between 1 and " + MOST + " but was " + count.get());
    }
  }

  public boolean accepts(final ItemStack stack) {
    return !stack.isEmpty() && ingredient.test(stack);
  }

  public int taken(final int present, final int most) {
    return count.map(fixed -> present >= fixed ? fixed : 0).orElse(Math.min(present, most));
  }

  public int made(final int taken, final int most) {
    return count.isPresent() ? most : taken;
  }
}
