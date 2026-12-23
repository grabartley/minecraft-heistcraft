package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.config.PickTier;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PuzzleStepTest {

  @Test
  @DisplayName("a step always carries the attempt it moved to and how it ended")
  void needsAnAttemptAndAFinish() {
    final PuzzleAttempt attempt =
        PuzzleAttempt.starting(
            UUID.randomUUID(),
            World.OVERWORLD,
            BlockPos.ORIGIN,
            Vec3d.ZERO,
            new PickPuzzle(90, new PuzzleDifficulty(5, 20, 10)),
            PickTier.COPPER,
            new PickCondition(24, 24),
            1);

    assertThrows(IllegalArgumentException.class, () -> new PuzzleStep(null, PickFinish.NONE));
    assertThrows(IllegalArgumentException.class, () -> new PuzzleStep(attempt, null));
  }
}
