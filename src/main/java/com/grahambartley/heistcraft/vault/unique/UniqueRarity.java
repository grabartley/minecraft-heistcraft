package com.grahambartley.heistcraft.vault.unique;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;

public enum UniqueRarity implements StringIdentifiable {
  COMMON("common", 60),
  UNCOMMON("uncommon", 30),
  RARE("rare", 10);

  static final Codec<UniqueRarity> CODEC = StringIdentifiable.createCodec(UniqueRarity::values);

  private final String id;
  private final int weight;

  UniqueRarity(final String id, final int weight) {
    this.id = id;
    this.weight = weight;
  }

  public int weight() {
    return weight;
  }

  @Override
  public String asString() {
    return id;
  }
}
