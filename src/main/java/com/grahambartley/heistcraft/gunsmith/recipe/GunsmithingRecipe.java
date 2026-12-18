package com.grahambartley.heistcraft.gunsmith.recipe;

import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.StringIdentifiable;

public sealed interface GunsmithingRecipe extends Recipe<GunsmithingInput>
    permits AssembleRecipe, LoadRecipe {

  enum Kind implements StringIdentifiable {
    ASSEMBLE("assemble"),
    LOAD("load");

    public static final Codec<Kind> CODEC = StringIdentifiable.createCodec(Kind::values);
    public static final PacketCodec<ByteBuf, Kind> PACKET_CODEC =
        PacketCodecs.VAR_INT.xmap(index -> values()[index], Kind::ordinal);

    private final String name;

    Kind(final String name) {
      this.name = name;
    }

    @Override
    public String asString() {
      return name;
    }

    MapCodec<? extends GunsmithingRecipe> codec() {
      return this == ASSEMBLE ? AssembleRecipe.CODEC : LoadRecipe.CODEC;
    }

    PacketCodec<RegistryByteBuf, ? extends GunsmithingRecipe> packetCodec() {
      return this == ASSEMBLE ? AssembleRecipe.PACKET_CODEC : LoadRecipe.PACKET_CODEC;
    }
  }

  MapCodec<GunsmithingRecipe> CODEC =
      Kind.CODEC.dispatchMap("tab", GunsmithingRecipe::kind, Kind::codec);

  PacketCodec<RegistryByteBuf, GunsmithingRecipe> PACKET_CODEC =
      Kind.PACKET_CODEC
          .<RegistryByteBuf>cast()
          .dispatch(GunsmithingRecipe::kind, Kind::packetCodec);

  Kind kind();

  ItemStack result();

  @Override
  default ItemStack getResult(final RegistryWrapper.WrapperLookup registries) {
    return result();
  }

  @Override
  default boolean fits(final int width, final int height) {
    return true;
  }

  @Override
  default boolean isIgnoredInRecipeBook() {
    return true;
  }

  @Override
  default ItemStack createIcon() {
    return new ItemStack(Gunsmithing.benchItem());
  }

  @Override
  default RecipeSerializer<?> getSerializer() {
    return Gunsmithing.recipeSerializer();
  }

  @Override
  default RecipeType<?> getType() {
    return Gunsmithing.recipeType();
  }
}
