package com.grahambartley.heistcraft.village.theft;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.math.GlobalPos;

final class TheftLog {

  static final long SAME_THEFT_TICKS = 1200L;

  private final Map<Spot, Theft> thefts = new HashMap<>();

  void took(final Spot spot, final Village village, final long now) {
    thefts.values().removeIf(theft -> theft.isOver(now));
    thefts.computeIfAbsent(spot, chest -> new Theft(village)).lastTaken = now;
  }

  Optional<Theft> find(final Spot spot, final long now) {
    return Optional.ofNullable(thefts.get(spot)).filter(theft -> !theft.isOver(now));
  }

  void clear() {
    thefts.clear();
  }

  record Spot(UUID player, GlobalPos chest) {}

  static final class Theft {

    private final Village village;
    private long lastTaken;
    private boolean blamed;
    private boolean chased;

    private Theft(final Village village) {
      this.village = village;
    }

    Village village() {
      return village;
    }

    boolean blameOnce() {
      final boolean first = !blamed;
      blamed = true;
      return first;
    }

    boolean chaseOnce() {
      final boolean first = !blamed && !chased;
      chased = true;
      return first;
    }

    private boolean isOver(final long now) {
      return now - lastTaken > SAME_THEFT_TICKS;
    }
  }
}
