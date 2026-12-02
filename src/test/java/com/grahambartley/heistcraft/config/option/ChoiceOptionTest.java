package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ChoiceOptionTest {

  private static final ChoiceOption<String> OPTION =
      new ChoiceOption<>("section.pick", List.of("a", "b"), value -> value, (old, value) -> value);

  @ParameterizedTest
  @ValueSource(strings = {"a", "b"})
  @DisplayName("a listed choice is accepted")
  void acceptsAListedChoice(final String value) {
    assertEquals(new ConfigChange.Accepted<>(value), OPTION.propose("a", value));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "c", "A"})
  @DisplayName("anything else is refused")
  void refusesAnythingElse(final String value) {
    assertInstanceOf(ConfigChange.Rejected.class, OPTION.propose("a", value));
  }

  @Test
  @DisplayName("the value shown is the one held")
  void displaysItsValue() {
    assertEquals("b", OPTION.displayValue("b"));
  }

  @Test
  @DisplayName("an option with nothing to choose from cannot exist")
  void needsAChoice() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new ChoiceOption<String>("section.pick", List.of(), v -> v, (old, v) -> v));
  }

  @Test
  @DisplayName("the refusal has English text")
  void refusalHasText() {
    assertTrue(EnglishText.hasTextFor(ChoiceOption.NOT_A_CHOICE_KEY));
  }
}
