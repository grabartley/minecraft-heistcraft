package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickAttemptTest {

  private static final UUID LOCK = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final BlockPos ANCHOR = new BlockPos(4, 64, 9);
  private static final Vec3d ORIGIN = new Vec3d(4.5, 64.0, 10.5);

  private static PickAttempt starting(final int totalTicks) {
    return PickAttempt.starting(LOCK, World.OVERWORLD, ANCHOR, ORIGIN, totalTicks);
  }

  @Test
  @DisplayName("a fresh attempt has made no progress at all")
  void aFreshAttemptHasMadeNoProgress() {
    final PickAttempt attempt = starting(40);

    assertEquals(0, attempt.elapsedTicks());
    assertEquals(0, attempt.percent());
    assertFalse(attempt.isComplete());
  }

  @Test
  @DisplayName("an attempt needs a lock, a door, and a player stood somewhere")
  void anAttemptNeedsItsSubject() {
    assertThrows(
        IllegalArgumentException.class,
        () -> PickAttempt.starting(null, World.OVERWORLD, ANCHOR, ORIGIN, 40));
    assertThrows(
        IllegalArgumentException.class,
        () -> PickAttempt.starting(LOCK, World.OVERWORLD, null, ORIGIN, 40));
    assertThrows(
        IllegalArgumentException.class,
        () -> PickAttempt.starting(LOCK, World.OVERWORLD, ANCHOR, null, 40));
  }

  @ParameterizedTest
  @CsvSource({"0", "-1", "-400"})
  @DisplayName("an attempt cannot be shorter than a tick")
  void anAttemptCannotBeShorterThanATick(final int totalTicks) {
    assertThrows(IllegalArgumentException.class, () -> starting(totalTicks));
  }

  @Test
  @DisplayName("advancing counts one tick at a time until the attempt is complete")
  void advancingCountsTicksUntilComplete() {
    PickAttempt attempt = starting(3);

    attempt = attempt.advanced();
    assertFalse(attempt.isComplete());
    attempt = attempt.advanced();
    assertFalse(attempt.isComplete());
    attempt = attempt.advanced();
    assertTrue(attempt.isComplete());
    assertEquals(3, attempt.elapsedTicks());
  }

  @Test
  @DisplayName("advancing a complete attempt never runs the count past its total")
  void progressStopsAtTheTotal() {
    PickAttempt attempt = starting(2).advanced().advanced().advanced().advanced();

    assertEquals(2, attempt.elapsedTicks());
    assertEquals(100, attempt.percent());
  }

  @ParameterizedTest
  @CsvSource({"100,0,0", "100,25,25", "100,50,50", "40,10,25", "3,1,33", "3,2,66", "160,160,100"})
  @DisplayName("progress reads as the share of the attempt's ticks already spent")
  void percentIsTheShareOfTicksSpent(
      final int totalTicks, final int elapsed, final int expectedPercent) {
    assertEquals(
        expectedPercent,
        new PickAttempt(LOCK, World.OVERWORLD, ANCHOR, ORIGIN, totalTicks, elapsed).percent());
  }

  @ParameterizedTest
  @CsvSource({
    "4.5,64.0,10.5,false",
    "5.5,64.0,10.5,false",
    "6.5,64.0,10.5,false",
    "6.6,64.0,10.5,true",
    "4.5,64.0,14.0,true",
    "4.5,68.0,10.5,true"
  })
  @DisplayName("a player who walks further than the allowance has strayed from the door")
  void strayingIsMeasuredFromWhereTheAttemptStarted(
      final double x, final double y, final double z, final boolean expected) {
    assertEquals(expected, starting(40).strayedFrom(new Vec3d(x, y, z), 2.0));
  }

  @Test
  @DisplayName("a player nowhere at all counts as having strayed")
  void nowhereCountsAsStrayed() {
    assertTrue(starting(40).strayedFrom(null, 2.0));
  }

  @Test
  @DisplayName("an attempt without a world is refused, so a door in another dimension is not read")
  void refusesAnAttemptWithoutAWorld() {
    assertThrows(
        IllegalArgumentException.class, () -> PickAttempt.starting(LOCK, null, ANCHOR, ORIGIN, 10));
  }
}
