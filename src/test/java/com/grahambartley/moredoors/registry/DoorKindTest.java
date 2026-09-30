package com.grahambartley.moredoors.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DoorKindTest {

  private static Stream<Arguments> kinds() {
    return Stream.of(
        Arguments.of(DoorKind.MULTI_BLOCK, false),
        Arguments.of(DoorKind.SLIDING, false),
        Arguments.of(DoorKind.PORTCULLIS, true),
        Arguments.of(DoorKind.ROLLER_SHUTTER, true),
        Arguments.of(DoorKind.SALOON, false));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("kinds")
  @DisplayName("only the portcullis and the roller shutter rise")
  void onlyThePortcullisAndShutterRise(final DoorKind kind, final boolean rises) {
    assertEquals(rises, kind.rises());
  }
}
