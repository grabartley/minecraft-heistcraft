package com.grahambartley.heistcraft.lock;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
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
import net.minecraft.registry.RegistryKeys;

public class KeyCopyingRecipeSerializer implements RecipeSerializer<KeyCopyingRecipe> {

  public static final String CATEGORY_FIELD = "category";
  public static final String METAL_FIELD = "metal";
  public static final String RESULT_FIELD = "result";

  private static final Codec<KeyItem> KEY_CODEC =
      Registries.ITEM.getCodec().comapFlatMap(KeyCopyingRecipeSerializer::asKey, item -> item);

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
                      KEY_CODEC.fieldOf(RESULT_FIELD).forGetter(KeyCopyingRecipe::result))
                  .apply(instance, KeyCopyingRecipe::new));

  private static final PacketCodec<RegistryByteBuf, KeyCopyingRecipe> PACKET_CODEC =
      PacketCodec.tuple(
          CraftingRecipeCategory.PACKET_CODEC,
          KeyCopyingRecipe::getCategory,
          Ingredient.PACKET_CODEC,
          KeyCopyingRecipe::metal,
          PacketCodecs.registryValue(RegistryKeys.ITEM)
              .xmap(KeyCopyingRecipeSerializer::keyOrThrow, item -> item),
          KeyCopyingRecipe::result,
          KeyCopyingRecipe::new);

  private static KeyItem keyOrThrow(final Item item) {
    return asKey(item).getOrThrow(IllegalArgumentException::new);
  }

  private static DataResult<KeyItem> asKey(final Item item) {
    return item instanceof KeyItem key
        ? DataResult.success(key)
        : DataResult.error(() -> "Key copying can only produce a key, not " + item);
  }

  @Override
  public MapCodec<KeyCopyingRecipe> codec() {
    return CODEC;
  }

  @Override
  public PacketCodec<RegistryByteBuf, KeyCopyingRecipe> packetCodec() {
    return PACKET_CODEC;
  }
}
