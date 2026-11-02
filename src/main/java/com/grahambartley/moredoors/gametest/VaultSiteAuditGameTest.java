package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.ServerConfigService;
import com.grahambartley.moredoors.gametest.VaultSiteSearch.Found;
import com.grahambartley.moredoors.gametest.audit.AuditFault;
import com.grahambartley.moredoors.gametest.audit.AuditRule;
import com.grahambartley.moredoors.gametest.audit.AuditSite;
import com.grahambartley.moredoors.gametest.audit.Body;
import com.grahambartley.moredoors.gametest.audit.GroundRule;
import com.grahambartley.moredoors.gametest.audit.KnownFaults;
import com.grahambartley.moredoors.gametest.audit.SiteCase;
import com.grahambartley.moredoors.gametest.audit.SiteChoice;
import com.grahambartley.moredoors.gametest.audit.SiteScenes;
import com.grahambartley.moredoors.gametest.audit.Stride;
import com.grahambartley.moredoors.gametest.audit.StructureAudit;
import com.grahambartley.moredoors.gametest.audit.Walker;
import com.grahambartley.moredoors.vault.VaultType;
import com.grahambartley.moredoors.vault.failsafe.VaultFailsafe;
import com.grahambartley.moredoors.vault.failsafe.VaultFailsafes;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.site.VaultSite;
import com.grahambartley.moredoors.vault.site.VaultSites;
import com.grahambartley.moredoors.vault.world.VaultAdoption;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

public final class VaultSiteAuditGameTest implements FabricGameTest {

  private static final String BATCH = "vault-site-audit";
  private static final int TICK_LIMIT = 200_000;
  private static final int FAILSAFE_STEPS = 80;
  private static final int FLUID_TICKS = 100;
  private static final String KNOWN = "/structure_audit/known_site_faults.txt";
  private static final Path REPORT = Path.of("site-faults.txt");
  private static final Path COVERAGE = Path.of("site-coverage.txt");
  private static final Map<String, String> START_POOLS =
      Map.ofEntries(
          Map.entry("waystation_plains", "vault/waystation/plains/cabin"),
          Map.entry("waystation_taiga", "vault/waystation/taiga/cabin"),
          Map.entry("waystation_meadow", "vault/waystation/meadow/cabin"),
          Map.entry("customs_house_temperate", "vault/customs_house/temperate/hall"),
          Map.entry("customs_house_cold", "vault/customs_house/cold/hall"),
          Map.entry("mint", "vault/mint/head"),
          Map.entry("bank_plains", "vault/bank/plains/hall"),
          Map.entry("bank_desert", "vault/bank/desert/hall"),
          Map.entry("bank_savanna", "vault/bank/savanna/hall"),
          Map.entry("deep_reserve", "vault/deep_reserve/head"),
          Map.entry("black_treasury", "vault/black_treasury/gatehouse"));
  private static final Map<VaultType, List<String>> STRUCTURES =
      Map.of(
          VaultType.WAYSTATION,
              List.of("waystation_plains", "waystation_taiga", "waystation_meadow"),
          VaultType.CUSTOMS_HOUSE, List.of("customs_house_temperate", "customs_house_cold"),
          VaultType.MINT, List.of("mint"),
          VaultType.BANK, List.of("bank_plains", "bank_desert", "bank_savanna"),
          VaultType.DEEP_RESERVE, List.of("deep_reserve"),
          VaultType.BLACK_TREASURY, List.of("black_treasury"));

  private static MoreDoorsConfig original;

