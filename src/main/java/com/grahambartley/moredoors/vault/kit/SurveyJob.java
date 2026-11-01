package com.grahambartley.moredoors.vault.kit;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.vault.VaultType;
import com.grahambartley.moredoors.vault.site.VaultSite;
import com.grahambartley.moredoors.vault.site.VaultSites;
import com.grahambartley.moredoors.vault.world.VaultPlacement;
import com.grahambartley.moredoors.vault.world.VaultStructure;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.StructurePresence;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.placement.StructurePlacement;
import net.minecraft.world.gen.chunk.placement.StructurePlacementCalculator;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.world.gen.structure.Structure;

final class SurveyJob {

  private static final int RINGS = 8;

  private final ServerWorld world;
  private final UUID holder;
  private final VaultType type;
  private final long seed;
  private final List<Route> routes;
  private final SurveySearch search;
  private CompletableFuture<List<Candidate>> layouts;

  private SurveyJob(
      final ServerWorld world,
      final UUID holder,
      final VaultType type,
      final long seed,
      final List<Route> routes,
      final SurveySearch search) {
    this.world = world;
    this.holder = holder;
    this.type = type;
    this.seed = seed;
    this.routes = routes;
    this.search = search;
  }

  static SurveyJob start(
      final ServerWorld world, final UUID holder, final BlockPos from, final VaultType type) {
    final StructurePlacementCalculator calculator =
        world.getChunkManager().getStructurePlacementCalculator();
    final List<Route> routes = routes(world, calculator, type);
    final int regionSize = routes.isEmpty() ? 1 : routes.getFirst().placement().regionSize();
    final ChunkPos origin = new ChunkPos(from);
    final SurveySearch search =
        new SurveySearch(origin.x, origin.z, regionSize, routes.isEmpty() ? -1 : RINGS);
    final SurveyJob job =
        new SurveyJob(world, holder, type, calculator.getStructureSeed(), routes, search);
    job.noteKnownSites();
    return job;
  }

  private static List<Route> routes(
      final ServerWorld world,
      final StructurePlacementCalculator calculator,
      final VaultType type) {
    final List<Route> routes = new ArrayList<>();
    world
        .getRegistryManager()
        .get(RegistryKeys.STRUCTURE)
        .streamEntries()
        .filter(entry -> entry.value() instanceof VaultStructure vault && vault.vault() == type)
        .forEach(
            entry -> {
              for (final StructurePlacement placement : calculator.getPlacements(entry)) {
                if (placement instanceof VaultPlacement vault) {
                  routes.add(new Route(vault, entry));
                }
              }
            });
    return List.copyOf(routes);
  }

  private void noteKnownSites() {
    for (final VaultSite site : VaultSites.of(world).all()) {
      if (site.type() == type && isOpenTo(site)) {
        final ChunkPos start = new ChunkPos(site.key());
        search.found(new SurveySearch.Chunk(start.x, start.z));
      }
    }
  }

  private boolean isOpenTo(final VaultSite site) {
    return !site.run().retired() && !site.run().sharesTaken().contains(holder);
  }

  void work(final long stopAt) {
    while (!isOver() && System.nanoTime() < stopAt) {
      if (layouts == null) {
        search.next().ifPresent(this::begin);
      }
      if (layouts != null) {
        if (!layouts.isDone()) {
          return;
        }
        final List<Candidate> possible = layouts.join();
        layouts = null;
        possible.forEach(this::confirm);
      }
    }
  }

  private void begin(final SurveySearch.Region region) {
    final List<Candidate> unknown = new ArrayList<>();
    for (final Route route : routes) {
      final int size = route.placement().regionSize();
      final ChunkPos start =
          route.placement().getStartChunk(seed, region.x() * size, region.z() * size);
      final Optional<VaultSite> known = VaultSites.of(world).byKey(start.toLong());
      if (known.isEmpty()) {
        unknown.add(new Candidate(start, route));
      } else if (isOpenTo(known.get())) {
        search.found(new SurveySearch.Chunk(start.x, start.z));
      }
    }
    final StructureContexts contexts = StructureContexts.of(world);
    layouts =
        CompletableFuture.supplyAsync(
                () -> unknown.stream().filter(next -> contexts.fits(next)).toList(),
                Util.getMainWorkerExecutor())
            .exceptionally(
                problem -> {
                  MoreDoors.LOGGER.error("A survey could not check a vault layout", problem);
                  return List.of();
                });
  }

  private void confirm(final Candidate candidate) {
    final Route route = candidate.route();
    final ChunkPos start = candidate.start();
    if (world
            .getStructureAccessor()
            .getStructurePresence(start, route.structure().value(), route.placement(), false)
        != StructurePresence.START_NOT_PRESENT) {
      search.found(new SurveySearch.Chunk(start.x, start.z));
    }
  }

  boolean isOver() {
    return layouts == null && search.isOver();
  }

  Optional<SurveySearch.Chunk> best() {
    return search.best();
  }

  ServerWorld world() {
    return world;
  }

  VaultType type() {
    return type;
  }

  private record Route(VaultPlacement placement, RegistryEntry<Structure> structure) {}

  private record Candidate(ChunkPos start, Route route) {}

  private record StructureContexts(
      DynamicRegistryManager registries,
      ChunkGenerator generator,
      NoiseConfig noise,
      StructureTemplateManager templates,
      long worldSeed,
      HeightLimitView heights) {

    static StructureContexts of(final ServerWorld world) {
      final ServerChunkManager manager = world.getChunkManager();
      return new StructureContexts(
          world.getRegistryManager(),
          manager.getChunkGenerator(),
          manager.getNoiseConfig(),
          world.getStructureTemplateManager(),
          world.getSeed(),
          world);
    }

    boolean fits(final Candidate candidate) {
      final Structure structure = candidate.route().structure().value();
      return structure
          .getValidStructurePosition(
              new Structure.Context(
                  registries,
                  generator,
                  generator.getBiomeSource(),
                  noise,
                  templates,
                  worldSeed,
                  candidate.start(),
                  heights,
                  structure.getValidBiomes()::contains))
          .isPresent();
    }
  }
}
