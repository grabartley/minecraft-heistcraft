package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PuzzleStepTest {

  @Test
  @DisplayName("a step always carries the attempt it moved to and what happened")
  void needsAnAttemptAndAnEvent() {
    final PuzzleAttempt attempt =
        PuzzleAttempt.starting(
            UUID.randomUUID(),
            World.OVERWORLD,
            BlockPos.ORIGIN,
            Vec3d.ZERO,
            new PickPuzzle(List.of(new LockPin(10, 1, 2)), List.of(0), 2));

    assertThrows(IllegalArgumentException.class, () -> new PuzzleStep(null, PickEvent.NONE));
    assertThrows(IllegalArgumentException.class, () -> new PuzzleStep(attempt, null));
  }
}
