package com.grahambartley.heistcraft.tools.doormodel.num;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class PyTest {

  static Stream<Arguments> arithmetic() {
    return Stream.of(
        Arguments.of(Py.add(2L, 3), 5L),
        Arguments.of(Py.add(0.1, 0.2), 0.30000000000000004),
        Arguments.of(Py.add(1L, 0.5), 1.5),
        Arguments.of(Py.sub(3, 5L), -2L),
        Arguments.of(Py.sub(3L, 0.5), 2.5),
        Arguments.of(Py.mul(4, 6), 24L),
        Arguments.of(Py.mul(2L, 0.25), 0.5),
        Arguments.of(Py.neg(7), -7L),
        Arguments.of(Py.neg(1.5), -1.5),
        Arguments.of(Py.neg(0.0), -0.0),
        Arguments.of(Py.mod(-7L, 3L), 2L),
        Arguments.of(Py.mod(7, -3), -2L),
        Arguments.of(Py.mod(-7.5, 2L), 0.5),
        Arguments.of(Py.mod(7.5, -2.0), -0.5));
  }

  @ParameterizedTest
  @MethodSource
  void arithmetic(final Object actual, final Object expected) {
    assertEquals(expected, actual);
  }

  @ParameterizedTest
  @CsvSource({
    "-7.5, 2.0, 0.5",
    "7.5, -2.0, -0.5",
    "0.0, -3.0, -0.0",
    "-0.0, 3.0, 0.0",
    "6.0, 3.0, 0.0",
    "-6.0, 3.0, 0.0",
    "5.5, 2.5, 0.5",
    "-1e-20, 1.0, 1.0"
  })
  void floatModFollowsPythonSignsAndZeros(final double x, final double y, final double expected) {
    assertEquals(expected, Py.floatMod(x, y));
  }

  @ParameterizedTest
  @CsvSource({
    "2.675, 2, 2.67",
    "0.125, 2, 0.12",
    "0.375, 2, 0.38",
    "-2.5, 0, -2.0",
    "0.00005, 4, 0.0001",
    "0.00015, 4, 0.0001",
    "1.23456789, 4, 1.2346",
    "1e300, 4, 1e300"
  })
  void roundMatchesPythonOnTheExactBinaryValue(
      final double value, final int places, final double expected) {
    assertEquals(expected, Py.round(value, places));
  }

  static Stream<Arguments> roundSpecials() {
    return Stream.of(
        Arguments.of(3, 3L),
        Arguments.of(7L, 7L),
        Arguments.of(Double.NaN, Double.NaN),
        Arguments.of(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY),
        Arguments.of(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY));
  }

  @ParameterizedTest
  @MethodSource
  void roundSpecials(final Object value, final Object expected) {
    assertEquals(expected, Py.round(value, 2));
  }

  static Stream<Arguments> rounded() {
    return Stream.of(
        Arguments.of(3, 3L),
        Arguments.of(2.0, 2L),
        Arguments.of(2.00004, 2L),
        Arguments.of(2.00005, 2L),
        Arguments.of(2.00015, 2.0002),
        Arguments.of(-1.99996, -2L),
        Arguments.of(0.1 + 0.2, 0.3),
        Arguments.of(-0.00001, 0L),
        Arguments.of(1e16, 10000000000000000L),
        Arguments.of(9.2e18, 9200000000000000000L));
  }

  @ParameterizedTest
  @CsvSource({"-0.00001,-0.0", "0.00001,0.0", "-0.00005,-0.0001"})
  void roundKeepsTheSignOfARoundedZero(final double value, final double expected) {
    assertEquals(expected, Py.round(value, 4));
  }

  @Test
  void roundedRejectsAWholeNumberPastTheRangeOfALong() {
    assertThrows(IllegalArgumentException.class, () -> Py.rounded(1e19));
  }

  @ParameterizedTest
  @MethodSource
  void rounded(final Object value, final Object expected) {
    assertEquals(expected, Py.rounded(value));
  }

  static Stream<Arguments> truthy() {
    return Stream.of(
        Arguments.of(null, false),
        Arguments.of(true, true),
        Arguments.of(false, false),
        Arguments.of(0L, false),
        Arguments.of(0.0, false),
        Arguments.of(-0.0, false),
        Arguments.of(2L, true),
        Arguments.of(0.5, true),
        Arguments.of("", false),
        Arguments.of("0", true),
        Arguments.of(List.of(), false),
        Arguments.of(List.of(1), true),
        Arguments.of(Set.of(), false),
        Arguments.of(Map.of(), false),
        Arguments.of(Map.of("a", 1), true),
        Arguments.of(new Object(), true));
  }

  @ParameterizedTest
  @MethodSource
  void truthy(final Object value, final boolean expected) {
    assertEquals(expected, Py.truthy(value));
  }

  static Stream<Arguments> eq() {
    return Stream.of(
        Arguments.of(1L, 1.0, true),
        Arguments.of(1, 1L, true),
        Arguments.of(0.5, 0.5f, true),
        Arguments.of(1L, 2.0, false),
        Arguments.of("a", "a", true),
        Arguments.of("1", 1L, false),
        Arguments.of(null, null, true),
        Arguments.of(null, 0L, false),
        Arguments.of(List.of(1L), List.of(1L), true));
  }

  @ParameterizedTest
  @MethodSource
  void eq(final Object a, final Object b, final boolean expected) {
    assertEquals(expected, Py.eq(a, b));
  }

  @Test
  void numWidensIntegersAndLeavesOtherValues() {
    assertEquals(4L, Py.num(4));
    assertEquals(4L, Py.num(4L));
    assertEquals(2.5, Py.num(2.5));
    assertEquals("x", Py.num("x"));
  }

  @Test
  void isIntAcceptsOnlyIntAndLong() {
    assertTrue(Py.isInt(1));
    assertTrue(Py.isInt(1L));
    assertFalse(Py.isInt(1.0));
    assertFalse(Py.isInt((short) 1));
    assertFalse(Py.isInt("1"));
  }

  @Test
  void dReadsAnyNumber() {
    assertEquals(3.0, Py.d(3));
    assertEquals(3.0, Py.d(3L));
    assertEquals(0.5, Py.d(0.5f));
  }
}
