package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.gametest.AuditWorld;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.kit.SurveyJobs;
import com.grahambartley.heistcraft.vault.kit.SurveyTarget;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.world.VaultOpening;
import com.grahambartley.heistcraft.vault.world.VaultPlacement;
import com.grahambartley.heistcraft.vault.world.VaultReach;
import com.grahambartley.heistcraft.vault.world.VaultStructure;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapDecorationTypes;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.ChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.world.gen.structure.Structure;

public final class VaultGenerationGameTest implements FabricGameTest {

  private static final String BATCH = "vault-generation";
  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int FAST = 40;
  private static final int LONG = 4800;
  private static final int UNTIL_THE_SURVEY_ENDS = 200_000;
  private static final long[] SEEDS = {1L, 22L, 333L, 4444L, 55555L, 666666L, 7777777L, 88888888L};
  private static final Map<RegistryKey<VaultType>, String> ONE_OF_EACH =
      Map.of(
          VaultTypes.WAYSTATION, "waystation_plains",
          VaultTypes.CUSTOMS_HOUSE, "customs_house_temperate",
          VaultTypes.MINT, "mint",
          VaultTypes.BANK, "bank_plains",
          VaultTypes.DEEP_RESERVE, "deep_reserve");
  private static final int GRID = 12;
  private static final int TREASURY_GRID = 24;
  private static final int MEASURED_SEEDS = 16;
  private static final double DOUBLE_SPREAD_AT_LEAST = 1.6;
  private static final int SURVEY_Y = 64;
  private static final int REAL_GRID = 5;
  private static final int LAYOUT_SEEDS = 60;
  private static final Map<String, String> LARGEST_POOLS =
      Map.of(
          "bank_plains", "vault/bank/plains/hall",
          "bank_desert", "vault/bank/desert/hall",
          "bank_savanna", "vault/bank/savanna/hall",
          "black_treasury", "vault/black_treasury/gatehouse",
          "customs_house_temperate", "vault/customs_house/temperate/hall",
          "customs_house_cold", "vault/customs_house/cold/hall",
          "deep_reserve", "vault/deep_reserve/head",
          "mint", "vault/mint/head",
          "waystation_plains", "vault/waystation/plains/cabin");
  private static final int SPOT_GRID = 20;
  private static final int DROP_SECTIONS = 56;
  private static final int BOXES = 6;

