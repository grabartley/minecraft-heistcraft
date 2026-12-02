package com.grahambartley.heistcraft.config;

public record SwitchConfig(
    boolean keyholesEnabled,
    int keyholePulseTicks,
    boolean keyholeLatchEnabled,
    boolean keyholePickingEnabled) {

  public static final boolean DEFAULT_KEYHOLES_ENABLED = true;
  public static final int DEFAULT_KEYHOLE_PULSE_TICKS = 100;
  public static final boolean DEFAULT_KEYHOLE_LATCH_ENABLED = true;
  public static final boolean DEFAULT_KEYHOLE_PICKING_ENABLED = true;
  public static final int LOWEST_KEYHOLE_PULSE_TICKS = 20;
  public static final int HIGHEST_KEYHOLE_PULSE_TICKS = 1200;

  public static final SwitchConfig DEFAULT =
      new SwitchConfig(
          DEFAULT_KEYHOLES_ENABLED,
          DEFAULT_KEYHOLE_PULSE_TICKS,
          DEFAULT_KEYHOLE_LATCH_ENABLED,
          DEFAULT_KEYHOLE_PICKING_ENABLED);

  public SwitchConfig {
    keyholePulseTicks =
        Math.clamp(keyholePulseTicks, LOWEST_KEYHOLE_PULSE_TICKS, HIGHEST_KEYHOLE_PULSE_TICKS);
  }

  public SwitchConfig withKeyholesEnabled(final boolean updated) {
    return new SwitchConfig(updated, keyholePulseTicks, keyholeLatchEnabled, keyholePickingEnabled);
  }

  public SwitchConfig withKeyholePulseTicks(final int updated) {
    return new SwitchConfig(keyholesEnabled, updated, keyholeLatchEnabled, keyholePickingEnabled);
  }

  public SwitchConfig withKeyholeLatchEnabled(final boolean updated) {
    return new SwitchConfig(keyholesEnabled, keyholePulseTicks, updated, keyholePickingEnabled);
  }

  public SwitchConfig withKeyholePickingEnabled(final boolean updated) {
    return new SwitchConfig(keyholesEnabled, keyholePulseTicks, keyholeLatchEnabled, updated);
  }
}
