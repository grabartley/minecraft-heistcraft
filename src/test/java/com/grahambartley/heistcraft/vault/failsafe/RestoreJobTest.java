package com.grahambartley.heistcraft.vault.failsafe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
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

  @Test
  void rebuildsEachRoomChunkOnceAfterTheRestoreWalk() {
    RestoreJob job =
        RestoreJob.over(1L, TWO_CHUNKS, false, true)
            .rerolling(List.of(new BlockBox(0, 0, 0, 3, 3, 3), new BlockBox(2, 0, 0, 20, 3, 3)));
    int walked = 0;
    while (!job.rebuildsNext()) {
      job = job.advanced();
      walked++;
    }
    assertEquals(4, walked);
    assertEquals(List.of(new ChunkPos(0, 0), new ChunkPos(1, 0)), job.rebuildChunks());
    assertTrue(job.rebuilt().isDone());
  }

  @Test
  void joiningKeepsRebuildsStillToDo() {
    final RestoreJob rebuilding =
        RestoreJob.over(1L, TWO_CHUNKS, false, true).rerolling(List.of(TWO_CHUNKS));
    final RestoreJob joined = rebuilding.joinedWith(RestoreJob.over(1L, TWO_CHUNKS, true, false));
    assertEquals(rebuilding.rebuilds(), joined.rebuilds());
    assertTrue(joined.afterFailsafe() && joined.afterRearm());
  }

  @Test
  void isNotDoneWhileRebuildsRemain() {
    final RestoreJob job =
        new RestoreJob(1L, List.of(), false, true, List.of(new ChunkPos(0, 0).toLong()), false);
    assertFalse(job.isDone());
    assertTrue(job.rebuildsNext());
    assertTrue(job.rebuilt().isDone());
  }

  @Test
  void aRerollRollsOnceWhenItsRoomsAreRebuilt() {
    final RestoreJob job =
        RestoreJob.over(1L, TWO_CHUNKS, false, true).rerolling(List.of(TWO_CHUNKS));
    assertTrue(job.rollPending());
    assertFalse(RestoreJob.over(1L, TWO_CHUNKS, false, true).rollPending());
    assertTrue(job.advanced().rollPending());
    assertFalse(job.rebuilt().rollPending());
    assertEquals(List.of(), job.rebuilt().rebuilds());
  }

  @Test
  void joiningKeepsARollStillToDo() {
    final RestoreJob rerolling =
        RestoreJob.over(1L, TWO_CHUNKS, false, true).rerolling(List.of(TWO_CHUNKS));
    assertTrue(rerolling.joinedWith(RestoreJob.over(1L, TWO_CHUNKS, true, false)).rollPending());
    assertTrue(RestoreJob.over(1L, TWO_CHUNKS, true, false).joinedWith(rerolling).rollPending());
  }

  @Test
  void aJobSurvivesASave() {
    final RestoreJob job =
        RestoreJob.over(1L, TWO_CHUNKS, false, true).rerolling(List.of(TWO_CHUNKS)).advanced();
    assertEquals(
        job,
        RestoreJob.CODEC
            .parse(NbtOps.INSTANCE, RestoreJob.CODEC.encodeStart(NbtOps.INSTANCE, job).getOrThrow())
            .getOrThrow());
  }

  @Test
  void aJobSavedBeforeRerollsReadsBackWithNone() {
    final NbtCompound saved =
        (NbtCompound)
            RestoreJob.CODEC
                .encodeStart(NbtOps.INSTANCE, RestoreJob.over(1L, TWO_CHUNKS, true, false))
                .getOrThrow();
    saved.remove("rebuilds");
    saved.remove("roll_pending");
    final RestoreJob read = RestoreJob.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
    assertEquals(List.of(), read.rebuilds());
    assertFalse(read.rollPending());
  }
}
