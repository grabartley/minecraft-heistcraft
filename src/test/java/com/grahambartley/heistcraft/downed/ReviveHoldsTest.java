package com.grahambartley.heistcraft.downed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReviveHoldsTest {

  private static final UUID ANN = new UUID(0L, 1L);
  private static final UUID BEN = new UUID(0L, 2L);
  private static final UUID DOWN = new UUID(0L, 3L);
  private static final UUID OTHER = new UUID(0L, 4L);

  private final ReviveHolds holds = new ReviveHolds();

  private ReviveHolds.Hold held(final UUID reviver, final int ticks) {
    ReviveHolds.Hold hold = holds.by(reviver).orElseThrow();
    for (int tick = 0; tick < ticks; tick++) {
      hold = holds.advance(hold);
    }
    return hold;
  }

  @Test
  @DisplayName("a revive is done after exactly 60 ticks of holding")
  void threeSeconds() {
    holds.start(ANN, DOWN);
    assertFalse(held(ANN, 59).done());
    assertTrue(held(ANN, 1).done());
  }

  @Test
  @DisplayName("saying it again while holding keeps the time already held")
  void repeatKeepsTime() {
    assertTrue(holds.start(ANN, DOWN));
    held(ANN, 20);
    assertFalse(holds.start(ANN, DOWN));
    assertEquals(20, holds.by(ANN).orElseThrow().ticks());
  }

  @Test
  @DisplayName("letting go, or turning to someone else, starts from nothing")
  void startsOver() {
    holds.start(ANN, DOWN);
    held(ANN, 20);
    holds.start(ANN, OTHER);
    assertEquals(new ReviveHolds.Hold(ANN, OTHER, 0), holds.by(ANN).orElseThrow());
    assertTrue(holds.stop(ANN).isPresent());
    assertEquals(Optional.empty(), holds.stop(ANN));
    holds.start(ANN, DOWN);
    assertEquals(0, holds.by(ANN).orElseThrow().ticks());
  }

  @Test
  @DisplayName("two crewmates hold on their own, and the one furthest along is shown")
  void furthestAlong() {
    holds.start(ANN, DOWN);
    holds.start(BEN, DOWN);
    held(ANN, 5);
    held(BEN, 9);
    assertEquals(BEN, holds.closestToReviving(DOWN).orElseThrow().reviver());
    assertEquals(Optional.empty(), holds.closestToReviving(OTHER));
    assertEquals(2, holds.all().size());
    holds.clear();
    assertTrue(holds.all().isEmpty());
  }
}
