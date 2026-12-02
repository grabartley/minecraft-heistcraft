package com.grahambartley.heistcraft.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickSnapTest {

  @Test
  @DisplayName("the snap starts from the held pose")
  void startsAtRest() {
    assertEquals(0.0f, PickSnap.stubTurn(0.0f));
    assertEquals(0.0f, PickSnap.tipDrop(0.0f));
  }

  @Test
  @DisplayName("the stub kicks and settles")
  void theStubSettles() {
    assertTrue(PickSnap.stubTurn(1.0f) > 0.0f);
    assertEquals(0.0f, PickSnap.stubTurn(10.0f));
  }

  @Test
  @DisplayName("the tip flies up then falls past the lock while spinning")
  void theTipFalls() {
    assertTrue(PickSnap.tipDrop(2.0f) < 0.0f);
    assertTrue(PickSnap.tipDrop(20.0f) > PickSnap.tipDrop(8.0f));
    assertTrue(PickSnap.tipTurn(20.0f) > PickSnap.tipTurn(2.0f));
  }

  @Test
  @DisplayName("the clip holds its last pose once it ends")
  void holdsTheLastPose() {
    assertEquals(PickSnap.tipDrop(24.0f), PickSnap.tipDrop(100.0f));
    assertEquals(90.0f, PickSnap.tipDrop(100.0f) - PickSnap.tipAcross(0.0f));
  }
}
