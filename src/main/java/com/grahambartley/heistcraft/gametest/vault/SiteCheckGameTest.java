package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.gametest.AuditWorld;
import com.grahambartley.heistcraft.gametest.audit.AuditFault;
import com.grahambartley.heistcraft.gametest.audit.AuditGrid;
import com.grahambartley.heistcraft.gametest.audit.AuditSite;
import com.grahambartley.heistcraft.gametest.audit.GameCells;
import com.grahambartley.heistcraft.gametest.audit.LayoutSites;
import com.grahambartley.heistcraft.gametest.audit.PlacedPiece;
import com.grahambartley.heistcraft.gametest.audit.ShapeBook;
import com.grahambartley.heistcraft.gametest.audit.SiteRing;
import com.grahambartley.heistcraft.gametest.audit.StructureAudit;
import com.grahambartley.heistcraft.gametest.audit.Template;
import com.grahambartley.heistcraft.gametest.audit.TemplateFiles;
import com.grahambartley.heistcraft.mixin.SinglePoolElementAccessor;
import com.grahambartley.heistcraft.vault.world.VaultAdoption;
import com.grahambartley.heistcraft.vault.world.VaultStructure;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.gen.chunk.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.gen.chunk.placement.StructurePlacement;
import net.minecraft.world.gen.structure.Structure;

public final class SiteCheckGameTest implements FabricGameTest {

  private static final int TICK_LIMIT = 200_000;
  private static final int RING = 12;
  private static final int ABOVE = 12;
  private static final int LAST_RING = 24;
  private static final String HIDEOUT = "/hideout";
  private static final String SHOP = "/locksmith_shop";
  private static final List<String> VILLAGE_STYLES =
      List.of("plains", "desert", "savanna", "snowy", "taiga");

  private final GameCells cells = new GameCells();
  private final LayoutSites layouts = new LayoutSites(new ShapeBook());
  private final Map<Identifier, Template> templates = new HashMap<>();
  private final Map<String, AuditFault> faults = new TreeMap<>();

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = "site-check", tickLimit = TICK_LIMIT)
  public void everyStructureFitsItsGroundOnRealTerrain(final TestContext context) {
    final MinecraftServer server = context.getWorld().getServer();
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    final boolean structures = server.getSaveProperties().getGeneratorOptions().generateStructures;
    service.update(
        original
            .withVaults(original.vaults().withVaultsEnabled(true))
            .withFence(original.fence().withFenceEnabled(true).withHideoutChance(100)));
    server.getSaveProperties().getGeneratorOptions().generateStructures = true;
    try {
      vaults(server);
      villages(AuditWorld.OVERWORLD.of(server));
    } finally {
      server.getSaveProperties().getGeneratorOptions().generateStructures = structures;
      service.update(original);
    }
    faults.values().forEach(fault -> HeistCraft.LOGGER.error("Site fault: {}", fault.line()));
    context.assertTrue(faults.isEmpty(), faults.size() + " site faults, see the log");
    context.complete();
  }

  private void vaults(final MinecraftServer server) {
    final ServerWorld overworld = AuditWorld.OVERWORLD.of(server);
    final ServerWorld nether = AuditWorld.NETHER.of(server);
    overworld
        .getRegistryManager()
        .get(RegistryKeys.STRUCTURE)
        .streamEntries()
        .filter(entry -> entry.value() instanceof VaultStructure)
        .forEach(entry -> vault(livesIn(entry.value(), nether) ? nether : overworld, entry));
  }

  private static boolean livesIn(final Structure structure, final ServerWorld world) {
    return world.getChunkManager().getChunkGenerator().getBiomeSource().getBiomes().stream()
        .anyMatch(structure.getValidBiomes()::contains);
  }

  private void vault(final ServerWorld world, final RegistryEntry.Reference<Structure> entry) {
    final String name = entry.registryKey().getValue().getPath();
    final long began = System.currentTimeMillis();
    final StructureStart start =
        firstStart(world, entry, ignored -> true)
            .orElseThrow(() -> new IllegalStateException("No real " + name + " near the spawn"));
    generate(world, start.getBoundingBox());
    forEachChunk(start.getBoundingBox(), chunk -> VaultAdoption.adopt(world, chunk));
    audit(world, name, start.getBoundingBox(), start.getChildren());
    HeistCraft.LOGGER.info(
        "Site check: {} at {} took {} ms",
        name,
        start.getPos(),
        System.currentTimeMillis() - began);
  }

  private void villages(final ServerWorld world) {
    for (final String style : VILLAGE_STYLES) {
      final RegistryEntry.Reference<Structure> village =
          world
              .getRegistryManager()
              .get(RegistryKeys.STRUCTURE)
              .getEntry(Identifier.ofVanilla("village_" + style))
              .orElseThrow();
      final StructureStart withHideout =
          firstStart(world, village, start -> !pieces(start, HIDEOUT).isEmpty()).orElseThrow();
      piecesOf(world, "hideout_" + style, withHideout, HIDEOUT);
      final StructureStart withShop =
          firstStart(world, village, start -> !pieces(start, SHOP).isEmpty()).orElseThrow();
      piecesOf(world, "locksmith_shop_" + style, withShop, SHOP);
    }
  }

  private void piecesOf(
      final ServerWorld world, final String name, final StructureStart start, final String kind) {
    final List<StructurePiece> pieces = pieces(start, kind);
    final BlockBox box =
        BlockBox.encompass(pieces.stream().map(StructurePiece::getBoundingBox).toList())
            .orElseThrow();
    generate(world, box);
    audit(world, name, box, pieces);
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
    final List<StructurePlacement> placements =
        world.getChunkManager().getStructurePlacementCalculator().getPlacements(structure);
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
          final StructureStart start =
              world
                  .getChunk(chunk.x, chunk.z, ChunkStatus.STRUCTURE_STARTS)
                  .getStructureStart(structure.value());
          if (start != null && start.hasChildren() && wanted.test(start)) {
            return Optional.of(start);
          }
        }
      }
    }
    return Optional.empty();
  }

  private static void generate(final ServerWorld world, final BlockBox box) {
    forEachChunk(box, chunk -> world.getChunk(chunk.x, chunk.z));
  }

  private static void forEachChunk(final BlockBox box, final Consumer<ChunkPos> visit) {
    for (int x = (box.getMinX() - RING) >> 4; x <= (box.getMaxX() + RING) >> 4; x++) {
      for (int z = (box.getMinZ() - RING) >> 4; z <= (box.getMaxZ() + RING) >> 4; z++) {
        visit.accept(new ChunkPos(x, z));
      }
    }
  }

  private void audit(
      final ServerWorld world,
      final String name,
      final BlockBox box,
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
        layouts.inWorld(
            name, grid, placed(world, pieces), SiteRing.around(grid, roof(world)), cells);
    StructureAudit.walkRules(site);
    StructureAudit.shapeRules(site);
    site.faults()
        .forEach(
            fault ->
                faults.putIfAbsent(
                    fault.key(),
                    new AuditFault(
                        fault.rule(),
                        fault.template(),
                        fault.x(),
                        fault.y(),
                        fault.z(),
                        fault.note() + " [" + name + "]")));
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
