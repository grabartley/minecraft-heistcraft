package com.grahambartley.heistcraft.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.shared.skills.api.PointCurve;
import com.grahambartley.shared.skills.api.PoolProgress;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class SkillExperienceTest {

  private static final PointCurve DOUBLING = new PointCurve(100, 100.0);

  private static PoolProgress progress(final int earned, final double experience) {
    return PoolProgress.EMPTY.withEarned(earned).withExperience(experience);
  }

  @ParameterizedTest(name = "{4}: {0} points and {1} becomes {2} points and {3}")
  @CsvSource({
    "0, 0, 0, 50, 50",
    "0, 50, 1, 0, 50",
    "0, 90, 1, 40, 50",
    "0, 0, 3, 0, 700",
    "1, 20, 2, 10, 190",
    "2, 30, 2, 30, 0"
  })
  void countsOnlyWhatWasBanked(
      final int earnedBefore,
      final double experienceBefore,
      final int earnedAfter,
      final double experienceAfter,
      final int banked) {
    assertEquals(
        banked,
        SkillExperience.banked(
            DOUBLING,
            progress(earnedBefore, experienceBefore),
            progress(earnedAfter, experienceAfter)));
  }
}
