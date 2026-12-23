package com.grahambartley.heistcraft.vault.twin;

import java.util.UUID;

public record TwinTurn(UUID player, long tick) {

  public static final int WINDOW_TICKS = 20;

  public TwinTurn {
    if (player == null) {
      throw new IllegalArgumentException("A keyhole is turned by a player");
    }
  }

  public boolean isRecent(final long now) {
    return now - tick <= WINDOW_TICKS && now >= tick;
  }

  public boolean isSameHand(final TwinTurn other) {
    return player.equals(other.player);
  }

  public boolean opensWith(final TwinTurn other) {
    return !isSameHand(other) && Math.abs(tick - other.tick) <= WINDOW_TICKS;
  }
}
