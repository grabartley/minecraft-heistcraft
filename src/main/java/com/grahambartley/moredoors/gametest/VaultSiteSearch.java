package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.gametest.audit.GroundKind;
import com.grahambartley.moredoors.gametest.audit.SiteCase;
import com.grahambartley.moredoors.gametest.audit.SiteChoice;
import com.grahambartley.moredoors.mixin.SinglePoolElementAccessor;
import com.grahambartley.moredoors.vault.world.VaultPlacement;
import com.grahambartley.moredoors.vault.world.VaultStructure;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.world.gen.structure.Structure;

final class VaultSiteSearch {

  private static final int WIDE_RING = 20;
  private static final int LAST_RING = 60;
  private static final int SAMPLE = 8;
  private static final int SEA_LEVEL = 63;
  private static final int NETHER_SAMPLE_Y = 40;
  private static final int RESERVE_OFFSET = 100;

  record Found(SiteCase site, ServerWorld world, VaultStructure structure, ChunkPos chunk) {}

  private VaultSiteSearch() {}

  static Map<SiteCase, Found> search(
      final ServerWorld world,
      final String set,
      final List<String> names,
      final List<String> wanted) {
    final Map<SiteCase, Found> found = new LinkedHashMap<>();
    final VaultPlacement placement =
        (VaultPlacement)
            world
                .getRegistryManager()
                .get(RegistryKeys.STRUCTURE_SET)
                .get(Identifier.of(MoreDoors.MOD_ID, set))
                .placement();
    for (int ring = 0; ring < LAST_RING; ring++) {
      if (ring >= WIDE_RING && SiteChoice.missingShapes(wanted, found.keySet()).isEmpty()) {
        return found;
      }
      for (int x = -ring; x <= ring; x++) {
        for (int z = -ring; z <= ring; z++) {
          if (Math.max(Math.abs(x), Math.abs(z)) == ring) {
            cell(world, placement, x, z, names, found);
          }
        }
      }
    }
    return found;
  }

  private static void cell(
      final ServerWorld world,
      final VaultPlacement placement,
      final int x,
      final int z,
      final List<String> names,
      final Map<SiteCase, Found> found) {
    final int size = placement.getSpacing();
    final ChunkPos chunk = placement.getStartChunk(world.getSeed(), x * size, z * size);
    for (final String name : names) {
      final VaultStructure structure = (VaultStructure) VaultStructureRig.structure(world, name);
      startAt(world, structure, chunk)
          .ifPresent(
              start -> {
                final SiteCase site = caseOf(world, name, start);
                found.putIfAbsent(site, new Found(site, world, structure, chunk));
              });
    }
  }

  private static Optional<StructureStart> startAt(
      final ServerWorld world, final Structure structure, final ChunkPos chunk) {
    final ServerChunkManager manager = world.getChunkManager();
    final ChunkGenerator generator = manager.getChunkGenerator();
    if (!isInBiome(world, structure, chunk)) {
      return Optional.empty();
    }
    final StructureStart start =
        structure.createStructureStart(
            world.getRegistryManager(),
            generator,
            generator.getBiomeSource(),
            manager.getNoiseConfig(),
            world.getStructureTemplateManager(),
            world.getSeed(),
            chunk,
            0,
            world,
            structure.getValidBiomes()::contains);
    return start.hasChildren() ? Optional.of(start) : Optional.empty();
  }

  private static boolean isInBiome(
      final ServerWorld world, final Structure structure, final ChunkPos chunk) {
    final ServerChunkManager manager = world.getChunkManager();
    final ChunkGenerator generator = manager.getChunkGenerator();
    final NoiseConfig noise = manager.getNoiseConfig();
    final int x = chunk.getCenterX();
    final int z = chunk.getCenterZ();
    final int y =
        world.getRegistryKey() == World.NETHER
            ? NETHER_SAMPLE_Y
            : generator.getHeight(x, z, Heightmap.Type.WORLD_SURFACE_WG, world, noise);
    return IntStream.of(y, y - RESERVE_OFFSET)
        .anyMatch(
            level ->
                structure
                    .getValidBiomes()
                    .contains(
                        generator
                            .getBiomeSource()
                            .getBiome(
                                BiomeCoords.fromBlock(x),
                                BiomeCoords.fromBlock(level),
                                BiomeCoords.fromBlock(z),
                                noise.getMultiNoiseSampler())));
  }

  static String templatePath(final PoolStructurePiece piece) {
    return ((SinglePoolElementAccessor) (SinglePoolElement) piece.getPoolElement())
        .moreDoors$location()
        .left()
        .orElseThrow()
        .getPath();
  }

  private static SiteCase caseOf(
      final ServerWorld world, final String name, final StructureStart start) {
    final PoolStructurePiece first = (PoolStructurePiece) start.getChildren().getFirst();
    return new SiteCase(
        name, templatePath(first), first.getRotation().ordinal(), ground(world, start));
  }

  private static GroundKind ground(final ServerWorld world, final StructureStart start) {
    if (world.getRegistryKey() == World.NETHER) {
      return GroundKind.NETHER;
    }
    final ServerChunkManager manager = world.getChunkManager();
    final ChunkGenerator generator = manager.getChunkGenerator();
    final NoiseConfig noise = manager.getNoiseConfig();
    final BlockBox box = start.getChildren().getFirst().getBoundingBox();
    int lowest = Integer.MAX_VALUE;
    int highest = Integer.MIN_VALUE;
    boolean water = false;
    for (int x = box.getMinX(); x <= box.getMaxX(); x += SAMPLE) {
      for (int z = box.getMinZ(); z <= box.getMaxZ(); z += SAMPLE) {
        final int height = generator.getHeight(x, z, Heightmap.Type.OCEAN_FLOOR_WG, world, noise);
        lowest = Math.min(lowest, height);
        highest = Math.max(highest, height);
        water |= height < SEA_LEVEL;
      }
    }
    return GroundKind.of(lowest, highest, water);
  }
}
