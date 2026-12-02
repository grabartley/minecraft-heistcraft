package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class PickDurationsTest {

  @Test
  @DisplayName("a pick cannot be configured to take less than a tick")
  void theFloorIsATick() {
    assertEquals(1, PickDurations.FEWEST_TICKS);
  }

  @Test
  @DisplayName("the shipped defaults get slower as the metal gets harder")
  void defaultsGetSlowerWithHarderMetal() {
    assertEquals(Optional.empty(), PickDurations.DEFAULT.violation());
    assertEquals(PickDurations.DEFAULT, PickDurations.DEFAULT.clamped());
  }

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("each tier reads its own duration back out of the set")
  void eachTierReadsItsOwnDuration(final PickTier tier) {
    assertEquals(tier.defaultTicks(), PickDurations.DEFAULT.ticksFor(tier));
  }

  @ParameterizedTest
  @CsvSource({"40,60,100,160", "1,1,1,1", "20,20,300,300", "5,10,15,20"})
  @DisplayName("durations that never speed up for a harder metal are left exactly as given")
  void coherentDurationsAreLeftAlone(
      final int gold, final int copper, final int iron, final int diamond) {
    final PickDurations durations = new PickDurations(gold, copper, iron, diamond);

    assertEquals(Optional.empty(), durations.violation());
    assertEquals(durations, durations.clamped());
  }

  @ParameterizedTest
  @CsvSource({
    "0,60,100,160,DURATION_BELOW_FLOOR",
    "40,0,100,160,DURATION_BELOW_FLOOR",
    "40,60,-1,160,DURATION_BELOW_FLOOR",
    "40,60,100,0,DURATION_BELOW_FLOOR",
    "60,40,100,160,HARDER_METAL_PICKS_FASTER",
    "40,60,50,160,HARDER_METAL_PICKS_FASTER",
    "40,60,100,99,HARDER_METAL_PICKS_FASTER",
    "160,100,60,40,HARDER_METAL_PICKS_FASTER"
  })
  @DisplayName("a set where a harder metal picks faster names the rule it breaks")
  void incoherentDurationsNameTheirViolation(
      final int gold,
      final int copper,
      final int iron,
      final int diamond,
      final PickingViolation expected) {
    assertEquals(Optional.of(expected), new PickDurations(gold, copper, iron, diamond).violation());
  }

  @ParameterizedTest
  @CsvSource({
    "40,60,100,160",
    "60,40,100,160",
    "0,0,0,0",
    "-99,-99,-99,-99",
    "160,100,60,40",
    "2147483647,1,1,1"
  })
  @DisplayName("clamping always produces durations with no violation left in them")
  void clampingAlwaysProducesCoherentDurations(
      final int gold, final int copper, final int iron, final int diamond) {
    final PickDurations clamped = new PickDurations(gold, copper, iron, diamond).clamped();

    assertEquals(Optional.empty(), clamped.violation());
    assertEquals(clamped, clamped.clamped());
  }

  @ParameterizedTest
  @CsvSource({"40,60,100,160", "60,40,100,160", "0,0,0,0", "160,100,60,40", "1,1,1,1"})
  @DisplayName("durations are free of violations exactly when clamping would not change them")
  void aViolationIsTheSameQuestionAsWhetherClampingWouldMoveAnything(
      final int gold, final int copper, final int iron, final int diamond) {
    final PickDurations durations = new PickDurations(gold, copper, iron, diamond);

    assertEquals(durations.violation().isEmpty(), durations.equals(durations.clamped()));
  }

  @Test
  @DisplayName("a metal that picks too fast is slowed to the softer metal, never the other way")
  void reconciliationRaisesTheHarderMetal() {
    final PickDurations clamped = new PickDurations(100, 40, 60, 20).clamped();

    assertEquals(100, clamped.goldTicks());
    assertEquals(100, clamped.copperTicks());
    assertEquals(100, clamped.ironTicks());
    assertEquals(100, clamped.diamondTicks());
  }
}
