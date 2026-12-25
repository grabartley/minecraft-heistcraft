package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AmmoTypeTest {

  @ParameterizedTest
  @CsvSource({"STANDARD, standard", "HOLLOW_POINT, hollow_point", "TRACER, tracer"})
  @DisplayName("an ammo type's id is its name as item ids and translation keys write it")
  void id(final AmmoType type, final String id) {
    assertEquals(id, type.id());
  }
}
