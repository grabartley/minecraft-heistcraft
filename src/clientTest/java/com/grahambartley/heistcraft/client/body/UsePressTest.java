package com.grahambartley.heistcraft.client.body;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UsePressTest {

  @Test
  void onePressDoesOneThing() {
    final UsePress press = new UsePress();
    press.observe(false, true);
    assertFalse(press.spent());
    press.spend();
    press.observe(false, true);
    assertTrue(press.spent());
  }

  @Test
  void lettingGoReadiesTheNextPress() {
    final UsePress press = new UsePress();
    press.spend();
    press.observe(false, false);
    assertFalse(press.spent());
  }

  @Test
  void aKeyStillHeldWhenTheBodyIsPickedUpDoesNotDropIt() {
    final UsePress press = new UsePress();
    press.observe(false, true);
    press.observe(true, true);
    assertTrue(press.spent());
  }
}
