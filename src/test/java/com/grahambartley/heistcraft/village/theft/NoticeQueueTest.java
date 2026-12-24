package com.grahambartley.heistcraft.village.theft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NoticeQueueTest {

  @Test
  @DisplayName("each notice shows once, 40 ticks apart, in the order they came")
  void spaced() {
    final NoticeQueue queue = new NoticeQueue();
    queue.add(VillageNotice.CAUGHT);
    queue.add(VillageNotice.GOLEMS);
    queue.add(VillageNotice.GOLEMS);
    final List<String> shown = new ArrayList<>();
    for (int tick = 0; tick < 200; tick++) {
      final int now = tick;
      queue.tick().ifPresent(notice -> shown.add(now + " " + notice));
    }
    assertEquals(List.of("0 CAUGHT", "40 GOLEMS"), shown);
    assertTrue(queue.isDone());
  }

  @Test
  @DisplayName("a queue is not done while a notice is still being read")
  void stillReading() {
    final NoticeQueue queue = new NoticeQueue();
    queue.add(VillageNotice.CAUGHT);
    queue.tick();
    assertFalse(queue.isDone());
  }
}
