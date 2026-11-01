package com.grahambartley.moredoors.vault.world;

import com.grahambartley.moredoors.mixin.SinglePoolElementAccessor;
import com.grahambartley.moredoors.vault.VaultEvents;
import com.grahambartley.moredoors.vault.seal.SealedDoorSeedBlock;
import com.grahambartley.moredoors.vault.seal.SealedDoors;
import com.grahambartley.moredoors.vault.seal.SideDoorSeedBlock;
import com.grahambartley.moredoors.vault.seal.VaultBlocks;
import com.grahambartley.moredoors.vault.seal.VaultMarkerBlock;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.site.VaultSite;
import com.grahambartley.moredoors.vault.site.VaultSites;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BellBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.structure.Structure;

public final class VaultAdoption {

  private static final String WARD_PIECE = "/vault_room";
  private static final int JACKET = 1;
  private static final int LOADS_PER_TICK = 4;
  private static final int TICKET_TICKS = 100;
  private static final ChunkTicketType<ChunkPos> TICKET =
      ChunkTicketType.create(
          "more_doors_vault_adoption", Comparator.comparingLong(ChunkPos::toLong), TICKET_TICKS);
  private static final Map<RegistryKey<World>, Deque<Long>> PENDING = new HashMap<>();
  private static final Map<RegistryKey<World>, Deque<Long>> MISSING = new HashMap<>();
  private static final Set<Long> QUEUED = new HashSet<>();

  private VaultAdoption() {}

