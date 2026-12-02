package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KeyringItemTest {

  @Test
  @DisplayName("every tooltip line a keyring shows has English text to show")
  void everyTooltipLineHasEnglishText() {
    assertTrue(
        EnglishText.hasTextFor(KeyringItem.EMPTY_KEY),
        "No shipped text for " + KeyringItem.EMPTY_KEY);
    assertTrue(
        EnglishText.hasTextFor(KeyringItem.COUNT_KEY),
        "No shipped text for " + KeyringItem.COUNT_KEY);
  }
}
