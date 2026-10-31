package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.lock.PickControl;

public final class PickInput {

  private PickControl control = PickControl.RESTING;

  public PickControl control() {
    return control;
  }

  public PickControl aim(final int angle) {
    if (!control.turning()) {
      control = new PickControl(angle, false);
    }
    return control;
  }

  public PickControl stepAngle(final int by) {
    return aim(control.angle() + by);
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
