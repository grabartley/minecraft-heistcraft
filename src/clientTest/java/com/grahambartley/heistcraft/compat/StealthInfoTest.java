package com.grahambartley.heistcraft.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StealthInfoTest {

  @ParameterizedTest
  @CsvSource({
    "cosh, heistcraft.info.cosh",
    "throwing_knife, heistcraft.info.throwing_knife",
    "fibre_wire, heistcraft.info.fibre_wire"
  })
  @DisplayName("each weapon has its own line, and another that says what unaware means")
  void keys(final String weapon, final String key) {
    final List<String> keys = StealthInfo.keysFor(weapon);
    assertEquals(List.of(key, "heistcraft.info.stealth_unaware"), keys);
    for (final String shown : keys) {
      assertTrue(EnglishText.hasTextFor(shown), shown);
    }
  }
}
