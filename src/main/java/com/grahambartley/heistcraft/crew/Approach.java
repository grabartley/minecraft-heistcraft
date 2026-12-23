package com.grahambartley.heistcraft.crew;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;

public enum Approach implements StringIdentifiable {
  GHOST("ghost"),
  CON("con"),
  LOUD("loud");

  public static final Codec<Approach> CODEC = StringIdentifiable.createCodec(Approach::values);

  private final String id;

  Approach(final String id) {
    this.id = id;
  }

  @Override
  public String asString() {
    return id;
  }
}
