package com.grahambartley.heistcraft.vault.site;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

final class RenamedField {

  private RenamedField() {}

  static <T> MapCodec<T> of(final Codec<T> codec, final String name, final String savedBefore) {
    return Codec.mapEither(codec.fieldOf(name), codec.fieldOf(savedBefore))
        .xmap(Either::unwrap, Either::left);
  }
}
