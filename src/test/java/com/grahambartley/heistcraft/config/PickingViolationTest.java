package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class PickingViolationTest {

  @ParameterizedTest
  @EnumSource(PickingViolation.class)
  @DisplayName("every rejection an operator can be shown has English text to show them")
  void everyViolationHasEnglishText(final PickingViolation violation) {
    assertTrue(
        EnglishText.hasTextFor(violation.translationKey()),
        violation + " has no shipped text for " + violation.translationKey());
  }
}
