package com.grahambartley.heistcraft.locksmith;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LocksmithShopRuleTest {

  @ParameterizedTest(name = "locksmith {0}, shops {1}, placed {2}")
  @CsvSource({
    "true,true,false,true",
    "true,true,true,false",
    "false,true,false,false",
    "true,false,false,false"
  })
  @DisplayName("a village grows one shop, and only while both settings are on")
  void decides(
      final boolean locksmith, final boolean shops, final boolean placed, final boolean expected) {
    assertEquals(expected, LocksmithShopRule.mayPlace(locksmith, shops, placed));
  }
}
