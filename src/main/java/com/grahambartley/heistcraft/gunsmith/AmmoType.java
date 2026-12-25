package com.grahambartley.heistcraft.gunsmith;

import java.util.Locale;

public enum AmmoType {
  STANDARD,
  SUBSONIC,
  HOLLOW_POINT,
  ARMOUR_PIERCING,
  RUBBER,
  BREACHING,
  TRACER,
  SILVER;

  public String id() {
    return name().toLowerCase(Locale.ROOT);
  }
}
