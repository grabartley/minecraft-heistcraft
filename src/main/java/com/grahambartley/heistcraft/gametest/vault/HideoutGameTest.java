package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.fence.Fences;
import com.grahambartley.heistcraft.fence.Hideout;
import com.grahambartley.heistcraft.fence.HideoutFences;
import com.grahambartley.heistcraft.fence.Hideouts;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureKeys;

public final class HideoutGameTest implements FabricGameTest {

  private static final String BATCH = "hideouts";
  private static final long SEED = 1L;
  private static final int TICKS = 40;
  private static final int WATCH_TICKS = 400;
  private static final Vec3i LEDGER_IN_TEMPLATE = new Vec3i(5, 1, 1);
  private static final int SIZE = 9;
  private static final int GROUND = 8;
  private static final Map<Hideout, RegistryKey<Structure>> VILLAGES =
      Map.of(
          Hideout.PLAINS, StructureKeys.VILLAGE_PLAINS,
          Hideout.DESERT, StructureKeys.VILLAGE_DESERT,
          Hideout.SAVANNA, StructureKeys.VILLAGE_SAVANNA,
          Hideout.SNOWY, StructureKeys.VILLAGE_SNOWY,
          Hideout.TAIGA, StructureKeys.VILLAGE_TAIGA);

  private interface Body {
    void run(TestContext context, Hideout hideout);
  }

  private static TestFunction test(final String name, final Hideout hideout, final Body body) {
    return test(name, hideout, TICKS, body);
  }

  private static TestFunction test(
      final String name, final Hideout hideout, final int ticks, final Body body) {
    return new TestFunction(
        BATCH,
        "hideoutgametest." + name + "." + hideout.name().toLowerCase(),
        hideout.template().toString(),
        ticks,
        0L,
        true,
        context -> body.run(context, hideout));
  }

