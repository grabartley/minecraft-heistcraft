package com.grahambartley.heistcraft.lock.pick;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class Pickers {

  private Pickers() {}

  public static Set<UUID> merged(final Set<UUID> timed, final Set<UUID> puzzles) {
    final Set<UUID> merged = new HashSet<>();
    if (timed != null) {
      merged.addAll(timed);
    }
    if (puzzles != null) {
      merged.addAll(puzzles);
    }
    return Set.copyOf(merged);
  }

  public static Set<UUID> current() {
    return merged(PickAttempts.shared().pickers(), PuzzleAttempts.shared().pickers());
  }
}
