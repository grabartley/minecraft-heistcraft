package com.grahambartley.moredoors.command;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StatusCommandTest {

  @Test
  @DisplayName("the status report has English text to name itself with")
  void theHeaderHasEnglishText() {
    assertTrue(
        EnglishText.hasTextFor(StatusCommand.HEADER_KEY),
        "No shipped text for " + StatusCommand.HEADER_KEY);
  }
}
