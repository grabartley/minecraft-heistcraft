package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.gametest.AuditWorld;
import com.grahambartley.heistcraft.gametest.audit.AuditFault;
import com.grahambartley.heistcraft.gametest.audit.AuditGrid;
import com.grahambartley.heistcraft.gametest.audit.AuditRule;
import com.grahambartley.heistcraft.gametest.audit.AuditSite;
import com.grahambartley.heistcraft.gametest.audit.BuiltPieces;
import com.grahambartley.heistcraft.gametest.audit.GameCells;
import com.grahambartley.heistcraft.gametest.audit.LayoutSites;
import com.grahambartley.heistcraft.gametest.audit.PlacedPiece;
import com.grahambartley.heistcraft.gametest.audit.RolledLayouts;
import com.grahambartley.heistcraft.gametest.audit.ShapeBook;
import com.grahambartley.heistcraft.gametest.audit.SiteRing;
import com.grahambartley.heistcraft.gametest.audit.StructureAudit;
import com.grahambartley.heistcraft.gametest.audit.Template;
import com.grahambartley.heistcraft.gametest.audit.TemplateFiles;
import com.grahambartley.heistcraft.mixin.SinglePoolElementAccessor;
import com.grahambartley.heistcraft.vault.roll.InteriorPlan;
import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultSocket;
import com.grahambartley.heistcraft.vault.world.InteriorRebuild;
import com.grahambartley.heistcraft.vault.world.VaultAdoption;
import com.grahambartley.heistcraft.vault.world.VaultStepPlan;
import com.grahambartley.heistcraft.vault.world.VaultSteps;
import com.grahambartley.heistcraft.vault.world.VaultStructure;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.gen.chunk.placement.StructurePlacement;
import net.minecraft.world.gen.chunk.placement.StructurePlacementCalculator;
import net.minecraft.world.gen.structure.Structure;

public final class SiteCheckGameTest implements FabricGameTest {

  private static final String BATCH = "site-check";
  private static final int LOAD_CHECK_TICKS = 10;
  private static final int SITES_AT_ONCE = 3;
  private static final int WALKS_AT_ONCE = 2;
  private static final int TICK_LIMIT = 200_000;
  private static final int RING = 12;
  private static final int ABOVE = 12;
  private static final int LAST_RING = 24;
  private static final long NANOS_PER_MILLI = 1_000_000;
  private static final String HIDEOUT = "/hideout";
  private static final String SHOP = "/locksmith_shop";
  private static final List<String> VILLAGE_STYLES =
      List.of("plains", "desert", "savanna", "snowy", "taiga");

  private final GameCells cells = new GameCells();
  private final LayoutSites layouts = new LayoutSites(new ShapeBook());
  private final Map<Identifier, Template> templates = new HashMap<>();
  private final Map<String, AuditFault> faults = new TreeMap<>();
  private final List<Walk> walks = new ArrayList<>();
  private final List<String> audited = new ArrayList<>();
  private final List<String> socketedSites = new ArrayList<>();
  private static HeistCraftConfig original;
  private static ExecutorService walkers;
  private static Semaphore freeWalkers;

  private record Walk(String site, CompletableFuture<List<AuditFault>> faults) {}

