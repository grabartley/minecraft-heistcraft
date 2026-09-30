package com.grahambartley.moredoors.structure;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;

public enum DoorMotion implements StringIdentifiable {
  SWING("swing"),
  SLIDE_TOWARD_FIRST("slide_toward_first"),
  SLIDE_TOWARD_LAST("slide_toward_last");

  public static final Codec<DoorMotion> CODEC = StringIdentifiable.createCodec(DoorMotion::values);

  private final String name;

  DoorMotion(final String name) {
    this.name = name;
  }

  public boolean slides() {
    return this != SWING;
  }

  @Override
  public String asString() {
    return name;
  }
}
