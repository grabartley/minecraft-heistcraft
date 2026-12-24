package com.grahambartley.heistcraft.vault.pocket;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PocketFindTest {

  @ParameterizedTest
  @CsvSource({
    "false,true,STAFF_KEY",
    "false,false,LOOT",
    "true,true,IMPRESSION",
    "true,false,IMPRESSION"
  })
  @DisplayName("a wax tablet takes no item, and a key comes before the loot roll")
  void order(final boolean waxTablet, final boolean keyLeft, final PocketFind expected) {
    assertEquals(expected, PocketFind.of(waxTablet, keyLeft));
  }
}
