package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.lock.PuzzleDifficulty;

public record PickTrack(int left, int width) {

  public static final int KEYWAY_LEFT = 20;
  public static final int KEYWAY_WIDTH = 136;

  public static final PickTrack KEYWAY = new PickTrack(KEYWAY_LEFT, KEYWAY_WIDTH);

  public PickTrack {
    if (width <= 1) {
      throw new IllegalArgumentException("A track a pick cannot travel is not a track: " + width);
    }
  }

  public int positionAt(final double mouseX, final int panelLeft) {
    final double travelled = mouseX - panelLeft - left;
    final double fraction = travelled / (width - 1);
    return (int) Math.round(Math.clamp(fraction, 0.0, 1.0) * PuzzleDifficulty.TRACK_LENGTH);
  }

  public int steered(final int from, final int by) {
    return (int) Math.clamp((long) from + by, 0, PuzzleDifficulty.TRACK_LENGTH);
  }

  public boolean holds(final double mouseX, final int panelLeft) {
    final double travelled = mouseX - panelLeft - left;
    return travelled >= 0.0 && travelled < width;
  }

  public int pixelFor(final int position, final int panelLeft) {
    final int clamped = Math.clamp((long) position, 0, PuzzleDifficulty.TRACK_LENGTH);
    return panelLeft
        + left
        + Math.round((float) clamped / PuzzleDifficulty.TRACK_LENGTH * (width - 1));
  }
}
