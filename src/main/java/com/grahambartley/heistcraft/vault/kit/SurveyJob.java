package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.fence.Hideouts;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.world.VaultStructure;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.StructureTags;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.StructurePresence;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.gen.chunk.placement.StructurePlacement;
import net.minecraft.world.gen.chunk.placement.StructurePlacementCalculator;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.world.gen.structure.Structure;

public final class SurveyJob {

  private static final int RINGS = 8;

  private final ServerWorld world;
  private final UUID holder;
  private final SurveyTarget target;
  private final long seed;
  private final List<Route> routes;
  private final SurveySearch search;
  private CompletableFuture<List<Candidate>> layouts;

  private SurveyJob(
      final ServerWorld world,
      final UUID holder,
      final SurveyTarget target,
      final long seed,
      final List<Route> routes,
      final SurveySearch search) {
    this.world = world;
    this.holder = holder;
    this.target = target;
    this.seed = seed;
    this.routes = routes;
    this.search = search;
  }

  public static SurveyJob start(
      final ServerWorld world, final UUID holder, final BlockPos from, final SurveyTarget target) {
    final StructurePlacementCalculator calculator =
        world.getChunkManager().getStructurePlacementCalculator();
    final List<Route> routes = routes(world, calculator, target);
    final int regionSize = routes.isEmpty() ? 1 : routes.getFirst().placement().getSpacing();
    final ChunkPos origin = new ChunkPos(from);
    final SurveySearch search =
        new SurveySearch(origin.x, origin.z, regionSize, routes.isEmpty() ? -1 : RINGS);
    final SurveyJob job =
        new SurveyJob(world, holder, target, calculator.getStructureSeed(), routes, search);
    job.noteKnownSites();
    return job;
  }

  private static List<Route> routes(
      final ServerWorld world,
      final StructurePlacementCalculator calculator,
      final SurveyTarget target) {
    final List<Route> routes = new ArrayList<>();
    world
        .getRegistryManager()
        .get(RegistryKeys.STRUCTURE)
        .streamEntries()
        .filter(entry -> leadsTo(entry, target))
        .forEach(
            entry -> {
              for (final StructurePlacement placement : calculator.getPlacements(entry)) {
                if (placement instanceof RandomSpreadStructurePlacement spread) {
                  routes.add(new Route(spread, entry));
                }
              }
            });
    return List.copyOf(routes);
  }

  private static boolean leadsTo(
      final RegistryEntry<Structure> structure, final SurveyTarget target) {
    if (target.isHideout()) {
      return structure.isIn(StructureTags.VILLAGE);
    }
    return structure.value() instanceof VaultStructure vault
        && target.equals(SurveyTarget.of(vault.vaultKey()));
  }

  private void noteKnownSites() {
    for (final VaultSite site : VaultSites.of(world).all()) {
      if (isTarget(site) && isOpenTo(site)) {
        final ChunkPos start = new ChunkPos(site.key());
        search.found(new SurveySearch.Chunk(start.x, start.z));
      }
    }
  }

  private boolean isTarget(final VaultSite site) {
    return target.equals(SurveyTarget.of(site.type()));
  }

  private boolean isOpenTo(final VaultSite site) {
    return !site.run().retired() && !site.run().sharesTaken().contains(holder);
  }

  public void work(final long stopAt) {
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
      final int size = route.placement().getSpacing();
      final ChunkPos start =
          route.placement().getStartChunk(seed, region.x() * size, region.z() * size);
      final Optional<VaultSite> known =
          VaultSites.of(world).byKey(start.toLong()).filter(this::isTarget);
      if (known.isEmpty()) {
        unknown.add(new Candidate(start, route));
      } else if (isOpenTo(known.get())) {
        search.found(new SurveySearch.Chunk(start.x, start.z));
      }
    }
    final StructureContexts contexts = StructureContexts.of(world);
    layouts =
        CompletableFuture.supplyAsync(
                () -> unknown.stream().filter(next -> contexts.answers(next, target)).toList(),
                Util.getMainWorkerExecutor())
            .exceptionally(
                problem -> {
                  HeistCraft.LOGGER.error("A survey could not check a layout", problem);
                  return List.of();
                });
  }

  private void confirm(final Candidate candidate) {
    final ChunkPos start = candidate.start();
    if (target.isHideout() ? generatedHideoutAt(candidate) : mayStartAt(candidate)) {
      search.found(new SurveySearch.Chunk(start.x, start.z));
    }
  }

  private boolean mayStartAt(final Candidate candidate) {
    final Route route = candidate.route();
    return world
            .getStructureAccessor()
            .getStructurePresence(
                candidate.start(), route.structure().value(), route.placement(), false)
        != StructurePresence.START_NOT_PRESENT;
  }

  private boolean generatedHideoutAt(final Candidate candidate) {
    final ChunkPos start = candidate.start();
    final StructureStart village =
        world
            .getChunk(start.x, start.z, ChunkStatus.STRUCTURE_STARTS)
            .getStructureStart(candidate.route().structure().value());
    return village != null && Hideouts.heldBy(village);
  }

  public boolean isOver() {
    return layouts == null && search.isOver();
  }

  public Optional<SurveySearch.Chunk> best() {
    return search.best();
  }

  ServerWorld world() {
    return world;
  }

  SurveyTarget target() {
    return target;
  }

  private record Route(
      RandomSpreadStructurePlacement placement, RegistryEntry<Structure> structure) {}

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

    boolean answers(final Candidate candidate, final SurveyTarget target) {
      return target.isHideout() ? holdsHideout(candidate) : fits(candidate);
    }

    private boolean holdsHideout(final Candidate candidate) {
      final Structure structure = candidate.route().structure().value();
      return Hideouts.heldBy(
          structure.createStructureStart(
              registries,
              generator,
              generator.getBiomeSource(),
              noise,
              templates,
              worldSeed,
              candidate.start(),
              0,
              heights,
              structure.getValidBiomes()::contains));
    }

    private boolean fits(final Candidate candidate) {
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
