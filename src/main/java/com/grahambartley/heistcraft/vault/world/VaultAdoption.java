package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.mixin.SinglePoolElementAccessor;
import com.grahambartley.heistcraft.vault.deed.VaultRetirement;
import com.grahambartley.heistcraft.vault.roll.InteriorPlans;
import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.grahambartley.heistcraft.vault.site.VaultRoom;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultSocket;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.LongStream;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public final class VaultAdoption {

  private static final int JACKET = 1;
  private static final int ADOPTIONS_PER_TICK = 4;
  private static final int REQUESTED_AT_ONCE = 64;
  private static final Map<RegistryKey<World>, Deque<Long>> WAITING = new HashMap<>();
  private static final Map<RegistryKey<World>, Set<Long>> QUEUED = new HashMap<>();

  private VaultAdoption() {}

  public static void register() {
    ServerChunkEvents.CHUNK_LOAD.register(VaultAdoption::chunkLoaded);
    ServerTickEvents.END_WORLD_TICK.register(VaultAdoption::adoptWaiting);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> forgetQueues());
  }

  public static void forgetQueues() {
    WAITING.clear();
    QUEUED.clear();
  }

  private static void chunkLoaded(final ServerWorld world, final WorldChunk chunk) {
    final long[] starts = vaultStartsOf(chunk);
    if (starts.length > 0) {
      final VaultSites sites = VaultSites.of(world);
      if (!sites.scanned(chunk.getPos().toLong())) {
        queue(world, chunk.getPos().toLong());
      }
      for (final long start : starts) {
        sites.byKey(start).ifPresent(site -> queueUnscanned(world, sites, site.bounds()));
      }
    }
  }

  private static long[] vaultStartsOf(final WorldChunk chunk) {
    return chunk.getStructureReferences().entrySet().stream()
        .filter(reference -> reference.getKey() instanceof VaultStructure)
        .flatMapToLong(reference -> reference.getValue().longStream())
        .toArray();
  }

  private static void queue(final ServerWorld world, final long chunk) {
    if (QUEUED.computeIfAbsent(world.getRegistryKey(), key -> new HashSet<>()).add(chunk)) {
      WAITING.computeIfAbsent(world.getRegistryKey(), key -> new ArrayDeque<>()).add(chunk);
    }
  }

  private static void adoptWaiting(final ServerWorld world) {
    final Deque<Long> waiting = WAITING.get(world.getRegistryKey());
    if (waiting == null) {
      return;
    }
    final VaultSites sites = VaultSites.of(world);
    final Set<Long> queued = QUEUED.get(world.getRegistryKey());
    int budget = ADOPTIONS_PER_TICK;
    for (final long chunk : waiting.stream().limit(REQUESTED_AT_ONCE).toList()) {
      final ChunkPos pos = new ChunkPos(chunk);
      if (sites.scanned(chunk)) {
        waiting.remove(chunk);
        queued.remove(chunk);
      } else if (!SiteChunks.editable(world, pos)) {
        SiteChunks.request(world, pos);
      } else if (budget > 0) {
        budget--;
        waiting.remove(chunk);
        queued.remove(chunk);
        adopt(world, pos);
      }
    }
  }

  public static void adopt(final ServerWorld world, final ChunkPos pos) {
    if (!world.isChunkLoaded(pos.x, pos.z)) {
      return;
    }
    final WorldChunk chunk = world.getChunk(pos.x, pos.z);
    final VaultSites sites = VaultSites.of(world);
    final boolean unscanned = !sites.scanned(pos.toLong());
    for (final VaultSite site : sitesReferencedBy(world, chunk, sites)) {
      if (unscanned) {
        VaultFixtureScan.scan(world, chunk, sites, site);
      }
      queueUnscanned(world, sites, site.bounds());
    }
    if (unscanned) {
      retireWhatThisChunkCutShort(world, chunk, sites);
    }
    sites.markScanned(pos.toLong());
  }

  private static List<VaultSite> sitesReferencedBy(
      final ServerWorld world, final WorldChunk chunk, final VaultSites sites) {
    final List<VaultSite> found = new ArrayList<>();
    chunk
        .getStructureReferences()
        .forEach(
            (structure, starts) -> {
              if (structure instanceof VaultStructure vault) {
                for (final long start : starts.toLongArray()) {
                  sites
                      .byKey(start)
                      .or(() -> adoptedStart(world, chunk, sites, vault, start))
                      .ifPresent(found::add);
                }
              }
            });
    return found;
  }

  private static Optional<VaultSite> adoptedStart(
      final ServerWorld world,
      final WorldChunk chunk,
      final VaultSites sites,
      final VaultStructure vault,
      final long key) {
    return world
        .getStructureAccessor()
        .getStructureStarts(ChunkSectionPos.from(chunk), vault)
        .stream()
        .filter(start -> start.getPos().toLong() == key)
        .findFirst()
        .flatMap(start -> site(world, sites, vault, start));
  }

  private static void retireWhatThisChunkCutShort(
      final ServerWorld world, final WorldChunk chunk, final VaultSites sites) {
    final long[] starts = vaultStartsOf(chunk);
    for (final VaultSite site : sites.inChunk(chunk.getPos())) {
      if (site.active()
          && site.wards().stream().anyMatch(ward -> reaches(ward, chunk.getPos()))
          && LongStream.of(starts).noneMatch(start -> start == site.key())) {
        HeistCraft.LOGGER.info(
            "Retiring the vault at {}: its ward reaches {}, which is older than the vault",
            site.bounds().getCenter(),
            chunk.getPos());
        VaultRetirement.abandon(world, site);
      }
    }
  }

  private static boolean reaches(final BlockBox ward, final ChunkPos chunk) {
    return ward.intersectsXZ(
        chunk.getStartX(), chunk.getStartZ(), chunk.getEndX(), chunk.getEndZ());
  }

  private static void queueUnscanned(
      final ServerWorld world, final VaultSites sites, final BlockBox bounds) {
    for (final long chunk : SiteChunks.of(bounds)) {
      if (!sites.scanned(chunk)) {
        queue(world, chunk);
      }
    }
  }

  private static Optional<VaultSite> site(
      final ServerWorld world,
      final VaultSites sites,
      final VaultStructure structure,
      final StructureStart start) {
    if (!start.hasChildren()) {
      return Optional.empty();
    }
    final long key = start.getPos().toLong();
    final Optional<VaultSite> known = sites.byKey(key);
    if (known.isPresent()) {
      return known;
    }
    final BlockBox bounds =
        structure.siteBounds(
            VaultBasin.builtBounds(start.getChildren()).orElse(start.getBoundingBox()));
    final List<VaultSocket> sockets =
        InteriorWorldgen.siteSockets(start.getChildren(), structure.liquidSettings());
    final VaultSite fresh =
        VaultSite.fresh(
                start.getPos(), structure.vaultKey(), bounds, wardsOf(start), bounds.getCenter())
            .withRooms(roomsOf(start))
            .withSockets(sockets)
            .withStaffRooms(
                StaffRooms.of(world.getStructureTemplateManager(), start.getChildren(), sockets));
    sites.put(fresh);
    return Optional.of(fresh);
  }

  private static List<BlockBox> wardsOf(final StructureStart start) {
    final List<BlockBox> wards = new ArrayList<>();
    for (final StructurePiece piece : start.getChildren()) {
      if (isVaultRoom(piece)) {
        wards.add(insideJacket(piece.getBoundingBox()));
      }
    }
    return wards;
  }

  public static List<VaultRoom> roomsOf(final StructureStart start) {
    final List<VaultRoom> rooms = new ArrayList<>();
    for (final StructurePiece piece : start.getChildren()) {
      templatePath(piece)
          .flatMap(RoomNames::of)
          .ifPresent(name -> rooms.add(new VaultRoom(name, piece.getBoundingBox())));
    }
    return rooms;
  }

  static BlockBox insideJacket(final BlockBox piece) {
    return new BlockBox(
        piece.getMinX() + JACKET,
        piece.getMinY() + JACKET,
        piece.getMinZ() + JACKET,
        piece.getMaxX() - JACKET,
        piece.getMaxY() - JACKET,
        piece.getMaxZ() - JACKET);
  }

  static boolean isVaultRoom(final StructurePiece piece) {
    return templatePath(piece).map(InteriorPlans::isVaultRoom).orElse(false);
  }

  static boolean isPiece(final StructurePiece piece, final String pathFragment) {
    return templatePath(piece).map(path -> path.contains(pathFragment)).orElse(false);
  }

  private static Optional<String> templatePath(final StructurePiece piece) {
    return piece instanceof PoolStructurePiece pool
            && pool.getPoolElement() instanceof SinglePoolElement single
        ? ((SinglePoolElementAccessor) single).heistCraft$location().left().map(Identifier::getPath)
        : Optional.empty();
  }
}
