package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.frame.Opening;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class SlidingDoorLayoutTest {

  private static final List<DoorMotion> FIRST_THEN_LAST =
      List.of(DoorMotion.SLIDE_TOWARD_FIRST, DoorMotion.SLIDE_TOWARD_LAST);
  private static final List<DoorMotion> LAST_THEN_FIRST =
      List.of(DoorMotion.SLIDE_TOWARD_LAST, DoorMotion.SLIDE_TOWARD_FIRST);

  private static Stream<Arguments> preferences() {
    return Stream.of(
        Arguments.of(0, 1, FIRST_THEN_LAST),
        Arguments.of(0, 3, FIRST_THEN_LAST),
        Arguments.of(1, 3, FIRST_THEN_LAST),
        Arguments.of(2, 3, LAST_THEN_FIRST),
        Arguments.of(1, 4, FIRST_THEN_LAST),
        Arguments.of(2, 4, LAST_THEN_FIRST),
        Arguments.of(4, 5, LAST_THEN_FIRST));
  }

  @ParameterizedTest(name = "column {0} of {1}")
  @MethodSource("preferences")
  @DisplayName("a door first tries to slide toward the side of the doorway the player clicked")
  void prefersTheClickedSide(final int column, final int width, final List<DoorMotion> expected) {
    assertEquals(expected, SlidingDoorLayout.preferredMotions(column, width));
  }

  @ParameterizedTest
  @EnumSource(
      value = DoorMotion.class,
      names = {"SLIDE_TOWARD_FIRST", "SLIDE_TOWARD_LAST"})
  @DisplayName("a planned sliding door fills the opening as one panel moving the chosen way")
  void aPlannedDoorFillsTheOpening(final DoorMotion motion) {
    final Opening opening = new Opening(new BlockPos(3, 70, -2), Direction.EAST, 3, 4);

    assertEquals(
        new DoorStructure(new BlockPos(3, 70, -2), Direction.EAST, 3, 4, 3, motion),
        SlidingDoorLayout.structureFor(opening, motion));
  }
}
