package com.grahambartley.moredoors.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class DoorKindTest {

  private static Stream<Arguments> kinds() {
    return Stream.of(
        Arguments.of(DoorKind.MULTI_BLOCK, false),
        Arguments.of(DoorKind.BOOKSHELF, false),
        Arguments.of(DoorKind.CAMOUFLAGE, false),
        Arguments.of(DoorKind.DYED, false),
        Arguments.of(DoorKind.DUTCH, false),
        Arguments.of(DoorKind.PET, false),
        Arguments.of(DoorKind.SLIDING, false),
        Arguments.of(DoorKind.PORTCULLIS, true),
        Arguments.of(DoorKind.ROLLER_SHUTTER, true),
        Arguments.of(DoorKind.CURTAIN, false),
        Arguments.of(DoorKind.AUTOMATIC, false),
        Arguments.of(DoorKind.VAULT, false),
        Arguments.of(DoorKind.DRAWBRIDGE, false),
        Arguments.of(DoorKind.SALOON, false));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("kinds")
  @DisplayName("only the portcullis and the roller shutter rise")
  void onlyThePortcullisAndShutterRise(final DoorKind kind, final boolean rises) {
    assertEquals(rises, kind.rises());
  }

  @ParameterizedTest
  @EnumSource(DoorKind.class)
  @DisplayName("only the curtain and the automatic door part")
  void onlyTheCurtainAndAutomaticDoorPart(final DoorKind kind) {
    assertEquals(kind == DoorKind.CURTAIN || kind == DoorKind.AUTOMATIC, kind.parts());
  }

  @ParameterizedTest
  @EnumSource(DoorKind.class)
  @DisplayName("only the Dutch, saloon, and automatic doors bring their own interaction")
  void onlyTheDutchSaloonAndAutomaticDoorsHaveTheirOwnPipeline(final DoorKind kind) {
    final DoorInteractionPipeline expected =
        switch (kind) {
          case DUTCH -> DoorInteractionPipeline.DUTCH;
          case SALOON -> DoorInteractionPipeline.SALOON;
          case AUTOMATIC -> DoorInteractionPipeline.AUTOMATIC;
          default -> DoorInteractionPipeline.STANDARD;
        };

    assertSame(expected, kind.defaultPipeline());
  }

  @ParameterizedTest
  @EnumSource(DoorKind.class)
  @DisplayName("villagers leave rising doors, the drawbridge, and the vault door alone")
  void villagersLeaveRisingDoorsTheDrawbridgeAndTheVault(final DoorKind kind) {
    assertEquals(
        kind.rises()
            || kind == DoorKind.DRAWBRIDGE
            || kind == DoorKind.VAULT
            || kind == DoorKind.CAMOUFLAGE,
        kind.villagersLeaveIt());
  }

  @ParameterizedTest
  @EnumSource(DoorKind.class)
  @DisplayName("only doors whose cells stay in the world's own block models are drawn there")
  void onlySwingingNonBlockEntityDoorsAreDrawnInTheWorld(final DoorKind kind) {
    assertEquals(
        !kind.rises()
            && !kind.parts()
            && kind != DoorKind.SLIDING
            && kind != DoorKind.VAULT
            && kind != DoorKind.DRAWBRIDGE,
        kind.drawnInTheWorld());
  }
}
