package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.lock.PickControl;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;

public final class PickInput {

  public static final double DRAG_PER_LIFT = 2.0;

  private final int pins;
  private PickControl control = PickControl.RESTING;
  private double pressedAt = Double.NaN;
  private int pointedAt = -1;

  public PickInput(final int pins) {
    this.pins = Math.clamp(pins, PuzzleDifficulty.FEWEST_PINS, PuzzleDifficulty.MOST_PINS);
  }

  public PickControl control() {
    return control;
  }

  public boolean isDragging() {
    return !Double.isNaN(pressedAt);
  }

  public PickControl hover(final int pin) {
    final int pointed = onPin(pin);
    if (pointed == pointedAt || isDragging() || control.isLifting()) {
      return control;
    }
    pointedAt = pointed;
    return change(pointed, control.tension(), 0);
  }

  public PickControl press(final double mouseY) {
    pressedAt = mouseY;
    return control;
  }

  public PickControl drag(final double mouseY) {
    if (!isDragging()) {
      return control;
    }
    final int lift = (int) Math.floor((pressedAt - mouseY) / DRAG_PER_LIFT);
    return change(control.pin(), control.tension(), lift);
  }

  public PickControl release() {
    pressedAt = Double.NaN;
    return change(control.pin(), control.tension(), 0);
  }

  public PickControl stepPin(final int by) {
    return change(onPin(control.pin() + by), control.tension(), 0);
  }

  public PickControl stepTension(final int by) {
    return change(control.pin(), control.tension() + by, control.lift());
  }

  public PickControl stepLift(final int by) {
    return change(control.pin(), control.tension(), control.lift() + by);
  }

  private int onPin(final int pin) {
    return Math.clamp(pin, 0, pins - 1);
  }

  private PickControl change(final int pin, final int tension, final int lift) {
    control = new PickControl(pin, tension, lift);
    return control;
  }
}
