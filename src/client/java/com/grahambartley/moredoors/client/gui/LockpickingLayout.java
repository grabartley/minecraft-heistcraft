package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.lock.PinFeel;

public final class LockpickingLayout {

  public static final int PANEL_WIDTH = 176;
  public static final int PANEL_HEIGHT = 166;
  public static final int KEYWAY_X = 56;
  public static final int KEYWAY_Y = 26;
  public static final int FIRST_PIN_X = 62;
  public static final int PIN_SPACING = 11;
  public static final int PIN_Y = 32;
  public static final int TRACK_X = 12;
  public static final int TRACK_Y = 97;
  public static final int PICK_Y = 34;
  public static final int WRENCH_X = 124;
  public static final int WRENCH_Y = 38;
  public static final int FRAME_X = 14;
  public static final int FRAME_Y = 117;

  public static final int CONDITION_X = 148;
  public static final int CONDITION_Y = 142;
  public static final int PIN_TRAVEL = 6;
  public static final float COLD_TURN = 4.0f;
  public static final float WARM_TURN = 18.0f;
  public static final float BINDING_TURN = 42.0f;

  private LockpickingLayout() {}

  public static int pinRise(final float settle) {
    return Math.round(Math.clamp(settle, 0.0f, 1.0f) * PIN_TRAVEL);
  }

  public static float wrenchTurn(final PinFeel feel) {
    return switch (feel) {
      case COLD -> COLD_TURN;
      case WARM -> WARM_TURN;
      case BINDING -> BINDING_TURN;
    };
  }

  public static int holdWidth(final float settle) {
    return Math.round(
        Math.clamp(settle, 0.0f, 1.0f) * LockpickingSheet.TOLERANCE_FILL.region().width());
  }

  public static int pinX(final int pin) {
    return FIRST_PIN_X + pin * PIN_SPACING;
  }

  public static int pickLeft(final int pixel, final int panelLeft, final int pickWidth) {
    final int centred = pixel - pickWidth / 2;
    return Math.clamp((long) centred, panelLeft, panelLeft + PANEL_WIDTH - pickWidth);
  }
}
