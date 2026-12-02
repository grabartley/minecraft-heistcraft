package com.grahambartley.heistcraft.client.gui.heat;

import com.grahambartley.heistcraft.vault.heat.HeatSource;

public record HeatRiseLine(HeatSource source, int rise, long shownAt) {

  public static final int SHOWN_TICKS = 80;
  public static final int FADE_TICKS = 20;

  public HeatRiseLine plus(final int more, final long now) {
    return new HeatRiseLine(source, rise + more, now);
  }

  public boolean goneBy(final long now) {
    return now - shownAt >= SHOWN_TICKS;
  }

  public double opacityAt(final double now) {
    final double left = shownAt + SHOWN_TICKS - now;
    return Math.max(0.0, Math.min(1.0, left / FADE_TICKS));
  }
}
