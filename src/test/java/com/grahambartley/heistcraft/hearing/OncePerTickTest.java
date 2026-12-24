package com.grahambartley.heistcraft.hearing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OncePerTickTest {

  private static final UUID FIRST = new UUID(0L, 1L);
  private static final UUID SECOND = new UUID(0L, 2L);

  private final OncePerTick<Integer> searches = new OncePerTick<>();
  private int searched;

  @BeforeEach
  void reset() {
    searched = 0;
  }

  private int search(final UUID shooter, final long tick) {
    return searches.get(shooter, tick, known -> true, () -> ++searched);
  }

  @Test
  void oneShooterSearchesOnceATick() {
    for (int shot = 0; shot < 10; shot++) {
      assertEquals(1, search(FIRST, 5L));
    }
    assertEquals(1, searched);
  }

  @Test
  void theNextTickSearchesAgain() {
    search(FIRST, 5L);
    assertEquals(2, search(FIRST, 6L));
  }

  @Test
  void eachShooterHasTheirOwnSearch() {
    search(FIRST, 5L);
    assertEquals(2, search(SECOND, 5L));
    assertEquals(1, search(FIRST, 5L));
  }

  @Test
  void aSearchThatFellShortIsDoneAgain() {
    searches.get(FIRST, 5L, known -> true, () -> 16);
    assertEquals(16, searches.get(FIRST, 5L, reach -> reach >= 8, () -> 8));
    assertEquals(64, searches.get(FIRST, 5L, reach -> reach >= 64, () -> 64));
    assertEquals(64, searches.get(FIRST, 5L, reach -> reach >= 16, () -> 16));
  }

  @Test
  void clearingForgetsTheSearch() {
    search(FIRST, 5L);
    searches.clear();
    assertEquals(2, search(FIRST, 5L));
  }
}
