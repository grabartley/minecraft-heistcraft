package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.PickTier;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class PickPuzzlesTest {

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("a generated lock carries its tier's difficulty")
  void followsTheTiersDifficulty(final PickTier tier) {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(tier);

    assertEquals(difficulty, PickPuzzles.generate(difficulty, Random.create(7)).difficulty());
  }

  @ParameterizedTest
  @EnumSource(PickTier.class)
  @DisplayName("a whole sweet spot always fits inside the sweep, and spots spread across it")
  void sweetSpotsFitTheSweep(final PickTier tier) {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(tier);
    final int lowest = PickPuzzles.lowestSweetSpot(difficulty);
    final int highest = PickControl.ANGLE_TOP - lowest;
    final Random random = Random.create(11);
    final Set<Integer> seen = new HashSet<>();
    for (int run = 0; run < 6000; run++) {
      seen.add(PickPuzzles.generate(difficulty, random).sweetSpot());
    }

    assertTrue(lowest - difficulty.sweetSpread() >= 0);
    assertTrue(seen.contains(lowest));
    assertTrue(seen.contains(highest));
    assertEquals(highest - lowest + 1, seen.size());
  }
}
