package com.grahambartley.heistcraft.command;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SizeCommandsTest {

  @Test
  @DisplayName("the sizing status line has English text to report the bounds with")
  void theStatusLineHasEnglishText() {
    assertTrue(
        EnglishText.hasTextFor(SizeCommands.STATUS_KEY),
        "No shipped text for " + SizeCommands.STATUS_KEY);
  }
}
