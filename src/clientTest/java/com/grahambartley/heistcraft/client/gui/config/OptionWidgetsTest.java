package com.grahambartley.heistcraft.client.gui.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.heistcraft.config.option.IntOption;
import com.grahambartley.heistcraft.config.option.ServerConfigOptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OptionWidgetsTest {

  private static IntOption<?> intOption(final String id) {
    return assertInstanceOf(IntOption.class, ServerConfigOptions.named(id).orElseThrow());
  }

  @ParameterizedTest
  @CsvSource({"20,true", "'',true", "-1,false", "2.5,false", "ten,false"})
  @DisplayName("a number field only takes digits, so a typed value is never a sign or a fraction")
  void numberFieldsTakeOnlyDigits(final String text, final boolean accepted) {
    assertEquals(accepted, OptionWidgets.isNumberText(text));
  }

  @ParameterizedTest
  @CsvSource({
    "locks.keyringCapacity,true",
    "size.maxDoorHeight,false",
    "locks.pickDuration.iron,false"
  })
  @DisplayName("an option with both ends slides, and one with no ceiling is typed")
  void onlyBoundedOptionsSlide(final String id, final boolean slides) {
    assertEquals(slides, OptionWidgets.slides(intOption(id)));
  }

  @Test
  @DisplayName("a typed number can never grow past what a whole number holds")
  void typedNumbersStayWhole() {
    assertEquals(Integer.toString(IntOption.UNBOUNDED).length() - 1, OptionWidgets.LONGEST_NUMBER);
  }
}
