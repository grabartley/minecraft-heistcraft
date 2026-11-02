package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.config.PickTier;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SimulatedPickerTest {

  private static final int RUNS = 20_000;
  private static final long SEED = 20261101L;

  @ParameterizedTest
  @CsvSource({
    "GOLD,COPPER,24,0.97,1.00",
    "COPPER,COPPER,24,0.90,1.00",
    "IRON,COPPER,24,0.25,0.42",
    "DIAMOND,COPPER,24,0.00,0.05",
    "IRON,IRON,16,0.75,1.00",
    "DIAMOND,IRON,16,0.22,0.42",
    "DIAMOND,DIAMOND,10,0.60,0.92"
  })
  @DisplayName("a fresh pick opens its lock as often as the balance table says")
  void holdsTheBalanceTable(
      final PickTier lock,
      final PickTier rating,
      final int durability,
      final double lowest,
      final double highest) {
    final Random random = Random.create(SEED);
    int opened = 0;
    for (int run = 0; run < RUNS; run++) {
      final SimulatedPicker.Result result =
          new SimulatedPicker(lock, rating, durability, random).play();
      if (result.opened()) {
        opened++;
      }
    }
    final double rate = (double) opened / RUNS;

    assertTrue(rate >= lowest && rate <= highest, lock + " with " + rating + " opened " + rate);
  }

  @ParameterizedTest
  @CsvSource({"GOLD,COPPER,24", "IRON,IRON,16"})
  @DisplayName("a well matched pick that opens its lock usually has wear left on it")
  void aMatchedPickUsuallySurvives(
      final PickTier lock, final PickTier rating, final int durability) {
    final Random random = Random.create(SEED);
    int opened = 0;
    int survived = 0;
    for (int run = 0; run < RUNS; run++) {
      final SimulatedPicker.Result result =
          new SimulatedPicker(lock, rating, durability, random).play();
      if (result.opened()) {
        opened++;
        if (result.wear() < durability) {
          survived++;
        }
      }
    }

    assertTrue(survived > opened * 0.9, lock + " left " + survived + " of " + opened);
  }

  @ParameterizedTest
  @CsvSource({"DIAMOND,COPPER,24", "DIAMOND,IRON,16", "IRON,COPPER,24"})
  @DisplayName("a failed attempt only ends when the pick has snapped")
  void failuresAreSnappedPicks(final PickTier lock, final PickTier rating, final int durability) {
    final Random random = Random.create(SEED);
    for (int run = 0; run < RUNS / 10; run++) {
      final SimulatedPicker.Result result =
          new SimulatedPicker(lock, rating, durability, random).play();

      assertTrue(result.opened() || result.wear() >= durability);
    }
  }
}
