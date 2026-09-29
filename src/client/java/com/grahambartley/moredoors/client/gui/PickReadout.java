package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.lock.PinFeel;
import java.util.Locale;
import java.util.Optional;

public final class PickReadout {

  public static final String TENSION_KEY = "more-doors.screen.lockpicking.tension";
  public static final String PINS_KEY = "more-doors.screen.lockpicking.pins";
  public static final String HINT_KEY = "more-doors.screen.lockpicking.hint";
  public static final String SEIZED_HINT_KEY = "more-doors.screen.lockpicking.hint.seized";
  public static final String OVERSET_HINT_KEY = "more-doors.screen.lockpicking.hint.overset";
  public static final String FEEL_KEY_PREFIX = "more-doors.screen.lockpicking.feel.";

  private PickReadout() {}

  public static String feelKey(final PinFeel feel) {
    return FEEL_KEY_PREFIX + feel.name().toLowerCase(Locale.ROOT);
  }

  public static String hintKey(final PinFeel feel) {
    return switch (feel) {
      case SEIZED -> SEIZED_HINT_KEY;
      case OVERSET -> OVERSET_HINT_KEY;
      case SPRINGY, BINDING, SET -> HINT_KEY;
    };
  }

  public static Optional<LockpickingSheet> feelIcon(final PinFeel feel) {
    return switch (feel) {
      case BINDING -> Optional.of(LockpickingSheet.BINDING);
      case SET -> Optional.of(LockpickingSheet.SET);
      case OVERSET, SEIZED -> Optional.of(LockpickingSheet.FAILED);
      case SPRINGY -> Optional.empty();
    };
  }
}
