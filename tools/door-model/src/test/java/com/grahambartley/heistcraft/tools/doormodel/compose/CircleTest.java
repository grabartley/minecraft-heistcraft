package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class CircleTest {

  @Test
  void theBandsMakeARoundRingThatIsWidestAcrossTheMiddle() {
    final List<Circle.Band> bands = Circle.bands(20, 5, 3);
    assertEquals(15, bands.get(0).up().from());
    assertEquals(25, bands.get(bands.size() - 1).up().to());
    final double widest = bands.stream().mapToDouble(Circle.Band::outer).max().orElseThrow();
    assertEquals(5, widest);
    assertEquals(0, bands.get(0).inner());
    assertTrue(bands.get(0).outer() < widest);
    for (int i = 0; i < bands.size(); i++) {
      final Circle.Band band = bands.get(i);
      final Circle.Band mirror = bands.get(bands.size() - 1 - i);
      assertEquals(band.outer(), mirror.outer());
      assertEquals(band.inner(), mirror.inner());
      assertEquals(band.up().length(), mirror.up().length());
    }
  }

  @Test
  void bandsOfTheSameWidthAreOneBand() {
    final List<Circle.Band> bands = Circle.bands(20, 5, 3);
    for (int i = 1; i < bands.size(); i++) {
      final Circle.Band before = bands.get(i - 1);
      final Circle.Band band = bands.get(i);
      assertTrue(before.outer() != band.outer() || before.inner() != band.inner());
      assertEquals(before.up().to(), band.up().from());
    }
  }

  @Test
  void aFullBandIsOneSpanAndARingBandIsTwo() {
    assertEquals(
        List.of(new Span(17, 23)), Circle.across(new Circle.Band(new Span(0, 1), 3, 0), 20));
    assertEquals(
        List.of(new Span(17, 19), new Span(21, 23)),
        Circle.across(new Circle.Band(new Span(0, 1), 3, 1), 20));
  }

  @Test
  void noBandReachesPastTheRadius() {
    for (final double radius : List.of(3.5, 3.75, 4.5, 7.5)) {
      for (final Circle.Band band : Circle.bands(20, radius, radius - 1)) {
        assertTrue(band.outer() <= radius, radius + " " + band);
        assertTrue(band.inner() <= radius - 1, radius + " " + band);
      }
    }
  }

  @Test
  void hiddenBandsJoinOnlyWhereTheHoleIsTheSameWidthAndKeepTheNarrowerRim() {
    final List<Circle.Band> hidden =
        Circle.hidden(
            List.of(
                new Circle.Band(new Span(0, 1), 3, 0),
                new Circle.Band(new Span(1, 2), 4, 2),
                new Circle.Band(new Span(2, 4), 5, 2),
                new Circle.Band(new Span(4, 5), 4, 1)));
    assertEquals(
        List.of(
            new Circle.Band(new Span(0, 1), 3, 0),
            new Circle.Band(new Span(1, 4), 4, 2),
            new Circle.Band(new Span(4, 5), 4, 1)),
        hidden);
  }
}
