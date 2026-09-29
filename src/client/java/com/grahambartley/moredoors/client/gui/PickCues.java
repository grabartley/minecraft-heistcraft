package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.lock.PinFeel;
import java.util.Optional;

public final class PickCues {

  public static final int CREAK_EVERY = 4;
  public static final float SCRAPE_VOLUME = 0.35f;
  public static final float SCRAPE_LOWEST = 0.8f;
  public static final float SCRAPE_RANGE = 0.8f;
  public static final float CREAK_VOLUME = 0.5f;
  public static final float CREAK_LOWEST = 0.5f;
  public static final float CREAK_RANGE = 0.5f;

  private PickCues() {}

  public static Optional<Cue> scrape(
      final PinFeel feel, final int liftBefore, final int liftNow, final float closeness) {
    if (liftNow <= liftBefore || (feel != PinFeel.BINDING && feel != PinFeel.SPRINGY)) {
      return Optional.empty();
    }
    final float pitch =
        feel == PinFeel.BINDING ? SCRAPE_LOWEST + SCRAPE_RANGE * closeness : SCRAPE_LOWEST;
    return Optional.of(new Cue(SCRAPE_VOLUME, pitch));
  }

  public static Optional<Cue> creak(
      final float strainBefore, final float strainNow, final int tick) {
    if (strainNow <= strainBefore || tick % CREAK_EVERY != 0) {
      return Optional.empty();
    }
    return Optional.of(new Cue(CREAK_VOLUME, CREAK_LOWEST + CREAK_RANGE * strainNow));
  }

  public record Cue(float volume, float pitch) {}
}
