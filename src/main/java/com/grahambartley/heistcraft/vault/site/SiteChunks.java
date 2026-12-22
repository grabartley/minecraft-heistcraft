package com.grahambartley.heistcraft.vault.site;

import com.grahambartley.heistcraft.mixin.ServerEntityManagerAccessor;
import com.grahambartley.heistcraft.mixin.ServerWorldAccessor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.entity.EntityTrackingStatus;

public final class SiteChunks {

  private static final int TICKET_RADIUS = 1;
  private static final int TICKET_TICKS = 100;
  private static final ChunkTicketType<ChunkPos> TICKET =
      ChunkTicketType.create(
          "heistcraft_vault_site", Comparator.comparingLong(ChunkPos::toLong), TICKET_TICKS);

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

  public static boolean editable(final ServerWorld world, final ChunkPos chunk) {
    for (int x = chunk.x - TICKET_RADIUS; x <= chunk.x + TICKET_RADIUS; x++) {
      for (int z = chunk.z - TICKET_RADIUS; z <= chunk.z + TICKET_RADIUS; z++) {
        if (!world.isChunkLoaded(x, z)) {
          return false;
        }
      }
    }
    return true;
  }

  // isChunkLoaded(long) only means the entity data is read. Lookups and ENTITY_LOAD wait for the
  // chunk's tracking status, which Minecraft updates later on the main thread.
  public static boolean entitiesLoaded(final ServerWorld world, final ChunkPos chunk) {
    final EntityTrackingStatus status =
        ((ServerEntityManagerAccessor) ((ServerWorldAccessor) world).heistCraft$entityManager())
            .heistCraft$trackingStatuses()
            .get(chunk.toLong());
    return world.isChunkLoaded(chunk.toLong()) && status != null && status.shouldTrack();
  }

  public static void request(final ServerWorld world, final ChunkPos chunk) {
    world.getChunkManager().addTicket(TICKET, chunk, TICKET_RADIUS, chunk);
  }

  public static void hold(final ServerWorld world, final VaultSite site) {
    of(site.bounds()).stream().map(ChunkPos::new).forEach(chunk -> request(world, chunk));
  }
}
