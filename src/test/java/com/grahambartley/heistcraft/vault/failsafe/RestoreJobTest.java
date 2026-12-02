package com.grahambartley.heistcraft.vault.failsafe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RestoreJobTest {

  private static final BlockBox TWO_CHUNKS = new BlockBox(0, 0, 0, 17, 5, 3);

  @Test
  void walksEveryChunkTwiceSoFluidThatFlowedBackIsCaught() {
    RestoreJob job = RestoreJob.over(1L, TWO_CHUNKS, true, false);
    final List<ChunkPos> seen = new ArrayList<>();
    while (!job.isDone()) {
      seen.add(job.next());
      job = job.advanced();
    }
    assertEquals(2, Collections.frequency(seen, new ChunkPos(0, 0)));
    assertEquals(2, Collections.frequency(seen, new ChunkPos(1, 0)));
    assertEquals(4, seen.size());
  }

  @ParameterizedTest
  @CsvSource({"true,false,false,true", "false,true,true,false", "true,true,false,false"})
  void joiningKeepsBothKindsOfWorkAndStartsTheWalkAgain(
      final boolean firstFailsafe,
      final boolean firstRearm,
      final boolean laterFailsafe,
      final boolean laterRearm) {
    final RestoreJob part = RestoreJob.over(1L, TWO_CHUNKS, firstFailsafe, firstRearm).advanced();
    final RestoreJob joined =
        part.joinedWith(RestoreJob.over(1L, TWO_CHUNKS, laterFailsafe, laterRearm));
    assertEquals(firstFailsafe || laterFailsafe, joined.afterFailsafe());
    assertEquals(firstRearm || laterRearm, joined.afterRearm());
    assertEquals(4, joined.chunks().size());
  }

  @Test
  void isDoneOnlyAtTheEndOfTheWalk() {
    final RestoreJob job = RestoreJob.over(1L, new BlockBox(0, 0, 0, 1, 1, 1), true, false);
    assertFalse(job.isDone());
    assertTrue(job.advanced().advanced().isDone());
  }
}
