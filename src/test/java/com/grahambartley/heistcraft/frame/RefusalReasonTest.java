package com.grahambartley.heistcraft.frame;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class RefusalReasonTest {

  @ParameterizedTest
  @EnumSource(RefusalReason.class)
  @DisplayName("every refusal a player can be shown has English text to show them")
  void everyRefusalHasEnglishText(final RefusalReason reason) {
    assertTrue(
        EnglishText.hasTextFor(reason.translationKey()),
        reason + " has no shipped text for " + reason.translationKey());
  }
}
