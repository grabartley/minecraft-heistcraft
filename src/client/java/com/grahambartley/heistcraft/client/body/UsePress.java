package com.grahambartley.heistcraft.client.body;

public final class UsePress {

  private boolean spent;
  private boolean carrying;

  public void observe(final boolean nowCarrying, final boolean down) {
    spent = down && (spent || nowCarrying != carrying);
    carrying = nowCarrying;
  }

  public void spend() {
    spent = true;
  }

  public boolean spent() {
    return spent;
  }
}
