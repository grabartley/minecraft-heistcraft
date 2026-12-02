package com.grahambartley.heistcraft.vault.deed;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.ChunkPos;

public record RetirementJob(long site, Optional<UUID> owner, List<Long> chunks) {

  public static final Codec<RetirementJob> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.LONG.fieldOf("site").forGetter(RetirementJob::site),
                      Uuids.CODEC.optionalFieldOf("owner").forGetter(RetirementJob::owner),
                      Codec.LONG.listOf().fieldOf("chunks").forGetter(RetirementJob::chunks))
                  .apply(instance, RetirementJob::new));

  public static RetirementJob over(
      final long site,
      final Optional<UUID> owner,
      final int minX,
      final int minZ,
      final int maxX,
      final int maxZ) {
    final List<Long> chunks = new ArrayList<>();
    for (int x = minX >> 4; x <= maxX >> 4; x++) {
      for (int z = minZ >> 4; z <= maxZ >> 4; z++) {
        chunks.add(ChunkPos.toLong(x, z));
      }
    }
    return new RetirementJob(site, owner, List.copyOf(chunks));
  }

  public ChunkPos next() {
    return new ChunkPos(chunks.getFirst());
  }

  public RetirementJob advanced() {
    return new RetirementJob(site, owner, List.copyOf(chunks.subList(1, chunks.size())));
  }

  public boolean isDone() {
    return chunks.isEmpty();
  }
}
