package com.grahambartley.heistcraft.config;

public record GateLeverConfig(boolean gateLeversEnabled, int gateLeverRange) {

  public static final boolean DEFAULT_GATE_LEVERS_ENABLED = true;
  public static final int DEFAULT_GATE_LEVER_RANGE = 16;
  public static final int LOWEST_GATE_LEVER_RANGE = 1;
  public static final int HIGHEST_GATE_LEVER_RANGE = 64;

  public static final GateLeverConfig DEFAULT =
      new GateLeverConfig(DEFAULT_GATE_LEVERS_ENABLED, DEFAULT_GATE_LEVER_RANGE);

  public GateLeverConfig {
    gateLeverRange = Math.clamp(gateLeverRange, LOWEST_GATE_LEVER_RANGE, HIGHEST_GATE_LEVER_RANGE);
  }

  public GateLeverConfig withGateLeversEnabled(final boolean updated) {
    return new GateLeverConfig(updated, gateLeverRange);
  }

  public GateLeverConfig withGateLeverRange(final int updated) {
    return new GateLeverConfig(gateLeversEnabled, updated);
  }
}
