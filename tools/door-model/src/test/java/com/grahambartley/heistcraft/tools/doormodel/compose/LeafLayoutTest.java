package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class LeafLayoutTest {

  private static final Map<String, Object> PANELLED =
      Recipes.of(
          "{'stile':{'by':'scale','values':[2,3,3,4,4]},'topRail':2,'bottomRail':4,"
              + "'rails':{'at':{'by':'height','values':[[],[12],[16,-11],[21,51],[25,63]]},"
              + "'thickness':2},"
              + "'mullions':{'count':{'by':'width','values':[0,0,0,2,2]},'thickness':2}}");

  static List<LeafSize> sizes() {
    return LeafFrame.STANDING.sizes();
  }

  @Test
  void aLeafWithNoLayoutIsOneBay() {
    final LeafLayout layout = Recipes.plain(3, 4);
    assertEquals(List.of(new Bay(new Span(0, 48), new Span(0, 64), 0, 0, 1, 1)), layout.bays());
  }

  @Test
  void readsTheFrameForTheLeaf() {
    final LeafLayout layout = LeafLayout.of(PANELLED, new LeafSize(5, 5));
    assertEquals(4, layout.stile());
    assertEquals(new Span(4, 76), layout.openingAlong());
    assertEquals(new Span(4, 78), layout.openingUp());
  }

  @Test
  void placesRailsWhereTheRecipeSaysAndCountsFromTheTop() {
    final LeafLayout layout = LeafLayout.of(PANELLED, new LeafSize(1, 3));
    assertEquals(List.of(new Span(15, 17), new Span(36, 38)), layout.rails());
  }

  @Test
  void spreadsCountedMullionsEvenly() {
    final LeafLayout layout = LeafLayout.of(PANELLED, new LeafSize(5, 5));
    assertEquals(2, layout.mullions().size());
    final List<Span> columns = LeafLayout.between(layout.openingAlong(), layout.mullions());
    assertEquals(3, columns.size());
    assertEquals(columns.get(0).length(), columns.get(2).length(), 1.0);
  }

  @ParameterizedTest
  @MethodSource("sizes")
  void everySizeGetsBaysThatFillTheOpeningWithoutOverlap(final LeafSize size) {
    final LeafLayout layout = LeafLayout.of(PANELLED, size);
    final List<Bay> bays = layout.bays();
    final Bay first = bays.get(0);
    assertEquals(first.columns() * first.rows(), bays.size());
    assertEquals((layout.rails().size() + 1) * (layout.mullions().size() + 1), bays.size());
    double area = 0;
    for (final Bay bay : bays) {
      assertTrue(bay.along().length() > 0 && bay.up().length() > 0, size.id());
      assertTrue(bay.along().from() >= layout.openingAlong().from(), size.id());
      assertTrue(bay.up().to() <= layout.openingUp().to(), size.id());
      area += bay.along().length() * bay.up().length();
    }
    final double dividers =
        layout.rails().stream().mapToDouble(Span::length).sum() * layout.openingAlong().length()
            + layout.mullions().stream().mapToDouble(Span::length).sum()
                * (layout.openingUp().length()
                    - layout.rails().stream().mapToDouble(Span::length).sum());
    assertEquals(
        layout.openingAlong().length() * layout.openingUp().length(), area + dividers, 1e-6);
  }

  @Test
  void refusesADividerThatDoesNotFit() {
    final LeafSize size = new LeafSize(1, 2);
    assertThrows(
        IllegalArgumentException.class,
        () -> LeafLayout.of(Recipes.of("{'rails':{'at':[40]}}"), size));
    assertThrows(
        IllegalArgumentException.class,
        () -> LeafLayout.of(Recipes.of("{'rails':{'at':[10,11]}}"), size));
  }

  @Test
  void rowsUpSpansTheNamedRowsOfBays() {
    final LeafLayout layout = LeafLayout.of(PANELLED, new LeafSize(1, 3));
    assertEquals(new Span(4, 15), layout.rowsUp("bottom"));
    assertEquals(new Span(38, 46), layout.rowsUp("top"));
    assertEquals(new Span(17, 46), layout.rowsUp("upper"));
    assertEquals(new Span(4, 36), layout.rowsUp("lower"));
    assertEquals(new Span(4, 46), layout.rowsUp("all"));
  }

  @Test
  void rowsUpRefusesRowsTheLeafDoesNotHave() {
    assertThrows(IllegalArgumentException.class, () -> Recipes.plain(1, 2).rowsUp("upper"));
  }
}
