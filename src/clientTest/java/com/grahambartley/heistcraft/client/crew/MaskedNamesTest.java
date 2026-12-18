package com.grahambartley.heistcraft.client.crew;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MaskedNamesTest {

  @ParameterizedTest
  @CsvSource({
    "true,false,false,true",
    "true,true,false,false",
    "true,false,true,false",
    "true,true,true,false",
    "false,false,false,false",
    "false,true,false,false",
    "false,false,true,false"
  })
  @DisplayName("a masked player's name is hidden only from players outside their crew")
  void hidesOnlyFromStrangers(
      final boolean masked, final boolean self, final boolean mate, final boolean hidden) {
    assertEquals(hidden, MaskedNames.hides(masked, self, mate));
  }
}
