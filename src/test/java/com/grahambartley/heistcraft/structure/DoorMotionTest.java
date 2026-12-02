package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.serialization.JsonOps;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class DoorMotionTest {

  private static Stream<Arguments> slides() {
    return Stream.of(
        Arguments.of(DoorMotion.SWING, false),
        Arguments.of(DoorMotion.SLIDE_TOWARD_FIRST, true),
        Arguments.of(DoorMotion.SLIDE_TOWARD_LAST, true),
        Arguments.of(DoorMotion.RISE, true),
        Arguments.of(DoorMotion.PART, true),
        Arguments.of(DoorMotion.LOWER, false));
  }

  private static Stream<Arguments> directions() {
    return Stream.of(
        Arguments.of(DoorMotion.SWING, false, false),
        Arguments.of(DoorMotion.SLIDE_TOWARD_FIRST, true, false),
        Arguments.of(DoorMotion.SLIDE_TOWARD_LAST, true, false),
        Arguments.of(DoorMotion.RISE, false, true),
        Arguments.of(DoorMotion.PART, false, false),
        Arguments.of(DoorMotion.LOWER, false, false));
  }

  @ParameterizedTest
  @MethodSource("directions")
  @DisplayName("a motion that moves as one panel goes either sideways or up, never both")
  void aPanelGoesSidewaysOrUp(
      final DoorMotion motion, final boolean sideways, final boolean rises) {
    assertEquals(sideways, motion.slidesSideways());
    assertEquals(rises, motion.rises());
  }

  @ParameterizedTest
  @MethodSource("slides")
  @DisplayName("every motion but a swing moves as one animated panel")
  void onlySlideMotionsSlide(final DoorMotion motion, final boolean slides) {
    assertEquals(slides, motion.slides());
  }

  @ParameterizedTest
  @EnumSource(DoorMotion.class)
  @DisplayName("every motion survives being saved and loaded")
  void everyMotionRoundTrips(final DoorMotion motion) {
    assertEquals(
        motion,
        DoorMotion.CODEC
            .parse(
                JsonOps.INSTANCE,
                DoorMotion.CODEC.encodeStart(JsonOps.INSTANCE, motion).getOrThrow())
            .getOrThrow());
  }

  @ParameterizedTest
  @EnumSource(DoorMotion.class)
  @DisplayName("only parting moves as two halves")
  void onlyPartingMovesAsTwoHalves(final DoorMotion motion) {
    assertEquals(motion == DoorMotion.PART, motion.parts());
  }

  @ParameterizedTest
  @EnumSource(DoorMotion.class)
  @DisplayName("only a swinging door ever splits, and only a drawbridge lowers")
  void onlyASwingSplitsAndOnlyADrawbridgeLowers(final DoorMotion motion) {
    assertEquals(motion != DoorMotion.SWING && motion != DoorMotion.HATCH, motion.neverSplits());
    assertEquals(motion == DoorMotion.LOWER, motion.lowers());
  }
}
