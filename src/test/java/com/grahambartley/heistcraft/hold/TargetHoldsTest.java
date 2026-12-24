package com.grahambartley.heistcraft.hold;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TargetHoldsTest {

  private static final int NEEDED = 60;
  private static final UUID ANN = new UUID(0L, 1L);
  private static final UUID BEN = new UUID(0L, 2L);
  private static final UUID TARGET = new UUID(0L, 3L);
  private static final UUID OTHER = new UUID(0L, 4L);

  private final TargetHolds<UUID> holds = new TargetHolds<>();

  private TargetHolds.Hold<UUID> held(final UUID holder, final int ticks) {
    TargetHolds.Hold<UUID> hold = holds.by(holder).orElseThrow();
    for (int tick = 0; tick < ticks; tick++) {
      hold = holds.advance(hold);
    }
    return hold;
  }

  @Test
  @DisplayName("a hold is done after exactly the ticks it needs")
  void doneOnTime() {
    holds.start(ANN, TARGET, NEEDED);
    assertFalse(held(ANN, NEEDED - 1).done());
    assertTrue(held(ANN, 1).done());
  }

  @Test
  @DisplayName("each hold keeps the length it started with")
  void ownLength() {
    holds.start(ANN, TARGET, 10);
    holds.start(BEN, TARGET, 20);
    assertTrue(held(ANN, 10).done());
    assertFalse(held(BEN, 10).done());
  }

  @Test
  @DisplayName("saying it again while holding keeps the time already held")
  void repeatKeepsTime() {
    assertTrue(holds.start(ANN, TARGET, NEEDED));
    held(ANN, 20);
    assertFalse(holds.start(ANN, TARGET, NEEDED));
    assertEquals(20, holds.by(ANN).orElseThrow().ticks());
  }

  @Test
  @DisplayName("letting go, or turning to someone else, starts from nothing")
  void startsOver() {
    holds.start(ANN, TARGET, NEEDED);
    held(ANN, 20);
    holds.start(ANN, OTHER, NEEDED);
    assertEquals(new TargetHolds.Hold<>(ANN, OTHER, 0, NEEDED), holds.by(ANN).orElseThrow());
    assertTrue(holds.stop(ANN).isPresent());
    assertEquals(Optional.empty(), holds.stop(ANN));
    holds.start(ANN, TARGET, NEEDED);
    assertEquals(0, holds.by(ANN).orElseThrow().ticks());
  }

  @Test
  @DisplayName("two players hold on their own, and the one furthest along is found")
  void furthestAlong() {
    holds.start(ANN, TARGET, NEEDED);
    holds.start(BEN, TARGET, NEEDED);
    held(ANN, 5);
    held(BEN, 9);
    assertEquals(BEN, holds.furthestOn(TARGET).orElseThrow().holder());
    assertEquals(Optional.empty(), holds.furthestOn(OTHER));
    assertEquals(2, holds.all().size());
    holds.clear();
    assertTrue(holds.all().isEmpty());
  }
}
