package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;

public record RestoreJob(
    long site,
    List<Long> chunks,
    boolean afterFailsafe,
    boolean afterRearm,
    List<Long> rebuilds,
    boolean rollPending) {

  private static final int PASSES = 2;

  public static final Codec<RestoreJob> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.LONG.fieldOf("site").forGetter(RestoreJob::site),
                      Codec.LONG.listOf().fieldOf("chunks").forGetter(RestoreJob::chunks),
                      Codec.BOOL.fieldOf("after_failsafe").forGetter(RestoreJob::afterFailsafe),
                      Codec.BOOL.fieldOf("after_rearm").forGetter(RestoreJob::afterRearm),
                      Codec.LONG
                          .listOf()
                          .optionalFieldOf("rebuilds", List.of())
                          .forGetter(RestoreJob::rebuilds),
                      Codec.BOOL
                          .optionalFieldOf("roll_pending", false)
                          .forGetter(RestoreJob::rollPending))
                  .apply(instance, RestoreJob::new));

  public RestoreJob {
    chunks = List.copyOf(chunks);
    rebuilds = List.copyOf(rebuilds);
  }

  public static RestoreJob over(
      final long site, final BlockBox bounds, final boolean afterFailsafe, final boolean rearm) {
    final List<Long> walk = new ArrayList<>();
    for (int pass = 0; pass < PASSES; pass++) {
      walk.addAll(SiteChunks.of(bounds));
    }
    return new RestoreJob(site, walk, afterFailsafe, rearm, List.of(), false);
  }

  public RestoreJob rerolling(final List<BlockBox> rooms) {
    final Set<Long> chunked = new LinkedHashSet<>(rebuilds);
    rooms.forEach(room -> chunked.addAll(SiteChunks.of(room)));
    return new RestoreJob(site, chunks, afterFailsafe, afterRearm, List.copyOf(chunked), true);
  }

  public RestoreJob rolled() {
    return new RestoreJob(site, chunks, afterFailsafe, afterRearm, rebuilds, false);
  }

  public RestoreJob joinedWith(final RestoreJob later) {
    final Set<Long> chunked = new LinkedHashSet<>(rebuilds);
    chunked.addAll(later.rebuilds);
    return new RestoreJob(
        site,
        later.chunks,
        afterFailsafe || later.afterFailsafe,
        afterRearm || later.afterRearm,
        List.copyOf(chunked),
        rollPending || later.rollPending);
  }

  public boolean rebuildsNext() {
    return !rebuilds.isEmpty();
  }

  public ChunkPos next() {
    return new ChunkPos(rebuildsNext() ? rebuilds.getFirst() : chunks.getFirst());
  }

  public RestoreJob advanced() {
    return rebuildsNext()
        ? new RestoreJob(
            site,
            chunks,
            afterFailsafe,
            afterRearm,
            rebuilds.subList(1, rebuilds.size()),
            rollPending)
        : new RestoreJob(
            site,
            chunks.subList(1, chunks.size()),
            afterFailsafe,
            afterRearm,
            rebuilds,
            rollPending);
  }

  public boolean isDone() {
    return chunks.isEmpty() && rebuilds.isEmpty();
  }
}
