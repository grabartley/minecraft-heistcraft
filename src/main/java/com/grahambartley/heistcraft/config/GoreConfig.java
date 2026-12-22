package com.grahambartley.heistcraft.config;

public record GoreConfig(boolean dismembermentEnabled, boolean playersCanBeMaimed) {

  public static final boolean DEFAULT_DISMEMBERMENT_ENABLED = true;
  public static final boolean DEFAULT_PLAYERS_CAN_BE_MAIMED = true;

  public static final GoreConfig DEFAULT =
      new GoreConfig(DEFAULT_DISMEMBERMENT_ENABLED, DEFAULT_PLAYERS_CAN_BE_MAIMED);

  public GoreConfig withDismembermentEnabled(final boolean updated) {
    return new GoreConfig(updated, playersCanBeMaimed);
  }

  public GoreConfig withPlayersCanBeMaimed(final boolean updated) {
    return new GoreConfig(dismembermentEnabled, updated);
  }

  public boolean allowsLostParts(final boolean player) {
    return dismembermentEnabled && (!player || playersCanBeMaimed);
  }
}
