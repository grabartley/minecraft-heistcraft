package com.grahambartley.heistcraft.passive;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class CutsTest {

  static Stream<Arguments> cuts() {
    return Stream.of(
        Arguments.of(List.of(), 1.0),
        Arguments.of(List.of(0.3), 0.7),
        Arguments.of(List.of(0.5, 0.5), 0.25),
        Arguments.of(List.of(0.8), 0.2),
        Arguments.of(List.of(0.75, 0.75), 0.2),
        Arguments.of(List.of(1.0), 0.2),
        Arguments.of(List.of(-0.5), 1.0),
        Arguments.of(List.of(1.5, 1.5), 0.2));
  }

  @ParameterizedTest(name = "{0} leaves {1}")
  @MethodSource("cuts")
  @DisplayName("cuts multiply together and never take more than 80% in all")
  void left(final List<Double> shares, final double left) {
    assertEquals(left, Cuts.left(shares), 1e-9);
  }

  @ParameterizedTest(name = "{1} of a usual {0}, with {2} left, is {3}")
  @CsvSource({
    "10, 10, 0.7, 7",
    "10, 5, 0.7, 3.5",
    "10, 2.5, 0.7, 2",
    "10, 1.5, 0.7, 1.5",
    "10, 14, 0.7, 9.8",
    "0, 0, 0.7, 0"
  })
  @DisplayName("a cut on top of others stops at 80% off the usual number, and never adds any back")
  void after(
      final double usual, final double alreadyCut, final double left, final double expected) {
    assertEquals(expected, Cuts.after(usual, alreadyCut, left), 1e-9);
  }
}
