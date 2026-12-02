package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class SizeBoundTest {

  private static final DoorBounds STARTING = new DoorBounds(2, 5, 1, 5);

  @ParameterizedTest
  @CsvSource({
    "MIN_DOOR_HEIGHT,minDoorHeight,2,2",
    "MAX_DOOR_HEIGHT,maxDoorHeight,2,5",
    "MIN_DOOR_WIDTH,minDoorWidth,1,1",
    "MAX_DOOR_WIDTH,maxDoorWidth,1,5"
  })
  @DisplayName("each bound names itself, knows its floor, and reads its own value")
  void eachBoundDescribesItself(
      final SizeBound bound,
      final String optionName,
      final int lowest,
      final int valueInStartingBounds) {
    assertEquals(optionName, bound.optionName());
    assertEquals(lowest, bound.lowest());
    assertEquals(valueInStartingBounds, bound.readFrom(STARTING));
  }

  @ParameterizedTest
  @EnumSource(SizeBound.class)
  @DisplayName("setting a bound reads back exactly what was set")
  void settingABoundReadsBack(final SizeBound bound) {
    assertEquals(7, bound.readFrom(bound.setOn(STARTING, 7)));
  }

  @ParameterizedTest
  @EnumSource(SizeBound.class)
  @DisplayName("setting a bound leaves every other bound untouched")
  void settingOneBoundLeavesTheOthersAlone(final SizeBound bound) {
    final DoorBounds updated = bound.setOn(STARTING, 7);

    for (final SizeBound other : SizeBound.values()) {
      if (other != bound) {
        assertEquals(
            other.readFrom(STARTING),
            other.readFrom(updated),
            other + " changed while setting " + bound);
      }
    }
  }

  @ParameterizedTest
  @EnumSource(SizeBound.class)
  @DisplayName("setting a bound to what it already is changes nothing")
  void settingABoundToItsOwnValueChangesNothing(final SizeBound bound) {
    assertEquals(STARTING, bound.setOn(STARTING, bound.readFrom(STARTING)));
  }

  @ParameterizedTest
  @EnumSource(SizeBound.class)
  @DisplayName("a bound can be set below its floor, leaving the rejection to validation")
  void aBoundCarriesNoRulesOfItsOwn(final SizeBound bound) {
    final DoorBounds updated = bound.setOn(STARTING, -1);

    assertEquals(-1, bound.readFrom(updated));
    assertNotEquals(Optional.empty(), updated.violation());
  }
}
