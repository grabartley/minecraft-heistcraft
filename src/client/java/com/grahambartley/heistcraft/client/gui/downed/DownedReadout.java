package com.grahambartley.heistcraft.client.gui.downed;

import com.grahambartley.heistcraft.downed.ReviveHolds;
import com.grahambartley.heistcraft.network.DownedPayload;

final class DownedReadout {

  private static final int TICKS_PER_SECOND = 20;

  private DownedPayload shown = DownedPayload.NONE;

  void receive(final DownedPayload payload) {
    shown = payload;
  }

  void clear() {
    shown = DownedPayload.NONE;
  }

  void tick() {
    shown =
        new DownedPayload(
            Math.max(0, shown.left() - 1),
            shown.total(),
            shown.reviving() ? Math.min(ReviveHolds.TICKS, shown.revived() + 1) : 0,
            shown.other());
  }

  boolean down() {
    return shown.down();
  }

  boolean reviving() {
    return shown.reviving();
  }

  String other() {
    return shown.other();
  }

  int secondsLeft() {
    return Math.ceilDiv(shown.left(), TICKS_PER_SECOND);
  }

  int bleedPixels(final int width) {
    return down() ? width * shown.left() / shown.total() : 0;
  }

  int revivePixels(final int width) {
    return width * shown.revived() / ReviveHolds.TICKS;
  }
}
