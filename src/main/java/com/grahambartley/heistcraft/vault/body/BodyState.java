package com.grahambartley.heistcraft.vault.body;

import com.grahambartley.heistcraft.vault.heat.HeatSource;

public enum BodyState {
  UP,
  ASLEEP,
  KNOCKED_OUT,
  DEAD;

  public static BodyState alive(final boolean knockedOut, final boolean asleep) {
    if (knockedOut) {
      return KNOCKED_OUT;
    }
    return asleep ? ASLEEP : UP;
  }

  public static BodyState at(final int ordinal) {
    return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : UP;
  }

  public boolean lying() {
    return this != UP;
  }

  public HeatSource foundAs() {
    return this == DEAD ? HeatSource.BODY_FOUND : HeatSource.GUARD_OUT;
  }
}
