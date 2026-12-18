package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultRoom;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;

public final class VaultRooms {

  private static final Set<DimensionKey> CHECKED = new HashSet<>();

  private VaultRooms() {}

  public static void forget() {
    CHECKED.clear();
  }

  public static VaultSite of(final ServerWorld world, final VaultSite site) {
    final DimensionKey key = DimensionKey.of(world, site);
    if (!site.rooms().isEmpty() || CHECKED.contains(key)) {
      return site;
    }
    final ChunkPos start = new ChunkPos(site.key());
    final Chunk chunk = world.getChunk(start.x, start.z, ChunkStatus.STRUCTURE_STARTS, false);
    if (chunk == null) {
      return site;
    }
    CHECKED.add(key);
    return chunk.getStructureStarts().entrySet().stream()
        .filter(entry -> entry.getKey() instanceof VaultStructure)
        .map(Map.Entry::getValue)
        .filter(found -> found.hasChildren() && found.getPos().toLong() == site.key())
        .findFirst()
        .map(VaultAdoption::roomsOf)
        .filter(rooms -> !rooms.isEmpty())
        .map(rooms -> rooms(world, site, rooms))
        .orElse(site);
  }

  private static VaultSite rooms(
      final ServerWorld world, final VaultSite site, final List<VaultRoom> rooms) {
    return VaultSites.of(world).update(site.key(), current -> current.withRooms(rooms));
  }
}
