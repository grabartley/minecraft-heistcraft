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
  void armsAndRebuildsEachRoomChunkOnceAfterTheRestoreWalk() {
    RestoreJob job =
        RestoreJob.over(1L, TWO_CHUNKS, false, true)
            .arming(List.of(new BlockBox(0, 0, 0, 3, 3, 3), new BlockBox(2, 0, 0, 20, 3, 3)));
    int walked = 0;
    while (!job.armsNext()) {
      job = job.advanced();
      walked++;
    }
    assertEquals(4, walked);
    assertEquals(List.of(new ChunkPos(0, 0), new ChunkPos(1, 0)), job.rebuildChunks());
    assertFalse(job.isDone());
    assertTrue(job.armed().isDone());
    assertEquals(List.of(), job.armed().rebuilds());
  }

  @Test
  void aReArmWithNoRoomsStillWaitsToArm() {
    final RestoreJob job =
        RestoreJob.over(1L, new BlockBox(0, 0, 0, 1, 1, 1), false, true).arming(List.of());
    assertFalse(job.advanced().advanced().isDone());
    assertTrue(job.advanced().advanced().armsNext());
    assertTrue(job.advanced().advanced().armed().isDone());
  }

  @Test
  void aJobWithoutAReArmNeverArms() {
    final RestoreJob job = RestoreJob.over(1L, new BlockBox(0, 0, 0, 1, 1, 1), true, false);
    assertFalse(job.advanced().advanced().armsNext());
  }

  @ParameterizedTest
  @CsvSource({"0,600,600", "1200,600,1200", "600,0,600"})
  void joiningKeepsTheLaterRetry(final long first, final long later, final long kept) {
    final RestoreJob joined =
        RestoreJob.over(1L, TWO_CHUNKS, false, true)
            .arming(List.of(TWO_CHUNKS))
            .retriedAt(first)
            .joinedWith(RestoreJob.over(1L, TWO_CHUNKS, true, false).retriedAt(later));
    assertEquals(kept, joined.retryAt());
  }

  @Test
  void joiningKeepsTheArmingStillToDo() {
    final RestoreJob arming =
        RestoreJob.over(1L, TWO_CHUNKS, false, true).arming(List.of(TWO_CHUNKS));
    final RestoreJob joined = arming.joinedWith(RestoreJob.over(1L, TWO_CHUNKS, true, false));
    assertEquals(arming.rebuilds(), joined.rebuilds());
    assertTrue(joined.afterFailsafe() && joined.afterRearm() && joined.arms());
    assertTrue(RestoreJob.over(1L, TWO_CHUNKS, true, false).joinedWith(arming).arms());
  }

  @Test
  void aRetryAndTheArmingSurviveTheWalk() {
    final RestoreJob job =
        RestoreJob.over(1L, TWO_CHUNKS, false, true)
            .arming(List.of(TWO_CHUNKS))
            .retriedAt(600L)
            .advanced();
    assertTrue(job.arms());
    assertEquals(600L, job.retryAt());
    assertEquals(0L, job.armed().retryAt());
  }

  @Test
  void aJobSurvivesASave() {
    final RestoreJob job =
        RestoreJob.over(1L, TWO_CHUNKS, false, true)
            .arming(List.of(TWO_CHUNKS))
            .retriedAt(1200L)
            .advanced();
    assertEquals(
        job,
        RestoreJob.CODEC
            .parse(NbtOps.INSTANCE, RestoreJob.CODEC.encodeStart(NbtOps.INSTANCE, job).getOrThrow())
            .getOrThrow());
  }

  @Test
  void aJobSavedBeforeReArmsWaitedReadsBackWithNoArming() {
    final NbtCompound saved =
        (NbtCompound)
            RestoreJob.CODEC
                .encodeStart(NbtOps.INSTANCE, RestoreJob.over(1L, TWO_CHUNKS, true, false))
                .getOrThrow();
    saved.remove("rebuilds");
    saved.remove("arms");
    saved.remove("retry_at");
    final RestoreJob read = RestoreJob.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
    assertEquals(List.of(), read.rebuilds());
    assertFalse(read.arms());
    assertEquals(0L, read.retryAt());
  }
}
