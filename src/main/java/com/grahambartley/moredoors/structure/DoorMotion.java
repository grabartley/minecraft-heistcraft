package com.grahambartley.moredoors.structure;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;

public enum DoorMotion implements StringIdentifiable {
  SWING("swing"),
  SLIDE_TOWARD_FIRST("slide_toward_first"),
  SLIDE_TOWARD_LAST("slide_toward_last"),
  RISE("rise"),
  PART("part"),
  LOWER("lower");

  public static final Codec<DoorMotion> CODEC = StringIdentifiable.createCodec(DoorMotion::values);

  private final String name;

  DoorMotion(final String name) {
    this.name = name;
  }

  public boolean slides() {
    return this != SWING && this != LOWER;
  }

  public boolean lowers() {
    return this == LOWER;
  }

  public boolean neverSplits() {
    return this != SWING;
  }

  public boolean slidesSideways() {
    return this == SLIDE_TOWARD_FIRST || this == SLIDE_TOWARD_LAST;
  }

  public boolean rises() {
    return this == RISE;
  }

  public boolean parts() {
    return this == PART;
  }

  @Override
  public String asString() {
    return name;
  }
}
