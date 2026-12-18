package com.grahambartley.heistcraft.crew;

import java.util.Locale;

public enum CrewState {
  FINE,
  OUT;

  public static CrewState of(
      final boolean online, final boolean alive, final boolean sharesViewersStructure) {
    return online && alive && sharesViewersStructure ? FINE : OUT;
  }

  public String key() {
    return name().toLowerCase(Locale.ROOT);
  }
}
