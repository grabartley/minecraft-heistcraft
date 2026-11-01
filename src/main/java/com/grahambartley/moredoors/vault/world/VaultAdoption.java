package com.grahambartley.moredoors.vault.world;

import com.grahambartley.moredoors.mixin.SinglePoolElementAccessor;
import com.grahambartley.moredoors.vault.seal.SealedDoorSeedBlock;
import com.grahambartley.moredoors.vault.seal.SealedDoors;
import com.grahambartley.moredoors.vault.seal.VaultBlocks;
import com.grahambartley.moredoors.vault.seal.VaultMarkerBlock;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.site.VaultSite;
import com.grahambartley.moredoors.vault.site.VaultSites;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BellBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.structure.pool.StructurePoolElement;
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
  private static final Map<RegistryKey<World>, Deque<Long>> PENDING = new HashMap<>();

  private VaultAdoption() {}

  public static void register() {
    ServerChunkEvents.CHUNK_LOAD.register(VaultAdoption::chunkLoaded);
    ServerTickEvents.END_WORLD_TICK.register(VaultAdoption::adoptPending);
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
    if (pending == null) {
      return;
    }
    while (!pending.isEmpty()) {
      adopt(world, new ChunkPos(pending.poll()));
    }
  }

  private static void adopt(final ServerWorld world, final ChunkPos pos) {
    if (!world.isChunkLoaded(pos.x, pos.z)) {
      return;
    }
    final WorldChunk chunk = world.getChunk(pos.x, pos.z);
    final VaultSites sites = VaultSites.of(world);
    for (final Map.Entry<Structure, it.unimi.dsi.fastutil.longs.LongSet> reference :
        chunk.getStructureReferences().entrySet()) {
      if (reference.getKey() instanceof VaultStructure structure && !sites.scanned(pos.toLong())) {
        for (final StructureStart start :
            world
                .getStructureAccessor()
                .getStructureStarts(ChunkSectionPos.from(chunk), structure)) {
          site(sites, structure, start).ifPresent(site -> scan(world, chunk, sites, site));
        }
        sites.markScanned(pos.toLong());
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
      if (piece instanceof PoolStructurePiece pool && isVaultRoom(pool.getPoolElement())) {
        wards.add(pool.getBoundingBox());
      }
    }
    return wards;
  }

  private static boolean isVaultRoom(final StructurePoolElement element) {
    return element instanceof SinglePoolElement single
        && ((SinglePoolElementAccessor) single)
            .moreDoors$location()
            .left()
            .map(id -> id.getPath().contains(WARD_PIECE))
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
            if (state.isIn(VaultBlocks.FIXTURES)) {
              fixture(
                  world,
                  sites,
                  site.key(),
                  new BlockPos(pos.getStartX() + x, baseY + y, pos.getStartZ() + z),
                  state);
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
      sites.update(
          key,
          site ->
              kind == VaultFixture.ENTRANCE ? site.withEntrance(pos) : site.withFixture(kind, pos));
    } else if (state.getBlock() instanceof BellBlock) {
      sites.update(key, site -> site.withFixture(VaultFixture.BELL, pos));
    } else if (state.getBlock() instanceof VaultFixtureBlock block) {
      sites.update(key, site -> site.withFixture(block.fixture(state), pos));
    }
  }
}
