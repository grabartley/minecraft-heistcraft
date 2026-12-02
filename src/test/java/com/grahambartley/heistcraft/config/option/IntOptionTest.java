package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class IntOptionTest {

  private static final IntOption<Integer> CLOSED =
      new IntOption<>("test.closed", 1, 64, subject -> subject, IntOptionTest::accept);
  private static final IntOption<Integer> OPEN =
      new IntOption<>(
          "test.open", 2, IntOption.UNBOUNDED, subject -> subject, IntOptionTest::accept);

  private static ConfigChange<Integer> accept(final Integer subject, final Integer value) {
    return ConfigChange.accepted(value);
  }

  private static TranslatableTextContent refusal(final ConfigChange<Integer> change) {
    return assertInstanceOf(
        TranslatableTextContent.class,
        assertInstanceOf(ConfigChange.Rejected.class, change).reason().getContent());
  }

  @ParameterizedTest
  @CsvSource({"1,true", "64,true", "0,false", "65,false"})
  @DisplayName("an option accepts both of its ends and nothing outside them")
  void acceptsItsEnds(final int value, final boolean accepted) {
    assertEquals(accepted, CLOSED.accepts(value));
  }

  @Test
  @DisplayName("only an option with no ceiling is unbounded")
  void knowsWhetherItIsUnbounded() {
    assertTrue(OPEN.isUnbounded());
    assertFalse(CLOSED.isUnbounded());
  }

  @Test
  @DisplayName("a value in range reaches the option's writer")
  void writesAValueInRange() {
    assertEquals(
        20, assertInstanceOf(ConfigChange.Accepted.class, CLOSED.propose(12, " 20 ")).value());
  }

  @ParameterizedTest
  @ValueSource(strings = {"0", "65"})
  @DisplayName("a value outside a closed range is refused with both ends")
  void refusesOutsideAClosedRange(final String value) {
    final TranslatableTextContent content = refusal(CLOSED.propose(12, value));

    assertEquals(IntOption.BETWEEN_KEY, content.getKey());
    assertEquals(1, content.getArgs()[1]);
    assertEquals(64, content.getArgs()[2]);
  }

  @Test
  @DisplayName("a value below an open range is refused with the floor it must reach")
  void refusesBelowAnOpenRange() {
    final TranslatableTextContent content = refusal(OPEN.propose(5, "1"));

    assertEquals(IntOption.AT_LEAST_KEY, content.getKey());
    assertEquals(2, content.getArgs()[1]);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "tall", "3.5", "99999999999"})
  @DisplayName("something that is not a whole number is refused as such")
  void refusesWhatIsNotANumber(final String value) {
    assertEquals(IntOption.NOT_A_NUMBER_KEY, refusal(OPEN.propose(5, value)).getKey());
  }

  @Test
  @DisplayName("an option shows its value as a plain number")
  void showsItsValue() {
    assertEquals("12", CLOSED.displayValue(12));
  }

  @Test
  @DisplayName("an option whose floor is above its ceiling cannot be built")
  void refusesAnInvertedRange() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new IntOption<Integer>("test.bad", 5, 4, subject -> subject, IntOptionTest::accept));
  }
}
