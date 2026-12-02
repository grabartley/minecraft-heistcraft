package com.grahambartley.heistcraft.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.structure.DoorMotion;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.SlideMotion;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class PanelSoundTrackTest {

  private static final SlideMotion RISING = new SlideMotion(0.0, true, 100L, 20.0);
  private static final SlideMotion FALLING = new SlideMotion(1.0, false, 50L, 10.0);

  private static Stream<Arguments> rising() {
    return Stream.of(
        Arguments.of(100L, Optional.of(PanelMoment.TRAVEL)),
        Arguments.of(104L, Optional.empty()),
        Arguments.of(108L, Optional.of(PanelMoment.TRAVEL)),
        Arguments.of(116L, Optional.of(PanelMoment.TRAVEL)),
        Arguments.of(119L, Optional.empty()),
        Arguments.of(120L, Optional.of(PanelMoment.STOWED)),
        Arguments.of(121L, Optional.empty()),
        Arguments.of(400L, Optional.empty()));
  }

  @ParameterizedTest(name = "tick {0}")
  @MethodSource("rising")
  @DisplayName("a rising panel sounds as it starts, on its beat while moving, and once as it stows")
  void aRisingPanelSoundsOnItsBeat(final long now, final Optional<PanelMoment> expected) {
    assertEquals(expected, PanelSoundTrack.dueAt(RISING, now, 8));
  }

  @Test
  @DisplayName("a panel coming down sounds once as it lands shut")
  void aFallingPanelLandsShut() {
    assertEquals(Optional.of(PanelMoment.SHUT), PanelSoundTrack.dueAt(FALLING, 60L, 3));
    assertEquals(Optional.empty(), PanelSoundTrack.dueAt(FALLING, 61L, 3));
  }

  @Test
  @DisplayName("a door that snaps because sliding is turned off goes straight to how it ends")
  void aSnappingDoorGoesStraightToItsEnd() {
    final SlideMotion snappedOpen = new SlideMotion(0.0, true, 100L, 0.0);
    final SlideMotion snappedShut = new SlideMotion(1.0, false, 100L, 0.0);

    assertEquals(Optional.of(PanelMoment.STOWED), PanelSoundTrack.dueAt(snappedOpen, 100L, 3));
    assertEquals(Optional.of(PanelMoment.SHUT), PanelSoundTrack.dueAt(snappedShut, 100L, 3));
    assertEquals(Optional.empty(), PanelSoundTrack.dueAt(snappedOpen, 101L, 3));
  }

  @Test
  @DisplayName("a door that has never moved makes no sound, even on the world's first tick")
  void aNeverMovedDoorIsSilent() {
    assertEquals(Optional.empty(), PanelSoundTrack.dueAt(SlideMotion.resting(false), 0L, 3));
    assertEquals(Optional.empty(), PanelSoundTrack.dueAt(SlideMotion.resting(true), 0L, 3));
  }

  @Test
  @DisplayName("a door standing still makes no sound")
  void aStillDoorIsSilent() {
    assertEquals(Optional.empty(), PanelSoundTrack.dueAt(SlideMotion.CLOSED, 1000L, 3));
  }

  @Test
  @DisplayName("travel and stowing are heard from the top of the doorway, landing from the floor")
  void eachSoundComesFromWhereItHappens() {
    final DoorStructure door =
        new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 3, 4, 3, DoorMotion.RISE);

    assertEquals(door.posAt(1, 3), PanelSoundTrack.heardFrom(door, PanelMoment.TRAVEL));
    assertEquals(door.posAt(1, 3), PanelSoundTrack.heardFrom(door, PanelMoment.STOWED));
    assertEquals(door.posAt(1, 0), PanelSoundTrack.heardFrom(door, PanelMoment.SHUT));
  }
}
