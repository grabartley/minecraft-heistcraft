package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.lock.PuzzleDifficulty;

public final class LockpickingLayout {

  public static final int PANEL_WIDTH = 176;
  public static final int PANEL_HEIGHT = 166;
  public static final int KEYWAY_X = 56;
  public static final int KEYWAY_Y = 26;
  public static final int KEYWAY_MARGIN = 2;
  public static final int WIDEST_PIN_SPACING = 11;
  public static final int PIN_Y = 32;
  public static final int TRACK_X = 12;
  public static final int TRACK_Y = 97;
  public static final int PICK_TIP_X = 29;
  public static final int PICK_TIP_Y = 4;
  public static final int WRENCH_X = 124;
  public static final int WRENCH_Y = 38;
  public static final int FRAME_X = 14;
  public static final int FRAME_Y = 117;
  public static final int FEEL_X = 52;
  public static final int FEEL_Y = 115;
  public static final int READOUT_X = 80;
  public static final int READOUT_Y = 118;
  public static final int READOUT_LINE = 10;
  public static final int PINS_X = 13;
  public static final int PINS_Y = 147;
  public static final int HINT_Y = -12;
  public static final int WINDOW_LEFT = 7;
  public static final int WINDOW_TOP = 21;
  public static final int WINDOW_RIGHT = 167;
  public static final int WINDOW_BOTTOM = 87;

  public static final int CONDITION_X = 148;
  public static final int CONDITION_Y = 142;
  public static final int PIN_TRAVEL = 6;
  public static final float JITTER_FROM = 0.5f;
  public static final float MOST_TURN = 42.0f;
  public static final float SEIZED_SHUDDER = 2.0f;
  public static final float MOST_BEND = 12.0f;

  private LockpickingLayout() {}

  public static int pinSpacing(final int pins) {
    if (pins <= 1) {
      return WIDEST_PIN_SPACING;
    }
    final int room =
        LockpickingSheet.KEYWAY.region().width()
            - KEYWAY_MARGIN * 2
            - LockpickingSheet.PIN_UP.region().width();
    return Math.min(WIDEST_PIN_SPACING, room / (pins - 1));
  }

  public static int pinX(final int pin, final int pins) {
    final int span =
        pinSpacing(pins) * Math.max(pins - 1, 0) + LockpickingSheet.PIN_UP.region().width();
    final int first = KEYWAY_X + (LockpickingSheet.KEYWAY.region().width() - span) / 2;
    return first + pin * pinSpacing(pins);
  }

  public static int pinAt(final double localX, final int pins) {
    final double halfPin = LockpickingSheet.PIN_UP.region().width() / 2.0;
    final double fromFirst = localX - pinX(0, pins) - halfPin;
    return (int) Math.clamp(Math.round(fromFirst / pinSpacing(pins)), 0, Math.max(pins - 1, 0));
  }

  public static int pinRise(final int lift) {
    final int clamped = (int) Math.clamp((long) lift, 0, PuzzleDifficulty.LIFT_TOP);
    return Math.round((float) clamped * PIN_TRAVEL / PuzzleDifficulty.LIFT_TOP);
  }

  public static int jitter(final float closeness, final int tick) {
    if (closeness < JITTER_FROM) {
      return 0;
    }
    return (tick & 1) == 0 ? 1 : -1;
  }

  public static float wrenchTurn(final int tension, final boolean seized, final int tick) {
    final float shudder = seized ? ((tick & 1) == 0 ? SEIZED_SHUDDER : -SEIZED_SHUDDER) : 0.0f;
    return Math.clamp(tension, 0, PuzzleDifficulty.MOST_TENSION)
            * MOST_TURN
            / PuzzleDifficulty.MOST_TENSION
        + shudder;
  }

  public static int strainWidth(final float strain) {
    return Math.round(
        Math.clamp(strain, 0.0f, 1.0f) * LockpickingSheet.TOLERANCE_FILL.region().width());
  }

  public static float pickBend(final float strain) {
    return -Math.clamp(strain, 0.0f, 1.0f) * MOST_BEND;
  }

  public static int pickLeft(final int pin, final int pins) {
    return pinX(pin, pins) + LockpickingSheet.PIN_UP.region().width() / 2 - PICK_TIP_X;
  }

  public static int pickTop(final int lift) {
    return PIN_Y + LockpickingSheet.PIN_UP.region().height() - pinRise(lift) - PICK_TIP_Y;
  }
}
