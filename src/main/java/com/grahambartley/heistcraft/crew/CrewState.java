package com.grahambartley.heistcraft.crew;

import java.util.Locale;

public enum CrewState {
  FINE,
  DOWNED,
  OUT;

  public static CrewState of(
      final boolean online,
      final boolean alive,
      final boolean sharesViewersStructure,
      final boolean downed) {
    if (!online || !alive || !sharesViewersStructure) {
      return OUT;
    }
    return downed ? DOWNED : FINE;
  }

  public String key() {
    return name().toLowerCase(Locale.ROOT);
  }
}
