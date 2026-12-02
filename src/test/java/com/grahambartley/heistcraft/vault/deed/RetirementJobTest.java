package com.grahambartley.heistcraft.vault.deed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.Test;

class RetirementJobTest {

  @Test
  void walksEveryChunkInBoundsOnce() {
    RetirementJob job = RetirementJob.over(1L, Optional.of(new UUID(0L, 1L)), -17, 3, 15, 16);
    final Set<ChunkPos> seen = new HashSet<>();
    while (!job.isDone()) {
      assertTrue(seen.add(job.next()));
      job = job.advanced();
    }
    assertEquals(
        Set.of(
            new ChunkPos(-2, 0),
            new ChunkPos(-1, 0),
            new ChunkPos(0, 0),
            new ChunkPos(-2, 1),
            new ChunkPos(-1, 1),
            new ChunkPos(0, 1)),
        seen);
  }
}
