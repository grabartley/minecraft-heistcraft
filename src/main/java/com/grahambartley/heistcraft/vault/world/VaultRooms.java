package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.StaffRoom;
import com.grahambartley.heistcraft.vault.site.VaultRoom;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;

public final class VaultRooms {

  private static final Set<DimensionKey> CHECKED = new HashSet<>();

  private VaultRooms() {}

  public static void forget() {
    CHECKED.clear();
  }

  static void checkAgain(final ServerWorld world, final VaultSite site) {
    CHECKED.remove(DimensionKey.of(world, site));
  }

  public static VaultSite of(final ServerWorld world, final VaultSite site) {
    final DimensionKey key = DimensionKey.of(world, site);
    if ((!site.rooms().isEmpty() && !site.staffRooms().isEmpty()) || CHECKED.contains(key)) {
      return site;
    }
    final ChunkPos start = new ChunkPos(site.key());
    final Chunk chunk = world.getChunk(start.x, start.z, ChunkStatus.STRUCTURE_STARTS, false);
    if (chunk == null) {
      return site;
    }
    CHECKED.add(key);
    return VaultStarts.in(chunk, site).map(built -> filledIn(world, site, built)).orElse(site);
  }

  private static VaultSite filledIn(
      final ServerWorld world, final VaultSite site, final StructureStart built) {
    final List<VaultRoom> rooms =
        site.rooms().isEmpty() ? VaultAdoption.roomsOf(built) : site.rooms();
    final List<StaffRoom> staffRooms =
        site.staffRooms().isEmpty()
            ? StaffRooms.of(
                world.getStructureTemplateManager(), built.getChildren(), site.sockets())
            : site.staffRooms();
    return VaultSites.of(world)
        .update(site.key(), current -> current.withRooms(rooms).withStaffRooms(staffRooms));
  }
}
