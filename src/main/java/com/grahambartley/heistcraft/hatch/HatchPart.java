package com.grahambartley.heistcraft.hatch;

import net.minecraft.util.StringIdentifiable;

public enum HatchPart implements StringIdentifiable {
  LEAF("leaf"),
  HINGE("hinge"),
  CONTROLLER("controller");

  private final String name;

  HatchPart(final String name) {
    this.name = name;
  }

  public boolean staysInTheFloor() {
    return this != LEAF;
  }

  @Override
  public String asString() {
    return name;
  }
}