  public static void register() {
    ServerChunkEvents.CHUNK_LOAD.register(VaultAdoption::chunkLoaded);
    ServerTickEvents.END_WORLD_TICK.register(VaultAdoption::adoptPending);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> forgetQueues());
  }

  private static void forgetQueues() {
    PENDING.clear();
    MISSING.clear();
    QUEUED.clear();
  }

  private static void chunkLoaded(final ServerWorld world, final WorldChunk chunk) {
    if (chunk.getStructureReferences().keySet().stream()
        .anyMatch(VaultStructure.class::isInstance)) {
      PENDING
          .computeIfAbsent(world.getRegistryKey(), key -> new ArrayDeque<>())
          .add(chunk.getPos().toLong());
    }
  }

  private static void adoptPending(final ServerWorld world) {
    final Deque<Long> pending = PENDING.get(world.getRegistryKey());
    if (pending != null) {
      while (!pending.isEmpty()) {
        adopt(world, new ChunkPos(pending.poll()));
      }
    }
    loadTheRest(world);
  }

  private static void loadTheRest(final ServerWorld world) {
    final Deque<Long> missing = MISSING.get(world.getRegistryKey());
    if (missing == null) {
      return;
    }
    final VaultSites sites = VaultSites.of(world);
    int budget = LOADS_PER_TICK;
    while (budget > 0 && !missing.isEmpty()) {
      final long chunk = missing.poll();
      final ChunkPos pos = new ChunkPos(chunk);
      if (sites.scanned(chunk)) {
        QUEUED.remove(chunk);
      } else if (world.isChunkLoaded(pos.x, pos.z)) {
        budget--;
        adopt(world, pos);
        QUEUED.remove(chunk);
      } else {
        budget--;
        world.getChunkManager().addTicket(TICKET, pos, 0, pos);
        missing.add(chunk);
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
    for (final Structure structure : chunk.getStructureReferences().keySet()) {
      if (structure instanceof VaultStructure vault) {
        for (final StructureStart start :
            world.getStructureAccessor().getStructureStarts(ChunkSectionPos.from(chunk), vault)) {
          site(sites, vault, start)
              .ifPresent(
                  site -> {
                    if (unscanned) {
                      scan(world, chunk, sites, site);
                    }
                    queueUnscanned(world, sites, start);
                  });
        }
      }
    }
    sites.markScanned(pos.toLong());
  }

  private static void queueUnscanned(
      final ServerWorld world, final VaultSites sites, final StructureStart start) {
    for (final StructurePiece piece : start.getChildren()) {
      final BlockBox box = piece.getBoundingBox();
      for (int x = box.getMinX() >> 4; x <= box.getMaxX() >> 4; x++) {
        for (int z = box.getMinZ() >> 4; z <= box.getMaxZ() >> 4; z++) {
          final long chunk = ChunkPos.toLong(x, z);
          if (!sites.scanned(chunk) && QUEUED.add(chunk)) {
            MISSING.computeIfAbsent(world.getRegistryKey(), key -> new ArrayDeque<>()).add(chunk);
          }
        }
      }
    }
  }

  private static Optional<VaultSite> site(
      final VaultSites sites, final VaultStructure structure, final StructureStart start) {
    if (!start.hasChildren()) {
      return Optional.empty();
    }
    final long key = start.getPos().toLong();
    final Optional<VaultSite> known = sites.byKey(key);
    if (known.isPresent()) {
      return known;
    }
    final BlockBox bounds = start.getBoundingBox();
    final VaultSite fresh =
        VaultSite.fresh(
            start.getPos(), structure.vault(), bounds, wardsOf(start), bounds.getCenter());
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

  private static BlockBox insideJacket(final BlockBox piece) {
    return new BlockBox(
        piece.getMinX() + JACKET,
        piece.getMinY() + JACKET,
        piece.getMinZ() + JACKET,
        piece.getMaxX() - JACKET,
        piece.getMaxY() - JACKET,
        piece.getMaxZ() - JACKET);
  }

  static boolean isVaultRoom(final StructurePiece piece) {
    return isPiece(piece, WARD_PIECE);
  }

  static boolean isPiece(final StructurePiece piece, final String pathFragment) {
    return piece instanceof PoolStructurePiece pool
        && pool.getPoolElement() instanceof SinglePoolElement single
        && ((SinglePoolElementAccessor) single)
            .moreDoors$location()
            .left()
            .map(id -> id.getPath().contains(pathFragment))
            .orElse(false);
  }

  private static void scan(
      final ServerWorld world,
      final WorldChunk chunk,
      final VaultSites sites,
      final VaultSite site) {
    final ChunkSection[] sections = chunk.getSectionArray();
    final ChunkPos pos = chunk.getPos();
    for (int index = 0; index < sections.length; index++) {
      final ChunkSection section = sections[index];
      if (section.isEmpty() || !section.hasAny(state -> state.isIn(VaultBlocks.FIXTURES))) {
        continue;
      }
      final int baseY = ChunkSectionPos.getBlockCoord(chunk.sectionIndexToCoord(index));
      for (int y = 0; y < 16; y++) {
        for (int z = 0; z < 16; z++) {
          for (int x = 0; x < 16; x++) {
            final BlockState state = section.getBlockState(x, y, z);
            final BlockPos cell = new BlockPos(pos.getStartX() + x, baseY + y, pos.getStartZ() + z);
            if (state.isIn(VaultBlocks.FIXTURES) && site.contains(cell)) {
              fixture(world, sites, site.key(), cell, state);
            }
          }
        }
      }
    }
  }

  private static void fixture(
      final ServerWorld world,
      final VaultSites sites,
      final long key,
      final BlockPos pos,
      final BlockState state) {
    if (state.getBlock() instanceof SealedDoorSeedBlock) {
      SealedDoors.grow(world, pos, state)
          .ifPresent(
              door ->
                  sites.update(
                      key, site -> site.withFixture(VaultFixture.SEALED_DOOR, door.origin())));
    } else if (state.getBlock() instanceof VaultMarkerBlock) {
      final VaultFixture kind = state.get(VaultMarkerBlock.KIND);
      world.setBlockState(pos, Blocks.AIR.getDefaultState());
      final VaultSite marked =
          sites.update(
              key,
              site ->
                  kind == VaultFixture.ENTRANCE
                      ? site.withEntrance(pos)
                      : site.withFixture(kind, pos));
      VaultEvents.FIXTURE_FOUND.invoker().onFixtureFound(world, marked, kind, pos);
    } else if (state.getBlock() instanceof SideDoorSeedBlock) {
      SealedDoors.growSideDoor(world, pos, state);
    } else if (state.isOf(Blocks.SCULK_CATALYST)) {
      sites.update(key, site -> site.withFixture(VaultFixture.CATALYST, pos));
    } else if (state.getBlock() instanceof BellBlock) {
      sites.update(key, site -> site.withFixture(VaultFixture.BELL, pos));
    } else if (state.getBlock() instanceof VaultFixtureBlock block) {
      sites.update(key, site -> site.withFixture(block.fixture(state), pos));
    }
  }
}
