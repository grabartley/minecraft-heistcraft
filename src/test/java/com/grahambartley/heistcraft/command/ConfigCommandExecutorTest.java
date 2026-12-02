package com.grahambartley.heistcraft.command;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ConfigCommandExecutorTest {

  @ParameterizedTest
  @ValueSource(
      strings = {
        ConfigCommandExecutor.UNAVAILABLE_KEY,
        ConfigCommandExecutor.NOT_SAVED_KEY,
        ConfigCommandExecutor.SET_KEY
      })
  @DisplayName("every answer a command gives an operator has English text to give them")
  void everyOutcomeHasEnglishText(final String translationKey) {
    assertTrue(EnglishText.hasTextFor(translationKey), "No shipped text for " + translationKey);
  }
}
