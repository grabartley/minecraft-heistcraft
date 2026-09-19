package com.grahambartley.moredoors.config;

public record PickingConfig(PickDurations durations, float breakChance, boolean minigameEnabled) {

  public static final float LOWEST_BREAK_CHANCE = 0.0f;
  public static final float HIGHEST_BREAK_CHANCE = 1.0f;
  public static final float DEFAULT_BREAK_CHANCE = 0.25f;
  public static final boolean DEFAULT_MINIGAME_ENABLED = true;

  public static final PickingConfig DEFAULT =
      new PickingConfig(PickDurations.DEFAULT, DEFAULT_BREAK_CHANCE, DEFAULT_MINIGAME_ENABLED);

  public PickingConfig {
    durations = (durations == null ? PickDurations.DEFAULT : durations).clamped();
    breakChance = Math.clamp(breakChance, LOWEST_BREAK_CHANCE, HIGHEST_BREAK_CHANCE);
  }

  public PickingConfig withDurations(final PickDurations replacement) {
    return new PickingConfig(replacement, breakChance, minigameEnabled);
  }

  public PickingConfig withBreakChance(final float chance) {
    return new PickingConfig(durations, chance, minigameEnabled);
  }

  public PickingConfig withMinigameEnabled(final boolean enabled) {
    return new PickingConfig(durations, breakChance, enabled);
  }
}
