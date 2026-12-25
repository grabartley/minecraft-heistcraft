package com.grahambartley.heistcraft.passive;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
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
}
