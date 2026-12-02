package com.grahambartley.heistcraft.config;

public record PickingConfig(PickDurations durations, boolean minigameEnabled) {

  public static final boolean DEFAULT_MINIGAME_ENABLED = true;

  public static final PickingConfig DEFAULT =
      new PickingConfig(PickDurations.DEFAULT, DEFAULT_MINIGAME_ENABLED);

  public PickingConfig {
    durations = (durations == null ? PickDurations.DEFAULT : durations).clamped();
  }

  public PickingConfig withDurations(final PickDurations replacement) {
    return new PickingConfig(replacement, minigameEnabled);
  }

  public PickingConfig withMinigameEnabled(final boolean enabled) {
    return new PickingConfig(durations, enabled);
  }
}