  @BeforeBatch(batchId = BATCH)
  public void structuresOn(final ServerWorld world) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    original = service.get();
    service.update(
        original
            .withVaults(original.vaults().withVaultsEnabled(true))
            .withFence(original.fence().withFenceEnabled(true).withHideoutChance(100)));
    world.getServer().getSaveProperties().getGeneratorOptions().generateStructures = true;
    walkers = Executors.newFixedThreadPool(WALKS_AT_ONCE);
    freeWalkers = new Semaphore(WALKS_AT_ONCE);
  }

  @AfterBatch(batchId = BATCH)
  public void structuresBack(final ServerWorld world) {
    walkers.shutdownNow();
    world.getServer().getSaveProperties().getGeneratorOptions().generateStructures = false;
    ServerConfigHolder.service().orElseThrow().update(original);
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void everyStructureFitsItsGroundOnRealTerrain(final TestContext context) {
    final MinecraftServer server = context.getWorld().getServer();
    final List<Target> targets = new ArrayList<>();
    vaults(server, targets);
    villages(AuditWorld.SITE_OVERWORLD.of(server), targets);
    awaitLoaded(context, targets.size(), new ArrayDeque<>(targets), new ArrayList<>());
  }

  private void awaitLoaded(
      final TestContext context,
      final int expected,
      final Deque<Target> waiting,
      final List<Target> loading) {
    while (loading.size() < SITES_AT_ONCE && !waiting.isEmpty()) {
      final Target next = waiting.poll();
      next.forced(true);
      loading.add(next);
    }
    for (final Target target : List.copyOf(loading)) {
      if (target.loaded()) {
        target
            .whatDiffers()
            .ifPresent(
                difference ->
                    context.throwGameTestException(
                        target.name()
                            + " was not built as the search found it at "
                            + target.start().getPos()
                            + ": "
                            + difference));
        if (target.vault()) {
          target.chunks().forEach(chunk -> VaultAdoption.adopt(target.world(), chunk));
        }
        audit(
            target.world(),
            target.name(),
            target.box(),
            placed(target.world(), target.pieces()),
            target.pieces());
        if (target.vault()) {
          rolls(target);
        }
        target.forced(false);
        loading.remove(target);
        audited.add(target.name());
      }
    }
    if (!loading.isEmpty() || !waiting.isEmpty()) {
      context.waitAndRun(LOAD_CHECK_TICKS, () -> awaitLoaded(context, expected, waiting, loading));
      return;
    }
    context.assertTrue(
        audited.size() == expected,
        "Audited " + audited.size() + " of " + expected + " sites: " + audited);
    context.assertFalse(socketedSites.isEmpty(), "No audited site has rolled rooms");
    final List<String> unfinished = new ArrayList<>();
    for (final Walk walk : walks) {
      try {
        walk.faults().join().forEach(fault -> faults.putIfAbsent(fault.key(), fault));
      } catch (final CompletionException failure) {
        HeistCraft.LOGGER.error("Could not walk {}", walk.site(), failure.getCause());
        unfinished.add(walk.site());
      }
    }
    faults.values().forEach(fault -> HeistCraft.LOGGER.error("Site fault: {}", fault.line()));
    context.assertTrue(
        unfinished.isEmpty(), "Could not walk " + unfinished + ", see the log for the errors");
    context.assertTrue(faults.isEmpty(), faults.size() + " site faults, see the log");
    context.complete();
  }

  private record Target(
      String name,
      ServerWorld world,
      BlockBox box,
      List<StructurePiece> pieces,
      boolean vault,
      Structure structure,
      StructureStart start) {

    Optional<String> whatDiffers() {
      final StructureStart built =
          world.getChunk(start.getPos().x, start.getPos().z).getStructureStart(structure);
      if (built == null) {
        return Optional.of("no start was built there");
      }
      final StructureContext saving = StructureContext.from(world);
      final StructureStart reloaded =
          StructureStart.fromNbt(saving, built.toNbt(saving, start.getPos()), world.getSeed());
      if (reloaded == null) {
        return Optional.of("the built start did not load back from its save");
      }
      final BuiltPieces pieces = new BuiltPieces(element -> saved(world, element));
      return pieces
          .difference(start.getChildren(), built.getChildren())
          .or(
              () ->
                  pieces
                      .difference(start.getChildren(), reloaded.getChildren())
                      .map(difference -> "after a reload, " + difference));
    }

    List<ChunkPos> chunks() {
      final List<ChunkPos> chunks = new ArrayList<>();
      for (int x = (box.getMinX() - RING) >> 4; x <= (box.getMaxX() + RING) >> 4; x++) {
        for (int z = (box.getMinZ() - RING) >> 4; z <= (box.getMaxZ() + RING) >> 4; z++) {
          chunks.add(new ChunkPos(x, z));
        }
      }
      return chunks;
    }

    void forced(final boolean forced) {
      chunks().forEach(chunk -> world.setChunkForced(chunk.x, chunk.z, forced));
    }

    boolean loaded() {
      return chunks().stream().allMatch(chunk -> world.isChunkLoaded(chunk.x, chunk.z));
    }
  }

  private static NbtElement saved(final ServerWorld world, final StructurePoolElement element) {
    return StructurePoolElement.CODEC
        .encodeStart(RegistryOps.of(NbtOps.INSTANCE, world.getRegistryManager()), element)
        .getOrThrow();
  }

  private void vaults(final MinecraftServer server, final List<Target> targets) {
    final ServerWorld overworld = AuditWorld.SITE_OVERWORLD.of(server);
    final ServerWorld nether = AuditWorld.SITE_NETHER.of(server);
    overworld
        .getRegistryManager()
        .get(RegistryKeys.STRUCTURE)
        .streamEntries()
        .filter(entry -> entry.value() instanceof VaultStructure)
        .forEach(
            entry -> {
              final ServerWorld world = livesIn(entry.value(), nether) ? nether : overworld;
              final String name = entry.registryKey().getValue().getPath();
              final long began = System.nanoTime();
              final StructureStart start =
                  firstStart(world, entry, ignored -> true)
                      .orElseThrow(
                          () -> new IllegalStateException("No real " + name + " near the spawn"));
              final long searched = (System.nanoTime() - began) / NANOS_PER_MILLI;
              HeistCraft.LOGGER.info(
                  "Located {} at {} in {} ms", name, start.getBoundingBox(), searched);
              targets.add(
                  new Target(
                      name,
                      world,
                      start.getBoundingBox(),
                      start.getChildren(),
                      true,
                      entry.value(),
                      start));
            });
  }

  private static boolean livesIn(final Structure structure, final ServerWorld world) {
    return world.getChunkManager().getChunkGenerator().getBiomeSource().getBiomes().stream()
        .anyMatch(structure.getValidBiomes()::contains);
  }

  private void villages(final ServerWorld world, final List<Target> targets) {
    for (final String style : VILLAGE_STYLES) {
      final RegistryEntry.Reference<Structure> village =
          world
              .getRegistryManager()
              .get(RegistryKeys.STRUCTURE)
              .getEntry(Identifier.ofVanilla("village_" + style))
              .orElseThrow();
      targets.add(piecesOf(world, "hideout_" + style, village, HIDEOUT));
      targets.add(piecesOf(world, "locksmith_shop_" + style, village, SHOP));
    }
  }

  private Target piecesOf(
      final ServerWorld world,
      final String name,
      final RegistryEntry.Reference<Structure> village,
      final String kind) {
    final StructureStart start =
        firstStart(world, village, found -> !pieces(found, kind).isEmpty()).orElseThrow();
    final List<StructurePiece> pieces = pieces(start, kind);
    final BlockBox box =
        BlockBox.encompass(pieces.stream().map(StructurePiece::getBoundingBox).toList())
            .orElseThrow();
    return new Target(name, world, box, pieces, false, village.value(), start);
  }

  private static List<StructurePiece> pieces(final StructureStart start, final String kind) {
    return start.getChildren().stream()
        .filter(piece -> templateOf(piece).filter(id -> id.getPath().endsWith(kind)).isPresent())
        .toList();
  }

  private Optional<StructureStart> firstStart(
      final ServerWorld world,
      final RegistryEntry.Reference<Structure> structure,
      final Predicate<StructureStart> wanted) {
    final StructurePlacementCalculator calculator =
        world.getChunkManager().getStructurePlacementCalculator();
    final List<StructurePlacement> placements = calculator.getPlacements(structure);
    final RandomSpreadStructurePlacement spread =
        placements.stream()
            .filter(RandomSpreadStructurePlacement.class::isInstance)
            .map(RandomSpreadStructurePlacement.class::cast)
            .findFirst()
            .orElseThrow();
    final int spacing = spread.getSpacing();
    for (int ring = 0; ring <= LAST_RING; ring++) {
      for (int x = -ring; x <= ring; x++) {
        for (int z = -ring; z <= ring; z++) {
          if (Math.max(Math.abs(x), Math.abs(z)) != ring) {
            continue;
          }
          final ChunkPos chunk = spread.getStartChunk(world.getSeed(), x * spacing, z * spacing);
          if (!spread.shouldGenerate(calculator, chunk.x, chunk.z)) {
            continue;
          }
          final ServerChunkManager manager = world.getChunkManager();
          final ChunkGenerator generator = manager.getChunkGenerator();
          final StructureStart start =
              structure
                  .value()
                  .createStructureStart(
                      world.getRegistryManager(),
                      generator,
                      generator.getBiomeSource(),
                      manager.getNoiseConfig(),
                      world.getStructureTemplateManager(),
                      world.getSeed(),
                      chunk,
                      0,
                      world,
                      structure.value().getValidBiomes()::contains);
          if (start != null && start.hasChildren() && wanted.test(start)) {
            return Optional.of(start);
          }
        }
      }
    }
    return Optional.empty();
  }

  private void rolls(final Target target) {
    final ServerWorld world = target.world();
    final VaultSite site =
        VaultSites.of(world).byKey(target.start().getPos().toLong()).orElseThrow();
    if (site.sockets().isEmpty()) {
      return;
    }
    socketedSites.add(target.name());
    final InteriorPlan plan = InteriorRebuild.plan(world, site);
    final Set<Integer> places =
        IntStream.range(0, plan.sockets().size())
            .filter(index -> plan.sockets().get(index).holdsVaultRoom())
            .boxed()
            .collect(Collectors.toSet());
    final List<PlacedPiece> built = placed(world, target.pieces());
    final Set<Integer> walked = new HashSet<>();
    VaultSite run = site;
    for (int roll = 1; roll <= RolledLayouts.ROLLS_PER_VAULT && !walked.equals(places); roll++) {
      run = run.rearmed();
      final VaultSite rolled = run.withSockets(InteriorRebuild.rolledSockets(world, run));
      if (!walked.add(vaultPlace(rolled.sockets()))) {
        continue;
      }
      final Set<ChunkPos> chunks = new LinkedHashSet<>();
      rolled
          .sockets()
          .forEach(
              socket ->
                  SiteChunks.of(socket.box()).forEach(chunk -> chunks.add(new ChunkPos(chunk))));
      chunks.forEach(chunk -> InteriorRebuild.rebuildIn(world, rolled, chunk));
      audit(
          world,
          target.name() + "#roll" + roll,
          target.box(),
          withRooms(world, built, rolled.sockets()),
          target.pieces());
    }
    if (!walked.equals(places)) {
      final AuditFault fault =
          new AuditFault(
              AuditRule.ASSEMBLY,
              target.name(),
              site.entrance().getX(),
              site.entrance().getY(),
              site.entrance().getZ(),
              "no roll in "
                  + RolledLayouts.ROLLS_PER_VAULT
                  + " put the vault room in every place it can go: walked "
                  + walked
                  + " of "
                  + places);
      faults.put(fault.key(), fault);
    }
  }

  private static int vaultPlace(final List<VaultSocket> sockets) {
    for (int index = 0; index < sockets.size(); index++) {
      if (sockets.get(index).holdsVaultRoom()) {
        return index;
      }
    }
    throw new IllegalStateException("A roll left out the vault room: " + sockets);
  }

  private List<PlacedPiece> withRooms(
      final ServerWorld world, final List<PlacedPiece> built, final List<VaultSocket> sockets) {
    final List<PlacedPiece> placed = new ArrayList<>(built);
    for (final VaultSocket socket : sockets) {
      final BlockBox box = socket.box();
      int matched = 0;
      for (int index = 0; index < placed.size(); index++) {
        final PlacedPiece piece = placed.get(index);
        if (RolledLayouts.isRoom(piece.template())
            && piece.originX() == box.getMinX()
            && piece.originY() == box.getMinY()
            && piece.originZ() == box.getMinZ()) {
          placed.set(
              index,
              new PlacedPiece(
                  RolledLayouts.cleared(template(world, socket.template()), socket.cleared()),
                  piece.turns(),
                  piece.originX(),
                  piece.originY(),
                  piece.originZ()));
          matched++;
        }
      }
      if (matched != 1) {
        throw new IllegalStateException(
            "The room socket at " + box + " matched " + matched + " built rooms, not one");
      }
    }
    return placed;
  }

  private void audit(
      final ServerWorld world,
      final String name,
      final BlockBox box,
      final List<PlacedPiece> placed,
      final List<StructurePiece> pieces) {
    freeWalkers.acquireUninterruptibly();
    final CompletableFuture<List<AuditFault>> found;
    try {
      final AuditSite site = copied(world, name, box, placed, pieces);
      found = CompletableFuture.supplyAsync(() -> walked(site), walkers);
    } catch (final RuntimeException failure) {
      freeWalkers.release();
      throw failure;
    }
    walks.add(new Walk(name, found.whenComplete((faults, failure) -> freeWalkers.release())));
  }

  private AuditSite copied(
      final ServerWorld world,
      final String name,
      final BlockBox box,
      final List<PlacedPiece> placed,
      final List<StructurePiece> pieces) {
    final AuditGrid grid =
        new AuditGrid(
            box.getMinX() - RING,
            Math.max(world.getBottomY(), box.getMinY() - 2),
            box.getMinZ() - RING,
            box.getMaxX() + RING,
            Math.min(world.getTopY() - 1, box.getMaxY() + ABOVE),
            box.getMaxZ() + RING);
    final BlockPos.Mutable pos = new BlockPos.Mutable();
    for (int x = grid.minX(); x <= grid.maxX(); x++) {
      for (int z = grid.minZ(); z <= grid.maxZ(); z++) {
        for (int y = grid.minY(); y <= grid.maxY(); y++) {
          final BlockState state = world.getBlockState(pos.set(x, y, z));
          if (!state.isAir()) {
            grid.put(x, y, z, cells.of(state));
          }
        }
      }
    }
    final AuditSite site =
        layouts.inWorld(name, grid, placed, SiteRing.around(grid, roof(world)), cells);
    pieces.stream()
        .filter(VaultSteps.class::isInstance)
        .flatMap(piece -> ((VaultSteps) piece).steps().stream())
        .forEach(
            step -> {
              for (int y = step.ground() + 1;
                  y <= step.tread().getY() + VaultStepPlan.HEADROOM;
                  y++) {
                site.markBuilt(step.tread().getX(), y, step.tread().getZ());
              }
            });
    return site;
  }

  private static List<AuditFault> walked(final AuditSite site) {
    final long began = System.nanoTime();
    StructureAudit.walkRules(site);
    StructureAudit.shapeRules(site);
    HeistCraft.LOGGER.info(
        "Walked {} in {} ms", site.name(), (System.nanoTime() - began) / NANOS_PER_MILLI);
    return site.faults().stream()
        .map(
            fault ->
                new AuditFault(
                    fault.rule(),
                    fault.template(),
                    fault.x(),
                    fault.y(),
                    fault.z(),
                    fault.note() + " [" + site.name() + "]"))
        .toList();
  }

  private static OptionalInt roof(final ServerWorld world) {
    return world.getDimension().hasCeiling()
        ? OptionalInt.of(world.getLogicalHeight() - 1)
        : OptionalInt.empty();
  }

  private List<PlacedPiece> placed(final ServerWorld world, final List<StructurePiece> pieces) {
    final List<PlacedPiece> placed = new ArrayList<>();
    for (final StructurePiece piece : pieces) {
      templateOf(piece)
          .filter(id -> id.getNamespace().equals(HeistCraft.MOD_ID))
          .ifPresent(
              id -> {
                final BlockBox box = piece.getBoundingBox();
                placed.add(
                    new PlacedPiece(
                        template(world, id),
                        ((PoolStructurePiece) piece).getRotation().ordinal(),
                        box.getMinX(),
                        box.getMinY(),
                        box.getMinZ()));
              });
    }
    return placed;
  }

  private static Optional<Identifier> templateOf(final StructurePiece piece) {
    return piece instanceof PoolStructurePiece pool
            && pool.getPoolElement() instanceof SinglePoolElement single
        ? ((SinglePoolElementAccessor) single).heistCraft$location().left()
        : Optional.empty();
  }

  private Template template(final ServerWorld world, final Identifier id) {
    return templates.computeIfAbsent(
        id,
        key -> {
          final Identifier file =
              Identifier.of(key.getNamespace(), "structure/" + key.getPath() + ".nbt");
          try (InputStream in =
              world
                  .getServer()
                  .getResourceManager()
                  .getResource(file)
                  .orElseThrow()
                  .getInputStream()) {
            return TemplateFiles.parse(
                key.getPath(), NbtIo.readCompressed(in, NbtSizeTracker.ofUnlimitedBytes()));
          } catch (final IOException failure) {
            throw new IllegalStateException("Cannot read " + file, failure);
          }
        });
  }
}