  @BeforeBatch(batchId = BATCH)
  public void vaultsOn(final ServerWorld world) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    original = service.get();
    service.update(original.withVaults(original.vaults().withVaultsEnabled(true)));
    AuditOverworld.generateStructures(world.getServer(), true);
  }

  @AfterBatch(batchId = BATCH)
  public void vaultsBack(final ServerWorld world) {
    ServerConfigHolder.service().orElseThrow().update(original);
    AuditOverworld.generateStructures(world.getServer(), false);
  }

  private static final class Run {
    private final Deque<Found> queue = new ArrayDeque<>();
    private final List<Found> spares = new ArrayList<>();
    private final Map<String, AuditFault> faults = new TreeMap<>();
    private final Set<VaultType> failsafesRun = EnumSet.noneOf(VaultType.class);
    private final VaultSiteReader reader = new VaultSiteReader();
    private final Set<SiteCase> built = new LinkedHashSet<>();
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void everyRealSiteHoldsUp(final TestContext context) {
    final MinecraftServer server = context.getWorld().getServer();
    final ServerWorld overworld = AuditOverworld.of(server);
    final ServerWorld nether = server.getWorld(World.NETHER);
    final Run run = new Run();
    final Map<SiteCase, Found> found = new LinkedHashMap<>();
    STRUCTURES.forEach(
        (type, names) ->
            found.putAll(
                VaultSiteSearch.search(
                    type == VaultType.BLACK_TREASURY ? nether : overworld,
                    type.id(),
                    names,
                    startTemplates(names))));
    MoreDoors.LOGGER.info("Site audit found {} kinds of real site", found.size());
    run.queue.addAll(SiteChoice.everyShapeAndGround(found));
    run.spares.addAll(found.values());
    run.spares.removeAll(run.queue);
    MoreDoors.LOGGER.info("Site audit will build {} of them", run.queue.size());
    context.waitAndRun(1, () -> nextSite(context, run));
  }

  private static List<String> startTemplates(final List<String> names) {
    final List<String> templates = new ArrayList<>();
    for (final String name : names) {
      templates.add(name + " " + START_POOLS.get(name) + "_a");
      templates.add(name + " " + START_POOLS.get(name) + "_b");
    }
    return templates;
  }

  private static void uncovered(final Run run, final String shape, final String note) {
    final AuditFault fault =
        new AuditFault(AuditRule.SITE_COVERAGE, shape.replace(' ', '/'), 0, 0, 0, note);
    run.faults.putIfAbsent(fault.key(), fault);
  }

  private static List<String> shapesStillMissing(final Run run) {
    return STRUCTURES.values().stream()
        .flatMap(names -> SiteChoice.missingShapes(startTemplates(names), run.built).stream())
        .toList();
  }

  private static void takeSpares(final Run run) {
    final List<String> missing = shapesStillMissing(run);
    run.spares.stream()
        .filter(spare -> missing.contains(spare.site().shape()))
        .forEach(run.queue::add);
    run.spares.clear();
  }

  private static void nextSite(final TestContext context, final Run run) {
    if (run.queue.isEmpty()) {
      takeSpares(run);
    }
    if (run.queue.isEmpty()) {
      finish(context, run);
      return;
    }
    final Found next = run.queue.poll();
    final long began = System.currentTimeMillis();
    final ServerWorld world = next.world();
    final StructureStart start = generated(world, next);
    if (start == null) {
      MoreDoors.LOGGER.info("Site audit: {} grew as another structure", next.site().name());
      context.waitAndRun(1, () -> nextSite(context, run));
      return;
    }
    final BlockBox box = start.getBoundingBox();
    final long key = start.getPos().toLong();
    forEachChunk(box, chunk -> VaultAdoption.adopt(world, chunk));
    final VaultSite site = VaultSites.of(world).byKey(key).orElse(null);
    run.built.add(next.site());
    final AuditSite audit = run.reader.read(world, next.site().name(), site, start);
    StructureAudit.walkRules(audit);
    StructureAudit.shapeRules(audit);
    GroundRule.check(audit);
    VaultMobPaths.check(world, site, audit);
    collect(run, audit);
    MoreDoors.LOGGER.info(
        "Site audit: {} at {} took {} ms, {} left",
        next.site().name(),
        next.chunk(),
        System.currentTimeMillis() - began,
        run.queue.size());
    if (run.failsafesRun.add(site.type())) {
      runFailsafe(context, run, world, next, start, key);
    } else {
      context.waitAndRun(1, () -> nextSite(context, run));
    }
  }

  private static StructureStart generated(final ServerWorld world, final Found found) {
    final StructureStart first =
        world.getChunk(found.chunk().x, found.chunk().z).getStructureStart(found.structure());
    if (first == null || !first.hasChildren()) {
      return null;
    }
    forEachChunk(first.getBoundingBox(), chunk -> world.getChunk(chunk.x, chunk.z));
    return first;
  }

  private static void forEachChunk(final BlockBox box, final Consumer<ChunkPos> visit) {
    for (int x = (box.getMinX() - VaultSiteReader.RING) >> 4;
        x <= (box.getMaxX() + VaultSiteReader.RING) >> 4;
        x++) {
      for (int z = (box.getMinZ() - VaultSiteReader.RING) >> 4;
          z <= (box.getMaxZ() + VaultSiteReader.RING) >> 4;
          z++) {
        visit.accept(new ChunkPos(x, z));
      }
    }
  }

  private static void collect(final Run run, final AuditSite audit) {
    audit
        .faults()
        .forEach(
            fault ->
                run.faults.putIfAbsent(
                    fault.key(),
                    new AuditFault(
                        fault.rule(),
                        fault.template(),
                        fault.x(),
                        fault.y(),
                        fault.z(),
                        fault.note() + " [" + audit.name() + "]")));
  }

  private static void runFailsafe(
      final TestContext context,
      final Run run,
      final ServerWorld world,
      final Found found,
      final StructureStart start,
      final long key) {
    final BlockBox box = start.getBoundingBox();
    forEachChunk(box, chunk -> world.setChunkForced(chunk.x, chunk.z, true));
    final VaultSites sites = VaultSites.of(world);
    final long at = world.getTime();
    sites.updateRun(key, state -> state.withFailsafe(at, 0, 0L));
    final VaultSite site = sites.byKey(key).orElseThrow();
    final VaultFailsafe failsafe = VaultFailsafes.of(site.type());
    for (int step = 0; step < FAILSAFE_STEPS; step++) {
      failsafe.run(world, sites.byKey(key).orElseThrow(), step * 20L);
    }
    context.waitAndRun(
        FLUID_TICKS,
        () -> {
          final AuditSite after =
              run.reader.read(world, found.site().name(), sites.byKey(key).orElseThrow(), start);
          wayOutAfterFailsafe(after);
          collect(run, after);
          forEachChunk(box, chunk -> world.setChunkForced(chunk.x, chunk.z, false));
          context.waitAndRun(1, () -> nextSite(context, run));
        });
  }

  private static void wayOutAfterFailsafe(final AuditSite site) {
    final Walker walker = new Walker(SiteScenes.alarm(site), Body.PLAYER, Stride.WALK);
    final List<int[]> outside = new ArrayList<>(site.waysIn().getFirst());
    site.fixtures(VaultFixture.SEALED_DOOR)
        .forEach(
            door -> {
              final int[] at = {door.x(), door.y(), door.z()};
              if (!walker.reachesAny(at, outside)) {
                site.report(
                    AuditRule.SITE_FAILSAFE_WAY_OUT,
                    door.x(),
                    door.y(),
                    door.z(),
                    "with the failsafe running no walk leads from this door to outside");
              }
            });
  }

  private static List<String> knownLines() {
    try (InputStream in = VaultSiteAuditGameTest.class.getResourceAsStream(KNOWN);
        BufferedReader reader =
            new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
      return reader.lines().toList();
    } catch (final IOException failure) {
      throw new IllegalStateException("Cannot read " + KNOWN, failure);
    }
  }

  private static void finish(final TestContext context, final Run run) {
    shapesStillMissing(run)
        .forEach(shape -> uncovered(run, shape, "no real site of this shape was built"));
    final List<AuditFault> faults = new ArrayList<>(run.faults.values());
    try {
      Files.write(REPORT, faults.stream().map(AuditFault::line).toList());
      Files.write(COVERAGE, run.built.stream().map(SiteCase::name).toList());
    } catch (final IOException failure) {
      throw new IllegalStateException("Cannot write " + REPORT, failure);
    }
    final KnownFaults.Verdict verdict = KnownFaults.compare(faults, KnownFaults.keys(knownLines()));
    MoreDoors.LOGGER.info("Site audit verdict:\n{}", verdict.report());
    context.assertTrue(
        verdict.fresh().isEmpty(),
        verdict.fresh().size()
            + " new faults and "
            + verdict.fixed().size()
            + " stale known lines, see "
            + REPORT);
    context.complete();
  }
}
