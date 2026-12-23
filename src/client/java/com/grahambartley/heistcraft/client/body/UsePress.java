package com.grahambartley.heistcraft.client.body;

final class UsePress {

  private boolean spent;
  private boolean carrying;

  void observe(final boolean nowCarrying, final boolean down) {
    spent = down && (spent || nowCarrying != carrying);
    carrying = nowCarrying;
  }

  void spend() {
    spent = true;
  }

  boolean spent() {
    return spent;
  }
}
