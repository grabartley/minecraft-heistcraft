package com.grahambartley.heistcraft.animation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.LeafBand;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorTravelTimeTest {

  private static MotionClip lasting(final float seconds) {
    return new MotionClip(
        seconds,
        List.of(
            new MotionClip.Key(0.0f, Vec3d.ZERO, false),
            new MotionClip.Key(seconds, new Vec3d(0.0, 90.0, 0.0), false)));
  }

  @ParameterizedTest(name = "{0}s clip, {1}x{2} leaf takes {3} ticks")
  @CsvSource({
    "0.15, 1, 2, 3",
    "0.15, 2, 2, 4",
    "0.15, 3, 3, 5",
    "0.15, 5, 5, 8",
    "0.25, 1, 2, 5",
    "0.25, 5, 5, 14",
    "0.6, 3, 3, 22",
    "0.6, 5, 5, 33",
    "0.15, 1, 1, 2"
  })
  void scalesTheAuthoredLengthByLeafSize(
      final float seconds, final int width, final int height, final int ticks) {
    assertEquals(ticks, DoorTravelTime.ticks(lasting(seconds), width, height));
  }

  @Test
  void aFourWideDoubleDoorTakesAsLongAsATwoWideSingleOne() {
    final MotionClip clip = lasting(0.2f);
    final DoorStructure doubleDoor = new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 4, 3, 2);
    final DoorStructure singleDoor = new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 2, 3, 2);

    assertEquals(
        DoorTravelTime.ticks(clip, singleDoor, LeafBand.whole(singleDoor)),
        DoorTravelTime.ticks(clip, doubleDoor, LeafBand.whole(doubleDoor)));
  }

  @Test
  void aBandIsTimedByItsOwnRows() {
    final MotionClip clip = lasting(0.15f);
    final DoorStructure dutch = new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 1, 4, 1);

    assertEquals(3, DoorTravelTime.ticks(clip, dutch, new LeafBand(2, 2)));
    assertEquals(4, DoorTravelTime.ticks(clip, dutch, LeafBand.whole(dutch)));
  }

  @Test
  void anUnscaledClipPlaysAtTheLengthItWasAuthored() {
    assertEquals(6, DoorTravelTime.ticks(lasting(0.3f)));
  }

  @Test
  void neverTakesLessThanATick() {
    assertEquals(1, DoorTravelTime.ticks(lasting(0.01f), 1, 1));
  }
}
