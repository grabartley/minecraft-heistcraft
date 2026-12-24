package com.grahambartley.heistcraft.village.theft;

import java.util.ArrayDeque;
import java.util.Optional;
import java.util.Queue;

final class NoticeQueue {

  static final int READING_TICKS = 40;

  private final Queue<VillageNotice> waiting = new ArrayDeque<>();
  private int quiet;

  void add(final VillageNotice notice) {
    if (!waiting.contains(notice)) {
      waiting.add(notice);
    }
  }

  Optional<VillageNotice> tick() {
    if (quiet > 0) {
      quiet--;
      return Optional.empty();
    }
    final Optional<VillageNotice> next = Optional.ofNullable(waiting.poll());
    if (next.isPresent()) {
      quiet = READING_TICKS - 1;
    }
    return next;
  }

  boolean isDone() {
    return waiting.isEmpty() && quiet == 0;
  }
}
