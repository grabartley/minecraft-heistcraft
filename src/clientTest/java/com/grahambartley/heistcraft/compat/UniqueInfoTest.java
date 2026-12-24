package com.grahambartley.heistcraft.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UniqueInfoTest {

  @ParameterizedTest
  @ValueSource(
      strings = {
        "toll_keepers_cap",
        "harbour_masters_coat",
        "bankers_waistcoat",
        "reserve_mask",
        "gilding_kit"
      })
  @DisplayName("each unique says what it does and where it is found")
  void keys(final String name) {
    final List<String> keys = UniqueInfo.keysFor(name);
    assertEquals(List.of("heistcraft.info." + name, "heistcraft.info." + name + ".source"), keys);
    for (final String shown : keys) {
      assertTrue(EnglishText.hasTextFor(shown), shown);
    }
  }
}
