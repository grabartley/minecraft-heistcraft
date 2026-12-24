package com.grahambartley.heistcraft.village.theft;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TakingsTest {

  private static final Contents<String> NOTHING = Contents.none();

  private final Takings<String> takings = new Takings<>();

  private static Contents<String> bread(final int count) {
    return new Contents<>(Map.of("bread", count));
  }

  @Test
  @DisplayName("looking without moving anything is not a theft")
  void looking() {
    takings.moved(bread(3), bread(3));
    assertFalse(takings.stoleMore(NOTHING));
  }

  @Test
  @DisplayName("an item in the hand is stolen once it is put away, and not twice")
  void pickedUpThenPutAway() {
    takings.moved(bread(3), NOTHING);
    assertFalse(takings.stoleMore(bread(3)));
    takings.moved(NOTHING, NOTHING);
    assertTrue(takings.stoleMore(NOTHING));
    assertFalse(takings.stoleMore(NOTHING));
  }

  @Test
  @DisplayName("tidying the chest by hand is not a theft")
  void tidied() {
    takings.moved(bread(3), NOTHING);
    assertFalse(takings.stoleMore(bread(3)));
    takings.moved(NOTHING, bread(3));
    assertFalse(takings.stoleMore(NOTHING));
  }

  @Test
  @DisplayName("keeping one of three picked up is a theft")
  void keptOne() {
    takings.moved(bread(3), NOTHING);
    assertFalse(takings.stoleMore(bread(3)));
    takings.moved(NOTHING, bread(2));
    assertTrue(takings.stoleMore(NOTHING));
  }

  @Test
  @DisplayName("taking back what the player put in is not a theft, and taking more is")
  void ownThings() {
    takings.moved(bread(1), bread(6));
    takings.moved(bread(6), bread(1));
    assertFalse(takings.stoleMore(NOTHING));
    takings.moved(bread(1), NOTHING);
    assertTrue(takings.stoleMore(NOTHING));
  }

  @Test
  @DisplayName("leaving something else in its place does not pay for what was taken")
  void swapped() {
    takings.moved(bread(1), new Contents<>(Map.of("dirt", 64)));
    assertTrue(takings.stoleMore(NOTHING));
  }

  @Test
  @DisplayName("moving stolen things about in the player's own inventory is not a new theft")
  void shuffled() {
    takings.moved(bread(3), NOTHING);
    assertTrue(takings.stoleMore(NOTHING));
    takings.moved(NOTHING, NOTHING);
    assertFalse(takings.stoleMore(bread(3)));
    assertFalse(takings.stoleMore(NOTHING));
  }

  @Test
  @DisplayName("putting loot back and taking it again is a new theft")
  void takenAgain() {
    takings.moved(bread(3), NOTHING);
    assertTrue(takings.stoleMore(NOTHING));
    takings.moved(NOTHING, bread(3));
    assertFalse(takings.stoleMore(NOTHING));
    takings.moved(bread(3), NOTHING);
    assertTrue(takings.stoleMore(NOTHING));
  }
}
