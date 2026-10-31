package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.lock.PickControl;

public final class PickInput {

  private PickControl control = PickControl.RESTING;
  private int pointed = PickControl.RESTING.angle();

  public PickControl control() {
    return control;
  }

  public PickControl aim(final int angle, final boolean held) {
    pointed = new PickControl(angle, false).angle();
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
