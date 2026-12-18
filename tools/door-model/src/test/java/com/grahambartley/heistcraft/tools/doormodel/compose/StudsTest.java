package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StudsTest {

  @Test
  void readsItsSettingsWithDefaults() {
    assertEquals(
        new Studs("n", 1, 0.15, 6), Studs.of(Recipes.of("{'material':'n'}"), new LeafSize(1, 2)));
    assertEquals(
        new Studs("n", 2, 0.3, 8),
        Studs.of(
            Recipes.of("{'material':'n','size':2,'proud':0.3,'spacing':8}"), new LeafSize(1, 2)));
  }

  @Test
  void aStudSitsOnBothFacesAboveWhatItStandsOn() {
    final List<Map<String, Object>> cubes = new Studs("n", 2, 0.2, 6).at(0.3, 10, 5);
    assertEquals(
        List.of(
            Recipes.of("{'name':'n','from':[-0.5,9,4],'to':[-0.3,11,6]}"),
            Recipes.of("{'name':'n','from':[3.3,9,4],'to':[3.5,11,6]}")),
        cubes);
  }

  @ParameterizedTest
  @CsvSource({"7.8, 8", "13.6, 13.5", "19.4, 19.5", "2, 2"})
  void snapsToTheNearestHalfPixel(final double at, final double snapped) {
    assertEquals(snapped, Studs.snapped(at));
  }
}
