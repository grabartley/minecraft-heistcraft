package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KeyItemTest {

  @Test
  @DisplayName("every tooltip line a key shows has English text to show")
  void everyTooltipLineHasEnglishText() {
    assertTrue(
        EnglishText.hasTextFor(KeyItem.OPENS_KEY), "No shipped text for " + KeyItem.OPENS_KEY);
    assertTrue(
        EnglishText.hasTextFor(KeyItem.UNCUT_KEY), "No shipped text for " + KeyItem.UNCUT_KEY);
  }
}
