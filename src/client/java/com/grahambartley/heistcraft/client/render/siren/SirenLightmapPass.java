package com.grahambartley.heistcraft.client.render.siren;

import java.util.function.DoubleUnaryOperator;

public final class SirenLightmapPass {

  private boolean worldDrawn;

  public double strength(final double worldTicks, final DoubleUnaryOperator room) {
    return worldDrawn ? 0.0 : room.applyAsDouble(worldTicks);
  }

  public void afterWorld(final boolean tinting, final Runnable redraw) {
    if (!tinting) {
      return;
    }
    worldDrawn = true;
    redraw.run();
    worldDrawn = false;
  }
}
