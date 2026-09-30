package com.grahambartley.moredoors.structure;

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
        Arguments.of(DoorMotion.SLIDE_TOWARD_LAST, true));
  }

  @ParameterizedTest
  @MethodSource("slides")
  @DisplayName("only the two slide motions count as sliding")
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
}
