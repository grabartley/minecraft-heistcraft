package com.grahambartley.moredoors.tools.doormodel.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ArgsTest {

  private static String failure(final Runnable call) {
    return assertThrows(UsageException.class, call::run).getMessage();
  }

  @Test
  void theFirstWordIsTheCommand() {
    assertEquals("sliceDoor", Args.parse("sliceDoor", "--style", "barn_door").command());
    assertEquals("doorEdges", Args.parse("doorEdges").command());
  }

  @Test
  void noWordsAsksForACommand() {
    assertEquals("Name a command.", failure(Args::parse));
  }

  @Test
  void aWordWithoutDashesIsRejected() {
    assertEquals(
        "Expected an option starting with --, got style",
        failure(() -> Args.parse("sliceDoor", "style", "barn_door")));
  }

  @Test
  void aValueFollowsItsOption() {
    final Args args = Args.parse("x", "--style", "barn_door", "--head", "-1");
    assertEquals("barn_door", args.required("style", "e"));
    assertEquals("-1", args.optional("head", "0"));
  }

  @Test
  void anOptionWithNoValueIsTrue() {
    final Args args = Args.parse("x", "--framed", "--cull", "--style", "s", "--noPanel");
    assertTrue(args.flag("framed"));
    assertTrue(args.flag("cull"));
    assertTrue(args.flag("noPanel"));
    assertEquals("s", args.required("style", "e"));
  }

  @Test
  void aRepeatedOptionKeepsTheLastValue() {
    assertEquals("b", Args.parse("x", "--style", "a", "--style", "b").required("style", "e"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", " "})
  void requiredNamesTheMissingOptionWithAnExample(final String blank) {
    final String expected = "Missing -Pstyle. For example: -Pstyle=oak_vault_door";
    assertEquals(expected, failure(() -> Args.parse("x").required("style", "oak_vault_door")));
    assertEquals(
        expected,
        failure(() -> Args.parse("x", "--style", blank).required("style", "oak_vault_door")));
  }

  @Test
  void givenIsTrueForAnyOptionOnTheLine() {
    final Args args = Args.parse("x", "--dyes", "", "--flap");
    assertTrue(args.given("dyes"));
    assertTrue(args.given("flap"));
    assertFalse(args.given("wall"));
  }

  @Test
  void optionalFallsBackWhenMissingOrBlank() {
    assertEquals("fb", Args.parse("x").optional("wall", "fb"));
    assertEquals("fb", Args.parse("x", "--wall", " ").optional("wall", "fb"));
    assertEquals(null, Args.parse("x").optional("wall", null));
    assertEquals("block/stone", Args.parse("x", "--wall", "block/stone").optional("wall", "fb"));
  }

  @ParameterizedTest
  @CsvSource(
      value = {"NONE, false", "'', false", "false, false", "true, true"},
      nullValues = "NONE")
  void flagReadsTrueOrFalse(final String value, final boolean expected) {
    final Args args =
        value == null ? Args.parse("x") : Args.parse("x", "--cull", value.isEmpty() ? " " : value);
    assertEquals(expected, args.flag("cull"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"yes", "1", "TRUE"})
  void flagRejectsAnythingElse(final String value) {
    assertEquals(
        "-Pcull takes true or false, not " + value,
        failure(() -> Args.parse("x", "--cull", value).flag("cull")));
  }

  @Test
  void numberReadsAWholeNumberOrFallsBack() {
    assertEquals(7, Args.parse("x", "--ring", "7").number("ring", 2));
    assertEquals(-3, Args.parse("x", "--ring", "-3").number("ring", 2));
    assertEquals(2, Args.parse("x").number("ring", 2));
    assertEquals(2, Args.parse("x", "--ring", " ").number("ring", 2));
  }

  @ParameterizedTest
  @ValueSource(strings = {"1.5", "two", "true"})
  void numberRejectsAnythingButAWholeNumber(final String value) {
    assertEquals(
        "-Pring takes a whole number, not " + value,
        failure(() -> Args.parse("x", "--ring", value).number("ring", 2)));
  }

  @Test
  void decimalReadsANumberOrFallsBack() {
    assertEquals(0.25, Args.parse("x", "--head", "0.25").decimal("head", 0));
    assertEquals(45.0, Args.parse("x", "--degrees", "45").decimal("degrees", 0));
    assertEquals(0.5, Args.parse("x").decimal("head", 0.5));
  }

  @Test
  void aBareDecimalOptionIsRejectedAsNotANumber() {
    assertEquals(
        "-Phead takes a number, not true",
        failure(() -> Args.parse("x", "--head").decimal("head", 0)));
  }

  @Test
  void decimalRejectsText() {
    assertEquals(
        "-Phead takes a number, not half",
        failure(() -> Args.parse("x", "--head", "half").decimal("head", 0)));
  }
}
