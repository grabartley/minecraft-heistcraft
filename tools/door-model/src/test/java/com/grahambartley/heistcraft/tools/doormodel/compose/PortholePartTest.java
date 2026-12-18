package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PortholePartTest {

  private final PortholePart part = new PortholePart();

  private List<Map<String, Object>> porthole(final String rest) {
    return part.cubes(
        Recipes.of("{'part':'porthole','material':'r','size':10,'rim':2,'y':20" + rest + "}"),
        Recipes.framed(1, 2));
  }

  @Test
  void theBandsMakeARoundRingThatIsWidestAcrossTheMiddle() {
    final List<PortholePart.Band> bands = PortholePart.bands(20, 5, 3, 1);
    assertEquals(15, bands.get(0).up().from());
    assertEquals(25, bands.get(bands.size() - 1).up().to());
    final double widest = bands.stream().mapToDouble(PortholePart.Band::outer).max().orElseThrow();
    assertEquals(5, widest);
    assertEquals(0, bands.get(0).inner());
    assertTrue(bands.get(0).outer() < widest);
    for (int i = 0; i < bands.size(); i++) {
      final PortholePart.Band band = bands.get(i);
      final PortholePart.Band mirror = bands.get(bands.size() - 1 - i);
      assertEquals(band.outer(), mirror.outer());
      assertEquals(band.inner(), mirror.inner());
      assertEquals(band.up().length(), mirror.up().length());
    }
  }

  @Test
  void bandsOfTheSameWidthAreOneBand() {
    final List<PortholePart.Band> bands = PortholePart.bands(20, 5, 3, 1);
    for (int i = 1; i < bands.size(); i++) {
      final PortholePart.Band before = bands.get(i - 1);
      final PortholePart.Band band = bands.get(i);
      assertTrue(before.outer() != band.outer() || before.inner() != band.inner());
      assertEquals(before.up().to(), band.up().from());
    }
  }

  @Test
  void cutsAHoleForEveryBandAndCarvesTheSlabRoundIt() {
    final List<Map<String, Object>> cubes = porthole("");
    final long holes = cubes.stream().filter(cube -> Carving.HOLE.equals(cube.get("name"))).count();
    assertEquals(PortholePart.bands(20, 5, 3, 1).size(), holes);
    final List<Map<String, Object>> slab = new ArrayList<>(cubes);
    slab.add(Cubes.carved(Cubes.cube("s", new Span(0, 3), new Span(0, 32), new Span(0, 16))));
    final List<Map<String, Object>> carved = Carving.carve(slab);
    for (final Map<String, Object> cube : PartCubes.named(carved, "s")) {
      final double up = (PartCubes.from(cube, 1) + PartCubes.to(cube, 1)) / 2;
      final double along = (PartCubes.from(cube, 2) + PartCubes.to(cube, 2)) / 2;
      final boolean inside = Math.abs(up - 20) < 3 && Math.abs(along - 8) < 3;
      assertFalse(inside, "no slab is left in the glass: " + cube);
    }
  }

  @Test
  void theGlassSitsInsideTheLeafBehindTheRimWithAGlint() {
    final List<Map<String, Object>> cubes = porthole("");
    final List<Map<String, Object>> panes = PartCubes.named(cubes, DoorMaterials.GLASS);
    assertFalse(panes.isEmpty());
    for (final Map<String, Object> glass : panes) {
      assertEquals(List.of("west", "east"), glass.get("keep"));
      assertEquals(1, PartCubes.from(glass, 0));
      assertEquals(2, PartCubes.to(glass, 0));
      for (final Map<String, Object> rim : PartCubes.named(cubes, "r")) {
        final boolean apart =
            PartCubes.to(glass, 1) <= PartCubes.from(rim, 1)
                || PartCubes.from(glass, 1) >= PartCubes.to(rim, 1)
                || PartCubes.to(glass, 2) <= PartCubes.from(rim, 2)
                || PartCubes.from(glass, 2) >= PartCubes.to(rim, 2);
        assertTrue(apart, "no glass is buried in the rim: " + glass + " " + rim);
      }
    }
    assertFalse(PartCubes.named(cubes, DoorMaterials.GLINT_LONG).isEmpty(), "a pane has a glint");
  }

  @Test
  void everyGlintStrokeLiesInsideTheHollowOfTheRim() {
    for (final int size : List.of(10, 12, 16, 22)) {
      final List<Map<String, Object>> cubes =
          part.cubes(
              Recipes.of("{'part':'porthole','material':'r','size':" + size + ",'rim':2,'y':40}"),
              Recipes.framed(2, 4));
      final double hollow = size / 2.0 - 2;
      final List<Map<String, Object>> strokes =
          new ArrayList<>(PartCubes.named(cubes, DoorMaterials.GLINT_LONG));
      strokes.addAll(PartCubes.named(cubes, DoorMaterials.GLINT_SHORT));
      assertFalse(strokes.isEmpty());
      for (final Map<String, Object> stroke : strokes) {
        assertTrue(PortholePart.insideCircle(stroke, 40, 16, hollow), size + " " + stroke);
      }
    }
  }

  @Test
  void theRimStandsProudOfBothFacesAndStaysInTheLeaf() {
    for (final Map<String, Object> rim : PartCubes.named(porthole(""), "r")) {
      assertEquals(-0.45, PartCubes.from(rim, 0));
      assertEquals(3.45, PartCubes.to(rim, 0));
      assertTrue(PartCubes.from(rim, 2) >= 3 && PartCubes.to(rim, 2) <= 13);
    }
  }

  @Test
  void boltsSitOnTheRimOnBothFaces() {
    final List<Map<String, Object>> bolts =
        PartCubes.named(porthole(",'bolts':{'material':'b','count':4}"), "b");
    assertEquals(8, bolts.size());
    for (final Map<String, Object> bolt : bolts) {
      final double up = (PartCubes.from(bolt, 1) + PartCubes.to(bolt, 1)) / 2 - 20;
      final double along = (PartCubes.from(bolt, 2) + PartCubes.to(bolt, 2)) / 2 - 8;
      final double reach = Math.hypot(up, along);
      assertTrue(reach > 3 && reach < 5, "a bolt sits on the rim: " + bolt);
    }
  }

  @ParameterizedTest
  @CsvSource({"10, 4", "10, 29", "20, 16", "14, 20"})
  void refusesAPortholeThatLeavesTheOpening(final int size, final int y) {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            part.cubes(
                Recipes.of(
                    "{'part':'porthole','material':'r','size':" + size + ",'rim':2,'y':" + y + "}"),
                Recipes.framed(1, 2)));
  }

  @Test
  void refusesAPortholeThatCrossesARail() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            part.cubes(
                Recipes.of("{'part':'porthole','material':'r','size':10,'rim':2,'y':20}"),
                LeafLayout.of(
                    Recipes.of(
                        "{'stile':2,'topRail':2,'bottomRail':2,'rails':{'at':[20],'thickness':2}}"),
                    new LeafSize(1, 2))));
  }
}
