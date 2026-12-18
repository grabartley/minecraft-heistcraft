package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BandsPartTest {

  private final BandsPart part = new BandsPart();

  @Test
  void aBandRunsFromTheHingeAndCountsFromTheTop() {
    assertEquals(
        List.of(
            Recipes.of("{'name':'m','from':[-0.4,5,0],'to':[3.4,7,16]}"),
            Recipes.of("{'name':'m','from':[-0.4,25,0],'to':[3.4,27,16]}")),
        part.cubes(
            Recipes.of("{'part':'bands','material':'m','at':[6,-6],'proud':0.4}"),
            Recipes.plain(1, 2)));
  }

  @ParameterizedTest
  @CsvSource({
    "hinge, 0.75, 0, 36",
    "handle, 0.75, 12, 48",
    "middle, 4, 22, 26",
    "hinge, 20, 0, 20",
    "hinge, 90, 0, 48"
  })
  void aBandIsAsLongAsAskedAndNeverLongerThanTheLeaf(
      final String side, final double length, final double from, final double to) {
    assertEquals(
        new Span(from, to),
        BandsPart.along(
            Recipes.of("{'side':'" + side + "','length':" + length + "}"), new LeafSize(3, 2)));
  }

  @Test
  void aShortThickBandEndsInANarrowTip() {
    final List<Map<String, Object>> cubes =
        part.cubes(
            Recipes.of(
                "{'part':'bands','material':'m','at':[8],'thickness':4,'length':0.5,'tip':3}"),
            Recipes.plain(2, 2));
    assertEquals(Recipes.of("{'name':'m','from':[-0.3,7,16],'to':[3.3,9,19]}"), cubes.get(1));
  }

  @Test
  void studsSitEvenlyOnBothFacesOfTheBand() {
    final List<Map<String, Object>> studs =
        PartCubes.named(
            part.cubes(
                Recipes.of(
                    "{'part':'bands','material':'m','at':[8],'proud':0.4,"
                        + "'studs':{'material':'s','spacing':8,'proud':0.1}}"),
                Recipes.plain(1, 2)),
            "s");
    assertEquals(
        List.of(
            Recipes.of("{'name':'s','from':[-0.5,7.5,3.5],'to':[-0.4,8.5,4.5]}"),
            Recipes.of("{'name':'s','from':[3.4,7.5,3.5],'to':[3.5,8.5,4.5]}"),
            Recipes.of("{'name':'s','from':[-0.5,7.5,11.5],'to':[-0.4,8.5,12.5]}"),
            Recipes.of("{'name':'s','from':[3.4,7.5,11.5],'to':[3.5,8.5,12.5]}")),
        studs);
  }

  @Test
  void aBandWithNoMaterialIsARowOfStudsOnTheBoards() {
    final List<Map<String, Object>> cubes =
        part.cubes(
            Recipes.of("{'part':'bands','at':[8],'studs':{'material':'s','spacing':16}}"),
            Recipes.plain(1, 2));
    assertEquals(2, cubes.size());
    assertEquals(0.0, PartCubes.to(cubes.get(0), 0));
  }

  @Test
  void refusesASideItDoesNotKnowAndATipOnAMiddleBand() {
    assertThrows(
        IllegalArgumentException.class,
        () -> BandsPart.along(Recipes.of("{'side':'top'}"), new LeafSize(3, 2)));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            part.cubes(
                Recipes.of(
                    "{'part':'bands','material':'m','at':[8],'thickness':4,'length':8,'side':'middle','tip':2}"),
                Recipes.plain(2, 2)));
  }
}
