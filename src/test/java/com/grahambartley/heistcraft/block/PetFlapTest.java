package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PetFlapTest {

  @Test
  @DisplayName("only a cell carrying the flap counts as a flap")
  void onlyAFlapCellIsAFlap() {
    assertFalse(PetFlap.NONE.isFlap());
    assertTrue(PetFlap.SHUT.isFlap());
    assertTrue(PetFlap.FORWARD.isFlap());
    assertTrue(PetFlap.BACK.isFlap());
  }

  @Test
  @DisplayName("a flap is swinging only while pushed one way or the other")
  void aFlapSwingsOnlyWhilePushed() {
    assertFalse(PetFlap.NONE.isSwinging());
    assertFalse(PetFlap.SHUT.isSwinging());
    assertTrue(PetFlap.FORWARD.isSwinging());
    assertTrue(PetFlap.BACK.isSwinging());
  }

  @Test
  @DisplayName("the flap swings the way the pet is moving")
  void theFlapSwingsTheWayThePetMoves() {
    assertEquals(PetFlap.FORWARD, PetFlap.swingingWith(0.2));
    assertEquals(PetFlap.BACK, PetFlap.swingingWith(-0.2));
  }
}
