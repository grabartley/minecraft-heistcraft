package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LockItemTest {

  @Test
  @DisplayName("every tooltip line a lock shows has English text to show")
  void everyTooltipLineHasEnglishText() {
    assertTrue(
        EnglishText.hasTextFor(LockItem.IDENTIFIED_KEY),
        "No shipped text for " + LockItem.IDENTIFIED_KEY);
    assertTrue(
        EnglishText.hasTextFor(LockItem.UNKEYED_KEY),
        "No shipped text for " + LockItem.UNKEYED_KEY);
  }
}
