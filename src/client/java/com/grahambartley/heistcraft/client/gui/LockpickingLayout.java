package com.grahambartley.heistcraft.client.gui;

import com.grahambartley.heistcraft.lock.pick.PickControl;

public final class LockpickingLayout {

  public static final int PANEL_WIDTH = 176;
  public static final int PANEL_HEIGHT = 166;
  public static final int WELL_LEFT = 8;
  public static final int WELL_TOP = 18;
  public static final int WELL_RIGHT = 168;
  public static final int WELL_BOTTOM = 122;
  public static final int LOCK_X = 88;
  public static final int LOCK_Y = 70;
  public static final int WRENCH_X = -7;
  public static final int WRENCH_Y = 2;
  public static final int PICK_SEAT_X = 23;
  public static final int PICK_SEAT_Y = 10;
  public static final float PICK_LEAN = 110.9f;
  public static final int BROKEN_TIP_Y = -24;
  public static final int BROKEN_STUB_Y = 32;
  public static final int TRACK_X = 12;
  public static final int TRACK_Y = 126;
  public static final int FRAME_X = 11;
  public static final int FRAME_Y = 138;
  public static final int READOUT_X = 48;
  public static final int READOUT_Y = 146;
  public static final int CONDITION_X = 151;
  public static final int CONDITION_Y = 142;
  public static final int HINT_Y = -12;
  public static final int PICKS_RIGHT = PANEL_WIDTH - 8;
  public static final int PICKS_Y = 6;
  public static final float MOST_SHUDDER = 1.5f;

  private LockpickingLayout() {}

  public static int angleAt(final double localX, final double localY) {
    final double across = localX - LOCK_X;
    final double above = Math.max(LOCK_Y - localY, 0.0);
    final double angle = Math.toDegrees(Math.atan2(above, across));
    return (int) Math.clamp(Math.round(angle), 0, PickControl.ANGLE_TOP);
  }

  public static float pickRotation(final int angle, final float shudder) {
    return -angle - PICK_LEAN + shudder;
  }

  public static float shudder(final float strain, final int tick) {
    final float size = Math.clamp(strain, 0.0f, 1.0f) * MOST_SHUDDER;
    return (tick & 1) == 0 ? size : -size;
  }

  public static int strainWidth(final float strain) {
    return Math.round(
        Math.clamp(strain, 0.0f, 1.0f) * LockpickingSheet.TOLERANCE_FILL.region().width());
  }
}
