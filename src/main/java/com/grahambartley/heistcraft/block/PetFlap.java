package com.grahambartley.heistcraft.block;

import net.minecraft.util.StringIdentifiable;

public enum PetFlap implements StringIdentifiable {
  NONE("none"),
  SHUT("shut"),
  FORWARD("forward"),
  BACK("back");

  private final String name;

  PetFlap(final String name) {
    this.name = name;
  }

  public boolean isFlap() {
    return this != NONE;
  }

  public boolean isSwinging() {
    return this == FORWARD || this == BACK;
  }

  public static PetFlap swingingWith(final double alongFacing) {
    return alongFacing >= 0 ? FORWARD : BACK;
  }

  @Override
  public String asString() {
    return name;
  }
}
