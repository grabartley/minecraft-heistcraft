package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class CircleTest {

  @Test
  void theBandsMakeARoundRingThatIsWidestAcrossTheMiddle() {
    final List<Circle.Band> bands = Circle.bands(20, 5, 3, 1);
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
    final List<Circle.Band> bands = Circle.bands(20, 5, 3, 1);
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
}
