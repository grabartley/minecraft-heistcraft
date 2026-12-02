package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;

public record RestoreJob(long site, List<Long> chunks, boolean afterFailsafe, boolean afterRearm) {

  private static final int PASSES = 2;

  public static final Codec<RestoreJob> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.LONG.fieldOf("site").forGetter(RestoreJob::site),
                      Codec.LONG.listOf().fieldOf("chunks").forGetter(RestoreJob::chunks),
                      Codec.BOOL.fieldOf("after_failsafe").forGetter(RestoreJob::afterFailsafe),
                      Codec.BOOL.fieldOf("after_rearm").forGetter(RestoreJob::afterRearm))
                  .apply(instance, RestoreJob::new));

  public static RestoreJob over(
      final long site, final BlockBox bounds, final boolean afterFailsafe, final boolean rearm) {
    final List<Long> walk = new ArrayList<>();
    for (int pass = 0; pass < PASSES; pass++) {
      walk.addAll(SiteChunks.of(bounds));
    }
    return new RestoreJob(site, List.copyOf(walk), afterFailsafe, rearm);
  }

  public RestoreJob joinedWith(final RestoreJob later) {
    return new RestoreJob(
        site, later.chunks, afterFailsafe || later.afterFailsafe, afterRearm || later.afterRearm);
  }

  public ChunkPos next() {
    return new ChunkPos(chunks.getFirst());
  }

  public RestoreJob advanced() {
    return new RestoreJob(
        site, List.copyOf(chunks.subList(1, chunks.size())), afterFailsafe, afterRearm);
  }

  public boolean isDone() {
    return chunks.isEmpty();
  }
}
