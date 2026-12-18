package com.grahambartley.heistcraft.vault.disguise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoverStateTest {

  @ParameterizedTest
  @CsvSource({"NONE,none", "HELD,held", "BLOWN,blown"})
  @DisplayName("each state has a lower case key")
  void keys(final CoverState state, final String key) {
    assertEquals(key, state.key());
  }

  @Test
  @DisplayName("every shown state is named in English for the cover panel")
  void shownStatesHaveText() {
    for (final CoverState state : new CoverState[] {CoverState.HELD, CoverState.BLOWN}) {
      assertTrue(
          EnglishText.hasTextFor("heistcraft.hud.cover." + state.key()), "No text for " + state);
    }
  }
}