  private static void withVaults(final UnaryOperator<VaultConfig> change, final Runnable body) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    try {
      service.update(original.withVaults(change.apply(original.vaults())));
      body.run();
    } finally {
      service.update(original);
    }
  }

  private record RealSpot(RealOverworld overworld, long seed, ChunkPos chunk) {}

  private static StructureStart realStart(
      final ServerWorld world, final VaultStructure structure, final RealSpot spot) {
    return structure.createStructureStart(
        world.getRegistryManager(),
        spot.overworld().generator(),
        spot.overworld().biomes(),
        spot.overworld().noise(),
        world.getStructureTemplateManager(),
        spot.seed(),
        spot.chunk(),
        0,
        world,
        structure.getValidBiomes()::contains);
  }

  private static RealSpot firstRealSpot(
      final ServerWorld world, final String set, final VaultStructure structure) {
    final VaultPlacement placement = placement(world, set);
    final int size = placement.getSpacing();
    for (final long seed : SEEDS) {
      final RealOverworld overworld = realOverworld(world, seed);
      for (int x = -SPOT_GRID; x < SPOT_GRID; x++) {
        for (int z = -SPOT_GRID; z < SPOT_GRID; z++) {
          final RealSpot spot =
              new RealSpot(overworld, seed, placement.getStartChunk(seed, x * size, z * size));
          if (realStart(world, structure, spot).hasChildren()) {
            return spot;
          }
        }
      }
    }
    throw new IllegalStateException("No real start for " + set);
  }

  private static Map<RegistryKey<VaultType>, RealSpot> realSpots(final ServerWorld world) {
    final Map<RegistryKey<VaultType>, RealSpot> spots = new HashMap<>();
    withVaults(
        config -> config.withVaultsEnabled(true),
        () ->
            ONE_OF_EACH.forEach(
                (type, name) ->
                    spots.put(
                        type,
                        firstRealSpot(
                            world,
                            VaultTypes.name(type),
                            (VaultStructure) VaultStructureRig.structure(world, name)))));
    return spots;
  }

  private static boolean generatesAt(
      final ServerWorld world, final String name, final RealSpot spot) {
    return realStart(world, (VaultStructure) VaultStructureRig.structure(world, name), spot)
        .hasChildren();
  }

  private static StructureStart startAt(
      final ServerWorld world, final Structure structure, final ChunkPos chunk, final long seed) {
    final ServerChunkManager manager = world.getChunkManager();
    return structure.createStructureStart(
        world.getRegistryManager(),
        manager.getChunkGenerator(),
        manager.getChunkGenerator().getBiomeSource(),
        manager.getNoiseConfig(),
        world.getStructureTemplateManager(),
        seed,
        chunk,
        0,
        world,
        structure.getValidBiomes()::contains);
  }

  private static ServerWorld nether(final TestContext context) {
    return context.getWorld().getServer().getWorld(World.NETHER);
  }

  private static VaultPlacement placement(final ServerWorld world, final String set) {
    return (VaultPlacement)
        world
            .getRegistryManager()
            .get(RegistryKeys.STRUCTURE_SET)
            .get(Identifier.of(HeistCraft.MOD_ID, set))
            .placement();
  }

  private static double meanGap(final VaultPlacement placement, final long seed) {
    final int size = placement.getSpacing();
    final List<ChunkPos> starts = new ArrayList<>();
    for (int x = -GRID; x < GRID; x++) {
      for (int z = -GRID; z < GRID; z++) {
        starts.add(placement.getStartChunk(seed, x * size, z * size));
      }
    }
    double total = 0.0;
    for (final ChunkPos start : starts) {
      double nearest = Double.MAX_VALUE;
      for (final ChunkPos other : starts) {
        if (!other.equals(start)) {
          nearest = Math.min(nearest, Math.hypot(other.x - start.x, other.z - start.z));
        }
      }
      total += nearest;
    }
    return total / starts.size();
  }

  private static double meanGapOverSeeds(final VaultPlacement placement) {
    double total = 0.0;
    for (int seed = 1; seed <= MEASURED_SEEDS; seed++) {
      total += meanGap(placement, seed);
    }
    return total / MEASURED_SEEDS;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void withVaultsOffNoneGenerateAcrossSeeds(TestContext context) {
    final ServerWorld world = context.getWorld();
    final Map<RegistryKey<VaultType>, RealSpot> spots = realSpots(world);
    withVaults(
        config -> config.withVaultsEnabled(false),
        () ->
            ONE_OF_EACH.forEach(
                (type, name) ->
                    context.assertTrue(
                        !generatesAt(world, name, spots.get(type)),
                        name + " generated with vaults off")));
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void eachToggleWorksAlone(TestContext context) {
    final ServerWorld world = context.getWorld();
    final Map<RegistryKey<VaultType>, RealSpot> spots = realSpots(world);
    final VaultConfig allOff =
        ServerConfigHolder.current()
            .vaults()
            .withVaultsEnabled(true)
            .withWaystationEnabled(false)
            .withCustomsHouseEnabled(false)
            .withMintEnabled(false)
            .withBankEnabled(false)
            .withDeepReserveEnabled(false)
            .withBlackTreasuryEnabled(false);
    final Map<RegistryKey<VaultType>, UnaryOperator<VaultConfig>> toggles =
        Map.of(
            VaultTypes.WAYSTATION, config -> config.withWaystationEnabled(true),
            VaultTypes.CUSTOMS_HOUSE, config -> config.withCustomsHouseEnabled(true),
            VaultTypes.MINT, config -> config.withMintEnabled(true),
            VaultTypes.BANK, config -> config.withBankEnabled(true),
            VaultTypes.DEEP_RESERVE, config -> config.withDeepReserveEnabled(true));
    toggles.forEach(
        (type, toggle) ->
            withVaults(
                config -> toggle.apply(allOff),
                () ->
                    ONE_OF_EACH.forEach(
                        (other, name) ->
                            context.assertTrue(
                                generatesAt(world, name, spots.get(other)) == (other == type),
                                name + " is wrong with only " + type + " on"))));
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void rarityChangesTheMeasuredSpreadAndTheSeedFixesIt(TestContext context) {
    final ServerWorld world = context.getWorld();
    final VaultPlacement placement = placement(world, "waystation");
    final double[] gaps = new double[3];
    withVaults(config -> config.withVaultRarity(100), () -> gaps[0] = meanGapOverSeeds(placement));
    withVaults(config -> config.withVaultRarity(200), () -> gaps[1] = meanGapOverSeeds(placement));
    withVaults(
        config -> config.withVaultRarity(100).withWaystationRarity(200),
        () -> gaps[2] = meanGapOverSeeds(placement));
    context.assertTrue(
        gaps[1] >= gaps[0] * DOUBLE_SPREAD_AT_LEAST,
        "Double rarity should spread them: " + gaps[0] + " to " + gaps[1]);
    context.assertTrue(
        gaps[2] >= gaps[0] * DOUBLE_SPREAD_AT_LEAST,
        "A structure's own rarity should stack: " + gaps[0] + " to " + gaps[2]);
    withVaults(
        config -> config,
        () ->
            context.assertTrue(
                placement
                        .getStartChunk(SEEDS[1], 0, 0)
                        .equals(placement.getStartChunk(SEEDS[1], 0, 0))
                    && meanGap(placement, SEEDS[1]) == meanGap(placement, SEEDS[1]),
                "One seed should give one layout"));
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LONG)
  public void aTreasuryStandsOnLavaAndNeedsABankOrReserve(TestContext context) {
    final ServerWorld nether = nether(context);
    final Structure treasury = VaultStructureRig.structure(nether, "black_treasury");
    final VaultPlacement placement = placement(nether, "black_treasury");
    withVaults(
        config -> config.withVaultsEnabled(true),
        () -> {
          final ChunkPos target = worldFootedTreasury(nether, treasury, placement, SEEDS[0]);
          final StructureStart start = startAt(nether, treasury, target, SEEDS[0]);
          context.assertTrue(start.hasChildren(), "Its footing should hold");
          withVaults(
              config -> config.withBankEnabled(false).withDeepReserveEnabled(false),
              () ->
                  context.assertTrue(
                      !startAt(nether, treasury, target, SEEDS[0]).hasChildren(),
                      "A Treasury needs a Bank or a Reserve to earn its key from"));
          withVaults(
              config -> config.withBankEnabled(false),
              () ->
                  context.assertTrue(
                      startAt(nether, treasury, target, SEEDS[0]).hasChildren(),
                      "A Reserve alone is enough"));
        });
    context.complete();
  }

  @GameTest(
      templateName = TEMPLATE,
      batchId = "vault-generation-survey",
      tickLimit = UNTIL_THE_SURVEY_ENDS)
  public void aSurveyMapFindsARealTreasuryStartThroughTheGrid(TestContext context) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    service.update(original.withVaults(original.vaults().withVaultsEnabled(true)));
    final ServerWorld nether = nether(context);
    final Structure treasury = VaultStructureRig.structure(nether, "black_treasury");
    final long worldSeed =
        nether.getChunkManager().getStructurePlacementCalculator().getStructureSeed();
    final VaultPlacement placement = placement(nether, "black_treasury");
    final ChunkPos target = worldFootedTreasury(nether, treasury, placement, worldSeed);

    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, BlockPos.ORIGIN.up())
            .player();
    final BlockPos beside = target.getCenterAtY(SURVEY_Y);
    player.teleport(nether, beside.getX(), beside.getY(), beside.getZ(), Set.of(), 0.0f, 0.0f);
    final ItemStack map = new ItemStack(VaultKit.surveyMap());
    map.set(VaultKit.surveyTarget(), SurveyTarget.of(VaultTypes.BLACK_TREASURY));
    player.setStackInHand(Hand.MAIN_HAND, map);
    player.getMainHandStack().use(nether, player, Hand.MAIN_HAND);

    context.runAtEveryTick(
        () -> {
          if (!SurveyJobs.isReading(player)) {
            final ItemStack chart =
                player.getInventory().main.stream()
                    .filter(stack -> stack.isOf(Items.FILLED_MAP))
                    .findFirst()
                    .orElse(ItemStack.EMPTY);
            final var marks = chart.get(DataComponentTypes.MAP_DECORATIONS);
            context.assertTrue(
                marks != null
                    && marks.decorations().values().stream()
                        .anyMatch(
                            mark ->
                                mark.type().equals(MapDecorationTypes.RED_X)
                                    && mark.x() == beside.getX()
                                    && mark.z() == beside.getZ()),
                "The survey chart should mark the Treasury start");
            service.update(original);
            ConnectedTestPlayer.finish(context, player);
          }
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-generation-treasury", tickLimit = LONG)
  public void aTreasuryPlacedOverTheRealNetherIsAdoptedChunkByChunk(TestContext context) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    service.update(original.withVaults(original.vaults().withVaultsEnabled(true)));
    final ServerWorld nether = nether(context);
    final Structure treasury = VaultStructureRig.structure(nether, "black_treasury");
    final long worldSeed =
        nether.getChunkManager().getStructurePlacementCalculator().getStructureSeed();
    final ChunkPos target =
        worldFootedTreasury(nether, treasury, placement(nether, "black_treasury"), worldSeed, 1);
    final VaultStructureRig rig =
        VaultStructureRig.around(nether, treasury, startAt(nether, treasury, target, worldSeed));
    rig.adoptOneChunk();
    context.runAtEveryTick(
        () -> {
          final VaultSite site = rig.site();
          if (site.fixtures(VaultFixture.BOSS_POST).size() == 1
              && site.fixtures(VaultFixture.DROP_FLOOR).size() == DROP_SECTIONS
              && site.fixtures(VaultFixture.SEALED_DOOR).size() == 1
              && site.fixtures(VaultFixture.BARRACKS).size() == 2
              && site.fixtures(VaultFixture.DEPOSIT_BOX).size() == BOXES) {
            context.assertTrue(site.wards().size() == 1, "One ward");
            service.update(original);
            rig.remove();
            context.complete();
          }
        });
  }

  private record RealOverworld(ChunkGenerator generator, BiomeSource biomes, NoiseConfig noise) {}

  private static RealOverworld realOverworld(final ServerWorld world, final long seed) {
    final DynamicRegistryManager registries = world.getRegistryManager();
    final RegistryEntry<ChunkGeneratorSettings> settings =
        AuditWorld.OVERWORLD.settings(registries);
    final BiomeSource biomes = AuditWorld.OVERWORLD.biomes(registries);
    return new RealOverworld(
        new NoiseChunkGenerator(biomes, settings),
        biomes,
        NoiseConfig.create(
            settings.value(), registries.getWrapperOrThrow(RegistryKeys.NOISE_PARAMETERS), seed));
  }

  private static int realStarts(
      final TestContext context, final String set, final List<String> names, final String piece) {
    final ServerWorld world = context.getWorld();
    final VaultPlacement placement = placement(world, set);
    final int size = placement.getSpacing();
    int starts = 0;
    for (final long seed : SEEDS) {
      final RealOverworld overworld = realOverworld(world, seed);
      for (int x = -REAL_GRID; x < REAL_GRID; x++) {
        for (int z = -REAL_GRID; z < REAL_GRID; z++) {
          final ChunkPos chunk = placement.getStartChunk(seed, x * size, z * size);
          for (final String name : names) {
            final VaultStructure structure =
                (VaultStructure) VaultStructureRig.structure(world, name);
            final StructureStart start =
                realStart(world, structure, new RealSpot(overworld, seed, chunk));
            if (start.hasChildren()) {
              starts++;
              context.assertTrue(
                  start.getChildren().stream().anyMatch(child -> child.toString().contains(piece)),
                  name + " start has no " + piece);
              for (final VaultOpening opening : structure.openings()) {
                context.assertTrue(
                    opening.isOpenAmong(
                        start.getChildren(), overworld.generator(), world, overworld.noise()),
                    name + " is blocked at " + opening.piece() + " in " + chunk + " seed " + seed);
              }
            }
          }
        }
      }
    }
    return starts;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void everyCustomsPierStandsInWaterAcrossSeeds(TestContext context) {
    final int[] starts = new int[1];
    withVaults(
        config -> config.withVaultsEnabled(true),
        () ->
            starts[0] =
                realStarts(
                    context,
                    "customs_house",
                    List.of("customs_house_temperate", "customs_house_cold"),
                    "/pier_"));
    context.assertTrue(starts[0] > 0, "No Customs House generated across the seeds");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void everyMintAditReachesOpenAirAcrossSeeds(TestContext context) {
    final int[] starts = new int[1];
    withVaults(
        config -> config.withVaultsEnabled(true),
        () -> starts[0] = realStarts(context, "mint", List.of("mint"), "/mouth_"));
    context.assertTrue(starts[0] > 0, "No Mint generated across the seeds");
    context.complete();
  }

  private static ChunkPos worldFootedTreasury(
      final ServerWorld nether,
      final Structure treasury,
      final VaultPlacement placement,
      final long worldSeed) {
    return worldFootedTreasury(nether, treasury, placement, worldSeed, 0);
  }

  private static ChunkPos worldFootedTreasury(
      final ServerWorld nether,
      final Structure treasury,
      final VaultPlacement placement,
      final long worldSeed,
      final int skipping) {
    final int size = placement.getSpacing();
    int left = skipping;
    for (int x = -TREASURY_GRID; x < TREASURY_GRID; x++) {
      for (int z = -TREASURY_GRID; z < TREASURY_GRID; z++) {
        final ChunkPos start = placement.getStartChunk(worldSeed, x * size, z * size);
        if (startAt(nether, treasury, start, worldSeed).hasChildren() && left-- == 0) {
          return start;
        }
      }
    }
    throw new IllegalStateException("No lava sea for a Treasury in the sampled grid");
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-generation-reach", tickLimit = FAST)
  public void noShippedLayoutOutgrowsItsReferencedChunks(TestContext context) {
    final ServerWorld world = context.getWorld();
    final int[] farthest = new int[1];
    LARGEST_POOLS.forEach(
        (name, pool) -> {
          final VaultStructure structure =
              (VaultStructure) VaultStructureRig.structure(world, name);
          for (int seed = 0; seed < LAYOUT_SEEDS; seed++) {
            final ChunkPos chunk = new ChunkPos(seed * 4, seed * -3);
            final BlockBox box =
                VaultStructureRig.layout(world, pool, chunk, seed, structure.reach())
                    .getBoundingBox();
            farthest[0] = Math.max(farthest[0], chunksFrom(box, chunk));
            context.assertTrue(
                VaultReach.isReferenced(box, chunk.x, chunk.z),
                name + " seed " + seed + " would be refused, box " + box);
          }
        });
    HeistCraft.LOGGER.info("Farthest vault layout: {} chunks from its start", farthest[0]);
    context.complete();
  }

  private static int chunksFrom(final BlockBox box, final ChunkPos chunk) {
    return Math.max(
        Math.max(
            Math.abs((box.getMinX() >> 4) - chunk.x), Math.abs((box.getMaxX() >> 4) - chunk.x)),
        Math.max(
            Math.abs((box.getMinZ() >> 4) - chunk.z), Math.abs((box.getMaxZ() >> 4) - chunk.z)));
  }
}
