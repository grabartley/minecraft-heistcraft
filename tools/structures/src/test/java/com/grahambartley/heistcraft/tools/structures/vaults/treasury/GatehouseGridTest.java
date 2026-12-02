package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class GatehouseGridTest {

  static Stream<Arguments> measures() {
    return Stream.of(
        Arguments.of(GatehouseGrid.x(0), 4),
        Arguments.of(GatehouseGrid.y(0), 6),
        Arguments.of(GatehouseGrid.z(13), 17),
        Arguments.of(GatehouseGrid.W, 37),
        Arguments.of(GatehouseGrid.H, 82),
        Arguments.of(GatehouseGrid.D, 31),
        Arguments.of(GatehouseGrid.DECK, 14),
        Arguments.of(GatehouseGrid.ROOF, 28),
        Arguments.of(GatehouseGrid.HX0, 6),
        Arguments.of(GatehouseGrid.HX1, 30),
        Arguments.of(GatehouseGrid.HZ0, 5),
        Arguments.of(GatehouseGrid.HZ1, 29));
  }

  @ParameterizedTest
  @MethodSource("measures")
  void placesTheHallInsideTheTemplate(final int actual, final int expected) {
    assertEquals(expected, actual);
  }
}
