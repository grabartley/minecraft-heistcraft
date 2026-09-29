package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickPuzzleTest {

  static final PickPuzzle LOCK =
      new PickPuzzle(
          List.of(new LockPin(10, 2, 3), new LockPin(8, 1, 2), new LockPin(12, 3, 4)),
          List.of(1, 0, 2),
          2);

  @ParameterizedTest
  @CsvSource({
    "1,1,0,false,BINDING",
    "1,2,0,false,BINDING",
    "1,3,0,false,SEIZED",
    "1,0,0,false,SPRINGY",
    "0,2,0,false,SPRINGY",
    "2,3,0,false,SPRINGY",
    "1,1,1,false,SET",
    "0,2,1,false,BINDING",
    "0,1,1,false,SPRINGY",
    "0,4,1,false,SEIZED",
    "0,2,1,true,OVERSET",
    "2,2,1,true,SPRINGY",
    "2,4,2,false,BINDING",
    "2,4,3,false,SET",
    "7,3,0,false,SPRINGY",
    "-1,3,0,false,SPRINGY"
  })
  @DisplayName("a pin feels the way its turn, the tension, and any overset say it should")
  void theFeelTable(
      final int pin,
      final int tension,
      final int pinsSet,
      final boolean overset,
      final PinFeel expected) {
    assertEquals(expected, LOCK.feelOf(pin, tension, pinsSet, overset));
  }

  @Test
  @DisplayName("the pins set are the first ones in binding order, not the leftmost")
  void setPinsFollowTheBindingOrder() {
    assertTrue(LOCK.isSet(1, 1));
    assertFalse(LOCK.isSet(0, 1));
    assertEquals(0b010, LOCK.setMask(1));
    assertEquals(0b011, LOCK.setMask(2));
    assertEquals(0b111, LOCK.setMask(9));
    assertEquals(0, LOCK.setMask(0));
  }

  @Test
  @DisplayName("a lock whose binding order skips or repeats a pin is refused")
  void refusesABrokenBindingOrder() {
    final List<LockPin> pins = List.of(new LockPin(10, 1, 2), new LockPin(10, 1, 2));

    assertThrows(IllegalArgumentException.class, () -> new PickPuzzle(pins, List.of(0, 0), 2));
    assertThrows(IllegalArgumentException.class, () -> new PickPuzzle(pins, List.of(0), 2));
    assertThrows(IllegalArgumentException.class, () -> new PickPuzzle(pins, List.of(0, 2), 2));
  }

  @Test
  @DisplayName("a lock with no pins, or a window past the top of a pin's travel, is refused")
  void refusesAnUnpickableLock() {
    assertThrows(IllegalArgumentException.class, () -> new PickPuzzle(List.of(), List.of(), 2));
    assertThrows(
        IllegalArgumentException.class,
        () -> new PickPuzzle(List.of(new LockPin(13, 1, 2)), List.of(0), 8));
    assertThrows(
        IllegalArgumentException.class,
        () -> new PickPuzzle(List.of(new LockPin(13, 1, 2)), List.of(0), 0));
  }
}
