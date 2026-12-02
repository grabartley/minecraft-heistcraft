package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class OptionIdsTest {

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"", "   "})
  @DisplayName("a blank id is refused")
  void refusesABlankId(final String id) {
    assertThrows(IllegalArgumentException.class, () -> OptionIds.require(id));
  }

  @Test
  @DisplayName("a real id is handed back unchanged")
  void keepsARealId() {
    assertEquals("size.minDoorHeight", OptionIds.require("size.minDoorHeight"));
  }

  @Test
  @DisplayName("an id is its section followed by each segment, dot separated")
  void joinsSectionAndSegments() {
    assertEquals("locks.pickDuration.gold", OptionIds.of("locks", "pickDuration", "gold"));
  }

  @Test
  @DisplayName("the segments after a section are what the command tree nests under it")
  void splitsOffTheSection() {
    assertEquals(
        List.of("pickDuration", "gold"),
        OptionIds.segmentsAfter("locks", "locks.pickDuration.gold"));
  }

  @Test
  @DisplayName("an option named under its section belongs to it")
  void acceptsAnOwnOption() {
    OptionIds.requireBelongsTo("locks", "locks.keyringCapacity");
  }

  @ParameterizedTest
  @ValueSource(strings = {"size.minDoorHeight", "locksmith.keyringCapacity", "locks"})
  @DisplayName("an option named under anything else does not belong to the section")
  void refusesAnOptionFromElsewhere(final String optionId) {
    assertThrows(
        IllegalArgumentException.class, () -> OptionIds.requireBelongsTo("locks", optionId));
  }

  @Test
  @DisplayName("an option outside a section cannot be split against it")
  void refusesAForeignOption() {
    assertThrows(
        IllegalArgumentException.class,
        () -> OptionIds.segmentsAfter("size", "locks.keyringCapacity"));
  }
}
