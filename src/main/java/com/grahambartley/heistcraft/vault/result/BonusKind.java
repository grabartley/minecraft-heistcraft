package com.grahambartley.heistcraft.vault.result;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;

public enum BonusKind implements StringIdentifiable {
  PLAN("plan");

  public static final Codec<BonusKind> CODEC = StringIdentifiable.createCodec(BonusKind::values);

  private final String id;

  BonusKind(final String id) {
    this.id = id;
  }

  @Override
  public String asString() {
    return id;
  }
}
