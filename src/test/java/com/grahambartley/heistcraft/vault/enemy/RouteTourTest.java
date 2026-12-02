package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RouteTourTest {

  private static List<Integer> tour(final List<Integer> stops) {
    return RouteTour.order(
        stops, Comparator.naturalOrder(), (from, to) -> (double) Math.abs(from - to));
  }

  @Test
  void orderDoesNotDependOnTheOrderStopsWereStored() {
    assertEquals(tour(List.of(9, 1, 5, 2)), tour(List.of(2, 5, 1, 9)));
  }

  @Test
  void walksToTheNearestUnvisitedStop() {
    assertEquals(List.of(1, 2, 5, 9), tour(List.of(9, 1, 5, 2)));
  }

  @Test
  void noStopsMakeNoRoute() {
    assertEquals(List.of(), tour(List.of()));
  }

  @ParameterizedTest
  @CsvSource({"0,3,1", "1,3,2", "2,3,0", "0,1,0", "0,0,0"})
  void nextWrapsToTheStart(final int index, final int size, final int expected) {
    assertEquals(expected, RouteTour.next(index, size));
  }
}
