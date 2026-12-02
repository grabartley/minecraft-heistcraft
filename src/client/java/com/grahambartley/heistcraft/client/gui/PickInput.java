package com.grahambartley.heistcraft.client.gui;

import com.grahambartley.heistcraft.lock.pick.PickControl;

public final class PickInput {

  private PickControl control = PickControl.RESTING;
  private int pointed = PickControl.RESTING.angle();

  public PickControl control() {
    return control;
  }

  public PickControl aim(final int angle, final boolean held) {
    pointed = PickControl.clampAngle(angle);
    return follow(held);
  }

  public PickControl stepAngle(final int by, final boolean held) {
    return aim(pointed + by, held);
  }

  public PickControl follow(final boolean held) {
    if (!held && !control.turning()) {
      control = new PickControl(pointed, false);
    }
    return control;
  }

  public PickControl press() {
    control = new PickControl(control.angle(), true);
    return control;
  }

  public PickControl release() {
    control = new PickControl(control.angle(), false);
    return control;
  }
}
