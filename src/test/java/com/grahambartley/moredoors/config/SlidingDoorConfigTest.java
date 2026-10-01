package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class SlidingDoorConfigTest {

  private static Stream<Arguments> clampedSpeeds() {
    return Stream.of(
        Arguments.of(0, SlidingDoorConfig.FASTEST_SLIDE_TICKS_PER_BLOCK),
        Arguments.of(-5, SlidingDoorConfig.FASTEST_SLIDE_TICKS_PER_BLOCK),
        Arguments.of(
            SlidingDoorConfig.FASTEST_SLIDE_TICKS_PER_BLOCK,
            SlidingDoorConfig.FASTEST_SLIDE_TICKS_PER_BLOCK),
        Arguments.of(12, 12),
        Arguments.of(
            SlidingDoorConfig.SLOWEST_SLIDE_TICKS_PER_BLOCK,
            SlidingDoorConfig.SLOWEST_SLIDE_TICKS_PER_BLOCK),
        Arguments.of(1000, SlidingDoorConfig.SLOWEST_SLIDE_TICKS_PER_BLOCK));
  }

  @Test
  @DisplayName("sliding doors are on by default and slide a block in half a second")
  void documentedDefaults() {
    assertTrue(SlidingDoorConfig.DEFAULT.slidingDoorsEnabled());
    assertEquals(10, SlidingDoorConfig.DEFAULT.slideTicksPerBlock());
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("the enabled switch is kept as given")
  void enabledIsKept(final boolean enabled) {
    assertEquals(enabled, new SlidingDoorConfig(enabled, 10).slidingDoorsEnabled());
  }

  @ParameterizedTest(name = "{0} becomes {1}")
  @MethodSource("clampedSpeeds")
  @DisplayName("slide time is held inside the range where the slide reads and collision keeps up")
  void slideTimeIsClamped(final int given, final int kept) {
    assertEquals(kept, new SlidingDoorConfig(true, given).slideTicksPerBlock());
  }

  @Test
  @DisplayName("each wither changes only its own value")
  void withersChangeOnlyTheirOwnValue() {
    final SlidingDoorConfig start = new SlidingDoorConfig(true, 12);

    assertEquals(new SlidingDoorConfig(false, 12), start.withSlidingDoorsEnabled(false));
    assertEquals(new SlidingDoorConfig(true, 30), start.withSlideTicksPerBlock(30));
  }

  @Test
  @DisplayName("a full slide takes the slide time for every block the panel travels")
  void aFullSlideScalesWithTravel() {
    assertEquals(27.5, new SlidingDoorConfig(true, 10).fullTravelTicks(2.75), 1.0e-9);
  }

  @Test
  @DisplayName("with sliding turned off a door moves at once")
  void aDisabledSlideTakesNoTime() {
    assertEquals(0.0, new SlidingDoorConfig(false, 10).fullTravelTicks(2.75));
  }

  @Test
  @DisplayName("automatic doors open on approach by default")
  void automaticDoorsOpenOnApproachByDefault() {
    assertEquals(AutomaticDoorConfig.DEFAULT, SlidingDoorConfig.DEFAULT.automatic());
    assertTrue(SlidingDoorConfig.DEFAULT.opensAutomaticDoorsOnApproach());
  }

  @ParameterizedTest(name = "sliding {0}, automatic {1}")
  @CsvSource({
    "true, true, true",
    "true, false, false",
    "false, true, false",
    "false, false, false"
  })
  @DisplayName(
      "automatic doors open on approach only while both sliding and automatic opening are on")
  void automaticDoorsNeedBothSwitches(
      final boolean sliding, final boolean automatic, final boolean opens) {
    assertEquals(
        opens,
        new SlidingDoorConfig(sliding, 10, AutomaticDoorConfig.DEFAULT.withEnabled(automatic))
            .opensAutomaticDoorsOnApproach());
  }

  @Test
  @DisplayName("changing the slide options keeps the automatic options, and the other way round")
  void changesKeepTheOtherOptions() {
    final AutomaticDoorConfig automatic = new AutomaticDoorConfig(false, 6);
    final SlidingDoorConfig start = new SlidingDoorConfig(true, 12, automatic);

    assertEquals(automatic, start.withSlideTicksPerBlock(20).automatic());
    assertEquals(automatic, start.withSlidingDoorsEnabled(false).automatic());
    assertEquals(
        new SlidingDoorConfig(true, 12, AutomaticDoorConfig.DEFAULT),
        start.withAutomatic(AutomaticDoorConfig.DEFAULT));
  }

  @Test
  @DisplayName("missing automatic options fall back to their defaults")
  void missingAutomaticOptionsFallBack() {
    assertEquals(AutomaticDoorConfig.DEFAULT, new SlidingDoorConfig(true, 10, null).automatic());
  }
}
