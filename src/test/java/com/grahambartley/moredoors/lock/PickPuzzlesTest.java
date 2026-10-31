package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.config.PickTier;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.util.math.random.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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

  @Test
  @DisplayName("sweet spots stay away from the ends and spread across the sweep")
  void sweetSpotsSpreadInsideTheSweep() {
    final Random random = Random.create(11);
    final Set<Integer> seen = new HashSet<>();
    for (int run = 0; run < 4000; run++) {
      seen.add(PickPuzzles.generate(PuzzleDifficulty.of(PickTier.IRON), random).sweetSpot());
    }

    assertTrue(seen.contains(PickPuzzles.SWEET_LOWEST));
    assertTrue(seen.contains(PickPuzzles.SWEET_HIGHEST));
    assertEquals(PickPuzzles.SWEET_HIGHEST - PickPuzzles.SWEET_LOWEST + 1, seen.size());
  }
}
