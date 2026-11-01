package com.grahambartley.moredoors.vault.site;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;

public final class SiteChunks {

  private static final int TICKET_RADIUS = 1;
  private static final int TICKET_TICKS = 60;
  private static final ChunkTicketType<ChunkPos> TICKET =
      ChunkTicketType.create(
          "more_doors_vault_site", Comparator.comparingLong(ChunkPos::toLong), TICKET_TICKS);

  private SiteChunks() {}

  public static List<Long> of(final BlockBox box) {
    final List<Long> chunks = new ArrayList<>();
    for (int x = box.getMinX() >> 4; x <= box.getMaxX() >> 4; x++) {
      for (int z = box.getMinZ() >> 4; z <= box.getMaxZ() >> 4; z++) {
        chunks.add(ChunkPos.toLong(x, z));
      }
    }
    return chunks;
  }

  public static boolean allLoaded(final ServerWorld world, final VaultSite site) {
    return of(site.bounds()).stream()
        .map(ChunkPos::new)
        .allMatch(chunk -> world.isChunkLoaded(chunk.x, chunk.z));
  }

  public static void hold(final ServerWorld world, final VaultSite site) {
    of(site.bounds()).stream()
        .map(ChunkPos::new)
        .forEach(chunk -> world.getChunkManager().addTicket(TICKET, chunk, TICKET_RADIUS, chunk));
  }
}
