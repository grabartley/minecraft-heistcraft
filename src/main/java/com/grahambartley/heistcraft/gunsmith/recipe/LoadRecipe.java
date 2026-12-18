package com.grahambartley.heistcraft.gunsmith.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

public record LoadRecipe(
    Optional<LoadMode> mode,
    Optional<CountedIngredient> casing,
    Optional<CountedIngredient> powder,
    Optional<CountedIngredient> bullet,
    Optional<CountedIngredient> modifier,
    boolean converts,
    ItemStack result)
    implements GunsmithingRecipe {

  private static final MapCodec<LoadRecipe> FIELDS =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      LoadMode.CODEC.optionalFieldOf("mode").forGetter(LoadRecipe::mode),
                      CountedIngredient.CODEC
                          .optionalFieldOf("casing")
                          .forGetter(LoadRecipe::casing),
                      CountedIngredient.CODEC
                          .optionalFieldOf("powder")
                          .forGetter(LoadRecipe::powder),
                      CountedIngredient.CODEC
                          .optionalFieldOf("bullet")
                          .forGetter(LoadRecipe::bullet),
                      CountedIngredient.CODEC
                          .optionalFieldOf("modifier")
                          .forGetter(LoadRecipe::modifier),
                      Codec.BOOL.optionalFieldOf("converts", false).forGetter(LoadRecipe::converts),
                      ItemStack.VALIDATED_CODEC.fieldOf("result").forGetter(LoadRecipe::result))
                  .apply(instance, LoadRecipe::new));

  public static final MapCodec<LoadRecipe> CODEC = FIELDS.validate(LoadRecipe::checked);

  private static final PacketCodec<RegistryByteBuf, Optional<CountedIngredient>> SLOT_CODEC =
      PacketCodecs.optional(CountedIngredient.PACKET_CODEC);
  private static final PacketCodec<RegistryByteBuf, Optional<LoadMode>> MODE_CODEC =
      PacketCodecs.optional(LoadMode.PACKET_CODEC.cast());

  public static final PacketCodec<RegistryByteBuf, LoadRecipe> PACKET_CODEC =
      PacketCodec.of(LoadRecipe::write, LoadRecipe::read);

  public LoadRecipe {
    result = result.copy();
  }

  @Override
  public Kind kind() {
    return Kind.LOAD;
  }

  @Override
  public ItemStack result() {
    return result.copy();
  }

  public List<Optional<CountedIngredient>> slots() {
    return List.of(casing, powder, bullet, modifier);
  }

  @Override
  public DefaultedList<Ingredient> getIngredients() {
    final DefaultedList<Ingredient> list = DefaultedList.of();
    for (final Optional<CountedIngredient> slot : slots()) {
      list.add(slot.map(CountedIngredient::ingredient).orElse(Ingredient.EMPTY));
    }
    return list;
  }

  @Override
  public boolean matches(final GunsmithingInput input, final World world) {
    return batch(input).isPresent();
  }

  @Override
  public ItemStack craft(
      final GunsmithingInput input, final RegistryWrapper.WrapperLookup registries) {
    return batch(input).map(LoadBatch::output).orElse(ItemStack.EMPTY);
  }

  public Optional<LoadBatch> batch(final GunsmithingInput input) {
    if (input.kind() != Kind.LOAD || mode.filter(wanted -> wanted != input.mode()).isPresent()) {
      return Optional.empty();
    }
    final List<Optional<CountedIngredient>> wanted = slots();
    for (int slot = 0; slot < GunsmithingInput.LOAD_SIZE; slot++) {
      final ItemStack stack = input.getStackInSlot(slot);
      final Optional<CountedIngredient> want = wanted.get(slot);
      final boolean fits = want.map(ingredient -> ingredient.test(stack)).orElse(stack.isEmpty());
      if (!fits) {
        return Optional.empty();
      }
    }
    final int made =
        converts
            ? Math.min(input.getStackInSlot(GunsmithingInput.BULLET).getCount(), result.getCount())
            : result.getCount();
    final List<Integer> taken = new ArrayList<>();
    for (int slot = 0; slot < GunsmithingInput.LOAD_SIZE; slot++) {
      final int each = wanted.get(slot).map(CountedIngredient::count).orElse(0);
      taken.add(converts && slot == GunsmithingInput.BULLET ? made : each);
    }
    return Optional.of(new LoadBatch(taken, result.copyWithCount(made)));
  }

  private void write(final RegistryByteBuf buf) {
    MODE_CODEC.encode(buf, mode);
    for (final Optional<CountedIngredient> slot : slots()) {
      SLOT_CODEC.encode(buf, slot);
    }
    PacketCodecs.BOOL.encode(buf, converts);
    ItemStack.PACKET_CODEC.encode(buf, result);
  }

  private static LoadRecipe read(final RegistryByteBuf buf) {
    return new LoadRecipe(
        MODE_CODEC.decode(buf),
        SLOT_CODEC.decode(buf),
        SLOT_CODEC.decode(buf),
        SLOT_CODEC.decode(buf),
        SLOT_CODEC.decode(buf),
        PacketCodecs.BOOL.decode(buf),
        ItemStack.PACKET_CODEC.decode(buf));
  }

  private static DataResult<LoadRecipe> checked(final LoadRecipe recipe) {
    if (recipe.slots().stream().allMatch(Optional::isEmpty)) {
      return DataResult.error(() -> "A load recipe needs at least one filled slot");
    }
    if (recipe.converts() && (recipe.bullet().isEmpty() || recipe.bullet().get().count() != 1)) {
      return DataResult.error(
          () -> "A load recipe that converts rounds takes them one at a time in its bullet slot");
    }
    return DataResult.success(recipe);
  }
}
