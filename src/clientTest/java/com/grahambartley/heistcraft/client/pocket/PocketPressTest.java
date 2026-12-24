package com.grahambartley.heistcraft.client.pocket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.network.PocketHoldPayload;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PocketPressTest {

  private static final int GUARD = 7;
  private static final int OTHER = 8;

  private final PocketPress press = new PocketPress();

  @Test
  @DisplayName("a press takes hold of one guard and keeps him until it is let go")
  void keepsOneGuard() {
    assertFalse(press.takesUse());
    assertTrue(press.begin(GUARD));
    assertFalse(press.begin(OTHER));
    assertEquals(GUARD, press.target());
    assertTrue(press.takesUse());
    assertTrue(press.release());
    assertEquals(PocketHoldPayload.NOBODY, press.target());
    assertFalse(press.takesUse());
  }

  @Test
  @DisplayName("once the server ends a hold, the same press cannot start another")
  void onePressOneHold() {
    press.begin(GUARD);
    press.over();
    assertEquals(PocketHoldPayload.NOBODY, press.target());
    assertTrue(press.takesUse());
    assertFalse(press.begin(GUARD));
    assertFalse(press.release());
    assertTrue(press.begin(GUARD));
  }

  @Test
  @DisplayName("a late end from the server does not spend a press that holds nobody")
  void lateEnd() {
    press.over();
    assertFalse(press.takesUse());
  }

  @Test
  @DisplayName("a press on nobody holds nothing")
  void nobody() {
    assertFalse(press.begin(PocketHoldPayload.NOBODY));
    assertFalse(press.takesUse());
  }
}
