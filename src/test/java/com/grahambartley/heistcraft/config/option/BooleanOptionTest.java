package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class BooleanOptionTest {

  private static final BooleanOption<Boolean> OPTION =
      new BooleanOption<>("test.flag", subject -> subject, (subject, value) -> value);

  @Test
  @DisplayName("an option shows its value the way a command types it")
  void showsItsValue() {
    assertEquals("true", OPTION.displayValue(true));
    assertEquals("false", OPTION.displayValue(false));
  }

  @ParameterizedTest
  @CsvSource({"true,true", "false,false"})
  @DisplayName("true or false is written through the option's writer")
  void acceptsTrueOrFalse(final String value, final boolean expected) {
    assertEquals(
        expected,
        assertInstanceOf(ConfigChange.Accepted.class, OPTION.propose(!expected, value)).value());
  }

  @ParameterizedTest
  @ValueSource(strings = {"yes", "TRUE", "1", ""})
  @DisplayName("anything else is refused, naming the option")
  void refusesAnythingElse(final String value) {
    final ConfigChange.Rejected<?> rejected =
        assertInstanceOf(ConfigChange.Rejected.class, OPTION.propose(true, value));
    final TranslatableTextContent content =
        assertInstanceOf(TranslatableTextContent.class, rejected.reason().getContent());

    assertEquals(BooleanOption.NOT_A_FLAG_KEY, content.getKey());
  }

  @Test
  @DisplayName("an option with a blank id cannot be built")
  void refusesABlankId() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new BooleanOption<Boolean>(" ", subject -> subject, (subject, value) -> value));
  }
}
