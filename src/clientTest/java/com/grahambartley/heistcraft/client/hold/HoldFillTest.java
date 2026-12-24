package com.grahambartley.heistcraft.client.hold;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HoldFillTest {

  private static final float CLOSE = 0.0001f;

  private final HoldFill fill = new HoldFill();

  @Test
  @DisplayName("the ring shows only while a hold runs")
  void showsWhileHolding() {
    assertFalse(fill.showing());
    assertEquals(0.0f, fill.progress(1.0f), CLOSE);
    fill.start(40);
    assertTrue(fill.showing());
    fill.clear();
    assertFalse(fill.showing());
  }

  @Test
  @DisplayName("the ring fills evenly between ticks and stops when full")
  void fillsEvenly() {
    fill.start(40);
    assertEquals(0.0f, fill.progress(0.0f), CLOSE);
    for (int tick = 0; tick < 10; tick++) {
      fill.tick();
    }
    assertEquals(0.25f, fill.progress(0.0f), CLOSE);
    assertEquals(0.2625f, fill.progress(0.5f), CLOSE);
    for (int tick = 0; tick < 100; tick++) {
      fill.tick();
    }
    assertEquals(1.0f, fill.progress(0.5f), CLOSE);
  }

  @Test
  @DisplayName("a new hold starts the ring empty")
  void startsEmpty() {
    fill.start(40);
    fill.tick();
    fill.start(40);
    assertEquals(0.0f, fill.progress(0.0f), CLOSE);
  }

  @Test
  @DisplayName("a hold joined part way starts the ring as far on as it is, and never past full")
  void startsPartWay() {
    fill.start(40, 30);
    assertEquals(0.75f, fill.progress(0.0f), CLOSE);
    fill.start(40, 50);
    assertEquals(1.0f, fill.progress(0.0f), CLOSE);
  }
}
