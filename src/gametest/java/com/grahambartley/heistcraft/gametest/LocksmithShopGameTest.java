package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.config.LocksmithConfig;
import com.grahambartley.heistcraft.locksmith.LocksmithShop;
import com.grahambartley.heistcraft.locksmith.LocksmithShops;
import com.grahambartley.heistcraft.locksmith.Locksmiths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureKeys;
import net.minecraft.world.poi.PointOfInterestTypes;

public final class LocksmithShopGameTest implements FabricGameTest {

  private static final String BATCH = "locksmith-shops";
  private static final int SEEDS = 80;
  private static final int BENCH_TICK_LIMIT = 20;
  private static final int LANDED_TICKS = 5;
  private static final int REACH = 1;
  private static final double BESIDE = 2.0;
  private static final Map<LocksmithShop, RegistryKey<Structure>> VILLAGES =
      Map.of(
          LocksmithShop.PLAINS, StructureKeys.VILLAGE_PLAINS,
          LocksmithShop.DESERT, StructureKeys.VILLAGE_DESERT,
          LocksmithShop.SAVANNA, StructureKeys.VILLAGE_SAVANNA,
          LocksmithShop.SNOWY, StructureKeys.VILLAGE_SNOWY,
          LocksmithShop.TAIGA, StructureKeys.VILLAGE_TAIGA);

  private static List<StructurePiece> village(
      final ServerWorld world, final RegistryKey<Structure> key, final long seed) {
    final Structure structure =
        world.getRegistryManager().get(RegistryKeys.STRUCTURE).getOrThrow(key);
    final StructureStart start =
        structure.createStructureStart(
            world.getRegistryManager(),
            world.getChunkManager().getChunkGenerator(),
            world.getChunkManager().getChunkGenerator().getBiomeSource(),
            world.getChunkManager().getNoiseConfig(),
            world.getStructureTemplateManager(),
            seed,
            new ChunkPos(0, 0),
            0,
            world,
            biome -> true);
    return start.getChildren();
  }

  private static long shops(final List<StructurePiece> pieces) {
    return pieces.stream().filter(LocksmithShops::isShopPiece).count();
  }

  private static boolean hasAVanillaHouse(final List<StructurePiece> pieces) {
    return pieces.stream()
        .filter(PoolStructurePiece.class::isInstance)
        .map(piece -> ((PoolStructurePiece) piece).getPoolElement().toString())
        .anyMatch(
            element -> element.contains("minecraft:village/") && element.contains("/houses/"));
  }

  @CustomTestProvider
  public Collection<TestFunction> eachBiome() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final LocksmithShop shop : LocksmithShop.values()) {
      tests.add(
          new TestFunction(
              BATCH,
              "locksmithshopgametest.benchistheonlyjobsite." + shop.name().toLowerCase(),
              shop.template().toString(),
              BENCH_TICK_LIMIT,
              0L,
              true,
              context -> benchIsTheOnlyJobSite(context)));
    }
    return tests;
  }

  private static void benchIsTheOnlyJobSite(final TestContext context) {
    final List<BlockPos> benches = new ArrayList<>();
    context.forEachRelativePos(
        pos -> {
          final BlockState state = context.getBlockState(pos);
          if (state.isOf(Locksmiths.bench())) {
            benches.add(pos.toImmutable());
          } else {
            context.assertTrue(
                PointOfInterestTypes.getTypeForState(state).isEmpty(),
                state + " would give villagers another job at " + pos);
          }
        });
    context.assertTrue(
        benches.size() == 1, "A shop should hold one bench, found " + benches.size());
    final BlockPos bench = benches.get(0);
    context.assertTrue(
        Locksmiths.profession()
            .acquirableWorkstation()
            .test(PointOfInterestTypes.getTypeForState(context.getBlockState(bench)).orElseThrow()),
        "The bench should be the locksmith's workstation");
    final VillagerEntity villager = context.spawnEntity(EntityType.VILLAGER, bench.west(2));
    final BlockPos workstation = context.getAbsolutePos(bench);
    context.waitAndRun(
        LANDED_TICKS,
        () -> {
          final Path path = villager.getNavigation().findPathTo(workstation, REACH);
          context.assertTrue(
              path != null
                  && path.getEnd() != null
                  && path.getEnd().getBlockPos().isWithinDistance(workstation, BESIDE),
              "A villager beside the bench should have a path to it");
          context.complete();
        });
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = 200)
  public void villagesHoldOneShopAtMostAndEachBiomeCanGrowOne(TestContext context) {
    final ServerWorld world = context.getWorld();
    for (final LocksmithShop shop : LocksmithShop.values()) {
      int withAShop = 0;
      for (long seed = 0; seed < SEEDS; seed++) {
        final List<StructurePiece> pieces = village(world, VILLAGES.get(shop), seed);
        final long found = shops(pieces);
        context.assertTrue(found <= 1, shop + " seed " + seed + " grew " + found + " shops");
        withAShop += found == 1 ? 1 : 0;
      }
      context.assertTrue(withAShop > 0, shop + " never grew a shop in " + SEEDS + " seeds");
    }
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = 200)
  public void eitherOptionOffGrowsNoShopsAndKeepsTheVanillaHouses(TestContext context) {
    final ServerWorld world = context.getWorld();
    final Runnable noShops =
        () ->
            Arrays.stream(LocksmithShop.values())
                .forEach(
                    shop -> {
                      boolean anyHouse = false;
                      for (long seed = 0; seed < SEEDS; seed++) {
                        final List<StructurePiece> pieces =
                            village(world, VILLAGES.get(shop), seed);
                        context.assertTrue(shops(pieces) == 0, shop + " grew a shop while off");
                        anyHouse |= hasAVanillaHouse(pieces);
                      }
                      context.assertTrue(anyHouse, shop + " lost its vanilla houses");
                    });

    TestSettings.of(LocksmithConfig.LOCKSMITH_SHOPS_ENABLED, false).during(context, noShops);
    TestSettings.of(LocksmithConfig.LOCKSMITH_ENABLED, false).during(context, noShops);
    context.complete();
  }
}
