package com.grahambartley.moredoors.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.lock.PinFeel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class PickCuesTest {

  @Test
  @DisplayName("a binding pin scrapes higher the closer it gets to its shear line")
  void theScrapeRisesWithCloseness() {
    final float far = PickCues.scrape(PinFeel.BINDING, 0, 1, 0.0f).orElseThrow().pitch();
    final float near = PickCues.scrape(PinFeel.BINDING, 6, 7, 0.9f).orElseThrow().pitch();

    assertTrue(near > far);
  }

  @Test
  @DisplayName("a springy pin always scrapes at the same low pitch")
  void aSpringyPinGivesNothingAway() {
    assertEquals(
        PickCues.SCRAPE_LOWEST, PickCues.scrape(PinFeel.SPRINGY, 0, 4, 0.9f).orElseThrow().pitch());
  }

  @Test
  @DisplayName("a pin that did not rise makes no scrape")
  void noRiseNoScrape() {
    assertTrue(PickCues.scrape(PinFeel.BINDING, 5, 5, 0.5f).isEmpty());
    assertTrue(PickCues.scrape(PinFeel.BINDING, 5, 2, 0.5f).isEmpty());
  }

  @ParameterizedTest
  @EnumSource(
      value = PinFeel.class,
      names = {"SEIZED", "SET", "OVERSET"})
  @DisplayName("a pin that cannot move makes no scrape")
  void aStuckPinMakesNoScrape(final PinFeel feel) {
    assertTrue(PickCues.scrape(feel, 0, 5, 0.5f).isEmpty());
  }

  @Test
  @DisplayName("rising strain creaks on a beat, higher as it nears the slip")
  void strainCreaksAsItRises() {
    final float low = PickCues.creak(0.1f, 0.2f, 0).orElseThrow().pitch();
    final float high = PickCues.creak(0.8f, 0.9f, PickCues.CREAK_EVERY).orElseThrow().pitch();

    assertTrue(high > low);
    assertTrue(PickCues.creak(0.1f, 0.2f, 1).isEmpty());
  }

  @Test
  @DisplayName("strain that is easing makes no creak")
  void easingIsQuiet() {
    assertTrue(PickCues.creak(0.5f, 0.4f, 0).isEmpty());
    assertTrue(PickCues.creak(0.0f, 0.0f, 0).isEmpty());
  }
}
