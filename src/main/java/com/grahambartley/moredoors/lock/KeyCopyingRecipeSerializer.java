package com.grahambartley.moredoors.lock;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.Item;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.registry.Registries;

public class KeyCopyingRecipeSerializer implements RecipeSerializer<KeyCopyingRecipe> {

  public static final String CATEGORY_FIELD = "category";
  public static final String METAL_FIELD = "metal";
  public static final String RESULT_FIELD = "result";

  private static final MapCodec<KeyCopyingRecipe> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      CraftingRecipeCategory.CODEC
                          .fieldOf(CATEGORY_FIELD)
                          .orElse(CraftingRecipeCategory.MISC)
                          .forGetter(KeyCopyingRecipe::getCategory),
                      Ingredient.DISALLOW_EMPTY_CODEC
                          .fieldOf(METAL_FIELD)
                          .forGetter(KeyCopyingRecipe::metal),
                      Registries.ITEM
                          .getCodec()
                          .fieldOf(RESULT_FIELD)
                          .forGetter(recipe -> (Item) recipe.copy()))
                  .apply(instance, KeyCopyingRecipe::new));

  private static final PacketCodec<RegistryByteBuf, KeyCopyingRecipe> PACKET_CODEC =
      PacketCodec.tuple(
          CraftingRecipeCategory.PACKET_CODEC,
          KeyCopyingRecipe::getCategory,
          Ingredient.PACKET_CODEC,
          KeyCopyingRecipe::metal,
          PacketCodecs.registryValue(net.minecraft.registry.RegistryKeys.ITEM),
          recipe -> (Item) recipe.copy(),
          KeyCopyingRecipe::new);

  @Override
  public MapCodec<KeyCopyingRecipe> codec() {
    return CODEC;
  }

  @Override
  public PacketCodec<RegistryByteBuf, KeyCopyingRecipe> packetCodec() {
    return PACKET_CODEC;
  }
}
