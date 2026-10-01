package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class RisingDoorSoundsTest {

  private static final SlideMotion RISING = new SlideMotion(0.0, true, 100L, 20.0);
  private static final SlideMotion FALLING = new SlideMotion(1.0, false, 50L, 10.0);

  private static Stream<Arguments> rising() {
    return Stream.of(
        Arguments.of(100L, Optional.of(PanelSound.TRAVEL)),
        Arguments.of(104L, Optional.empty()),
        Arguments.of(108L, Optional.of(PanelSound.TRAVEL)),
        Arguments.of(116L, Optional.of(PanelSound.TRAVEL)),
        Arguments.of(119L, Optional.empty()),
        Arguments.of(120L, Optional.of(PanelSound.STOWED)),
        Arguments.of(121L, Optional.empty()),
        Arguments.of(400L, Optional.empty()));
  }

  @ParameterizedTest(name = "tick {0}")
  @MethodSource("rising")
  @DisplayName("a rising panel sounds as it starts, on its beat while moving, and once as it stows")
  void aRisingPanelSoundsOnItsBeat(final long now, final Optional<PanelSound> expected) {
    assertEquals(expected, RisingDoorSounds.dueAt(RISING, now, 8));
  }

  @Test
  @DisplayName("a panel coming down sounds once as it lands shut")
  void aFallingPanelLandsShut() {
    assertEquals(Optional.of(PanelSound.SHUT), RisingDoorSounds.dueAt(FALLING, 60L, 3));
    assertEquals(Optional.empty(), RisingDoorSounds.dueAt(FALLING, 61L, 3));
  }

  @Test
  @DisplayName("a door that snaps because sliding is turned off makes no travel sounds")
  void aSnappingDoorIsSilent() {
    final SlideMotion snapped = new SlideMotion(0.0, true, 100L, 0.0);

    assertEquals(Optional.empty(), RisingDoorSounds.dueAt(snapped, 100L, 3));
  }

  @Test
  @DisplayName("a door standing still makes no sound")
  void aStillDoorIsSilent() {
    assertEquals(Optional.empty(), RisingDoorSounds.dueAt(SlideMotion.CLOSED, 1000L, 3));
  }

  @Test
  @DisplayName("travel and stowing are heard from the top of the doorway, landing from the floor")
  void eachSoundComesFromWhereItHappens() {
    final DoorStructure door =
        new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 3, 4, 3, DoorMotion.RISE);

    assertEquals(door.posAt(1, 3), RisingDoorSounds.heardFrom(door, PanelSound.TRAVEL));
    assertEquals(door.posAt(1, 3), RisingDoorSounds.heardFrom(door, PanelSound.STOWED));
    assertEquals(door.posAt(1, 0), RisingDoorSounds.heardFrom(door, PanelSound.SHUT));
  }
}