  @CustomTestProvider
  public Collection<TestFunction> eachStyle() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final Hideout hideout : Hideout.values()) {
      tests.add(test("fullchanceplacesone", hideout, this::fullChancePlacesOne));
      tests.add(test("switchesremoveit", hideout, this::switchesRemoveIt));
      tests.add(test("ledgergetsonefence", hideout, this::ledgerGetsOneFence));
      tests.add(test("nofencewhenoff", hideout, this::noFenceWhenOff));
      tests.add(test("staysdry", hideout, WATCH_TICKS, this::staysDry));
      tests.add(test("survivesaraid", hideout, WATCH_TICKS, this::survivesARaid));
      tests.add(test("fencekeepstothefloor", hideout, WATCH_TICKS, this::fenceKeepsToTheFloor));
    }
    return tests;
  }

  private static void withConfig(
      final UnaryOperator<HeistCraftConfig> edit, final Runnable action) {
    final HeistCraftConfig before = ServerConfigHolder.current();
    ServerConfigHolder.service().orElseThrow().update(edit.apply(before));
    try {
      action.run();
    } finally {
      ServerConfigHolder.service().orElseThrow().update(before);
    }
  }

  private static HeistCraftConfig chance(final HeistCraftConfig config, final int chance) {
    return config
        .withVaults(config.vaults().withVaultsEnabled(true))
        .withFence(config.fence().withFenceEnabled(true).withHideoutChance(chance));
  }

  private static List<StructurePoolElement> offered(
      final ServerWorld world, final Hideout hideout) {
    final Structure structure =
        world.getRegistryManager().get(RegistryKeys.STRUCTURE).getOrThrow(VILLAGES.get(hideout));
    final List<StructurePiece> townCentre =
        structure
            .createStructureStart(
                world.getRegistryManager(),
                world.getChunkManager().getChunkGenerator(),
                world.getChunkManager().getChunkGenerator().getBiomeSource(),
                world.getChunkManager().getNoiseConfig(),
                world.getStructureTemplateManager(),
                SEED,
                new ChunkPos(0, 0),
                0,
                world,
                biome -> true)
            .getChildren()
            .subList(0, 1);
    final StructurePool houses =
        world.getRegistryManager().get(RegistryKeys.TEMPLATE_POOL).getOrThrow(hideout.houses());
    return Hideouts.placeable(
        houses.getElementIndicesInRandomOrder(Random.create(SEED)), townCentre);
  }

  private void fullChancePlacesOne(final TestContext context, final Hideout hideout) {
    withConfig(
        config -> chance(config, 100),
        () ->
            context.assertTrue(
                Hideouts.isHideout(offered(context.getWorld(), hideout).getFirst()),
                "A rolled village should try its hideout first"));
    context.complete();
  }

  private void switchesRemoveIt(final TestContext context, final Hideout hideout) {
    final List<UnaryOperator<HeistCraftConfig>> offs =
        List.of(
            config -> chance(config, 0),
            config -> {
              final HeistCraftConfig on = chance(config, 100);
              return on.withVaults(on.vaults().withVaultsEnabled(false));
            },
            config -> {
              final HeistCraftConfig on = chance(config, 100);
              return on.withFence(on.fence().withFenceEnabled(false));
            });
    for (final UnaryOperator<HeistCraftConfig> off : offs) {
      withConfig(
          off,
          () ->
              context.assertTrue(
                  offered(context.getWorld(), hideout).stream().noneMatch(Hideouts::isHideout),
                  "No village should be offered a hideout"));
    }
    context.complete();
  }

  private static BlockPos ledger(final TestContext context) {
    final List<BlockPos> found = new ArrayList<>();
    context.forEachRelativePos(
        pos -> {
          if (context.getBlockState(pos).isOf(Fences.ledger())) {
            found.add(context.getAbsolutePos(pos));
          }
        });
    context.assertTrue(found.size() == 1, "The den needs one ledger");
    return found.getFirst();
  }

  private void ledgerGetsOneFence(final TestContext context, final Hideout hideout) {
    withConfig(
        config -> chance(config, 100),
        () -> {
          final ServerWorld world = context.getWorld();
          final BlockPos ledger = ledger(context);
          context.assertTrue(HideoutFences.settle(world, ledger), "He should move in");
          context.assertFalse(HideoutFences.settle(world, ledger), "Only one Fence");
          final List<VillagerEntity> villagers =
              world.getEntitiesByType(EntityType.VILLAGER, context.getTestBox(), villager -> true);
          context.assertTrue(villagers.size() == 1, "One villager should stand there");
          context.assertTrue(Fences.isFence(villagers.getFirst()), "He should be a Fence");
          context.assertTrue(villagers.getFirst().isPersistent(), "He should never despawn");
          context.assertFalse(villagers.getFirst().isInsideWall(), "He should not be in a wall");
        });
    context.killAllEntities();
    context.complete();
  }

  private void noFenceWhenOff(final TestContext context, final Hideout hideout) {
    withConfig(
        config -> config.withVaults(config.vaults().withVaultsEnabled(false)),
        () ->
            context.assertFalse(
                HideoutFences.settle(context.getWorld(), ledger(context)),
                "No Fence with vaults off"));
    context.complete();
  }

  private static BlockPos origin(final TestContext context) {
    return ledger(context).subtract(LEDGER_IN_TEMPLATE);
  }

  private static VillagerEntity movedIn(final TestContext context) {
    final ServerWorld world = context.getWorld();
    HideoutFences.settle(world, ledger(context));
    return world
        .getEntitiesByType(EntityType.VILLAGER, context.getTestBox(), Fences::isFence)
        .getFirst();
  }

  private void staysDry(final TestContext context, final Hideout hideout) {
    final ServerWorld world = context.getWorld();
    final BlockPos origin = origin(context);
    for (int y = -1; y < GROUND; y++) {
      for (int a = -1; a <= SIZE; a++) {
        for (final BlockPos side :
            List.of(
                origin.add(-1, y, a),
                origin.add(0, y, a),
                origin.add(SIZE, y, a),
                origin.add(a, y, -1),
                origin.add(a, y, SIZE))) {
          if (world.getBlockState(side).isAir()) {
            world.setBlockState(side, Blocks.WATER.getDefaultState());
          }
        }
      }
    }
    context.runAtTick(
        WATCH_TICKS - 1,
        () -> {
          for (final BlockPos cell :
              BlockPos.iterate(origin.add(1, 0, 0), origin.add(SIZE - 1, GROUND, SIZE - 1))) {
            context.assertTrue(
                world.getFluidState(cell).isEmpty(), "Water got into the hideout at " + cell);
          }
          context.complete();
        });
  }

  private void survivesARaid(final TestContext context, final Hideout hideout) {
    withConfig(
        config -> chance(config, 100),
        () -> {
          final VillagerEntity fence = movedIn(context);
          final ServerWorld world = context.getWorld();
          final BlockPos upstairs = origin(context).add(4, GROUND + 1, 4);
          for (final EntityType<? extends HostileEntity> raider :
              List.of(EntityType.VINDICATOR, EntityType.PILLAGER)) {
            final HostileEntity spawned = raider.create(world);
            spawned.refreshPositionAndAngles(upstairs, 0.0f, 0.0f);
            spawned.setPersistent();
            world.spawnEntity(spawned);
            spawned.setTarget(fence);
          }
        });
    context.runAtTick(
        WATCH_TICKS - 1,
        () -> {
          final List<VillagerEntity> fences =
              context
                  .getWorld()
                  .getEntitiesByType(EntityType.VILLAGER, context.getTestBox(), Fences::isFence);
          context.assertTrue(
              fences.size() == 1
                  && fences.getFirst().getHealth() == fences.getFirst().getMaxHealth(),
              "The Fence should come through a raid unhurt");
          context.killAllEntities();
          context.complete();
        });
  }

  private void fenceKeepsToTheFloor(final TestContext context, final Hideout hideout) {
    withConfig(
        config -> chance(config, 100),
        () -> {
          final VillagerEntity fence = movedIn(context);
          final BlockPos ledger = ledger(context);
          final int floor = ledger.getY();
          context.runAtEveryTick(
              () ->
                  context.assertTrue(
                      !fence.isOnGround() || fence.getBlockPos().getY() == floor,
                      "The Fence climbed onto furniture at "
                          + fence.getBlockPos().subtract(ledger)
                          + " from the ledger, standing on "
                          + context.getWorld().getBlockState(fence.getBlockPos().down())));
        });
    context.runAtTick(
        WATCH_TICKS - 1,
        () -> {
          context.killAllEntities();
          context.complete();
        });
  }
}
