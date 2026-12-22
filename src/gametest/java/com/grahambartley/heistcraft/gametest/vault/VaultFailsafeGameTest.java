package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.alarm.VaultAlarmBlocks;
import com.grahambartley.heistcraft.vault.alarm.VaultShutterBlock;
import com.grahambartley.heistcraft.vault.failsafe.FailsafeCells;
import com.grahambartley.heistcraft.vault.failsafe.ItemRescues;
import com.grahambartley.heistcraft.vault.failsafe.VaultFailsafe;
import com.grahambartley.heistcraft.vault.failsafe.VaultFailsafes;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestoration;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestores;
import com.grahambartley.heistcraft.vault.failsafe.WardenCall;
import com.grahambartley.heistcraft.vault.site.VaultExits;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class VaultFailsafeGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-failsafe";
  private static final int LIMIT = 200;
  private static final BlockPos FAR_SOURCE = new BlockPos(8, 5, 8);
  private static final int RUN_STEPS = 80;
  private static final int RESTORE_LIMIT = 120;

  private static void runFor(final VaultTestRig rig, final TestContext context, final int steps) {
    final ServerWorld world = context.getWorld();
    final long at = world.getTime();
    VaultSites.of(world).updateRun(rig.site().key(), run -> run.withFailsafe(at, 0, 0L));
    final VaultFailsafe failsafe = VaultFailsafes.at(context.getWorld(), rig.site());
    for (int step = 0; step < steps; step++) {
      failsafe.run(world, rig.site(), step * 20L);
    }
  }

  private static void restore(final VaultTestRig rig, final TestContext context) {
    VaultSites.of(context.getWorld())
        .updateRun(rig.site().key(), run -> run.withFailsafe(VaultRun.NO_FAILSAFE, 0, 0L));
    VaultFailsafes.at(context.getWorld(), rig.site()).onQuiet(context.getWorld(), rig.site());
    VaultRestoration.afterFailsafe(context.getWorld(), rig.site());
  }

  private static void afterRestore(
      final TestContext context, final VaultTestRig rig, final Runnable check) {
    final ServerWorld world = context.getWorld();
    TestWaits.when(
        context,
        RESTORE_LIMIT,
        () -> !VaultRestores.of(world).isRunning(rig.site().key()),
        "The restore should finish",
        check);
  }

  private static int countInWard(final TestContext context, final TagKey<Fluid> tag) {
    final AtomicInteger found = new AtomicInteger();
    final ServerWorld world = context.getWorld();
    for (final BlockPos pos :
        BlockPos.iterate(
            context.getAbsolutePos(VaultTestRig.WARD_MIN),
            context.getAbsolutePos(VaultTestRig.WARD_MAX))) {
      if (world.getFluidState(pos).isIn(tag)) {
        found.incrementAndGet();
      }
    }
    return found.get();
  }

  private static void assertNothingOutsideTheWard(
      final TestContext context, final TagKey<Fluid> tag) {
    final ServerWorld world = context.getWorld();
    final BlockPos min = context.getAbsolutePos(VaultTestRig.WARD_MIN);
    final BlockPos max = context.getAbsolutePos(VaultTestRig.WARD_MAX);
    for (final BlockPos pos : BlockPos.iterate(min.add(-3, -2, -3), max.add(3, 2, 3))) {
      final boolean inWard =
          pos.getX() >= min.getX()
              && pos.getX() <= max.getX()
              && pos.getY() >= min.getY()
              && pos.getY() <= max.getY()
              && pos.getZ() >= min.getZ()
              && pos.getZ() <= max.getZ();
      if (!inWard) {
        context.assertTrue(!world.getFluidState(pos).isIn(tag), "Fluid escaped at " + pos);
      }
    }
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theTideStartsAtTheFarEndRisesAndDrains(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.CUSTOMS_HOUSE, LockMetal.COPPER);
    rig.with(VaultFixture.FLUID_SOURCE, FAR_SOURCE);
    final ServerWorld world = context.getWorld();
    final BlockPos far = context.getAbsolutePos(new BlockPos(8, 1, 8));
    final BlockPos near = context.getAbsolutePos(new BlockPos(4, 1, 5));
    final long at = world.getTime();
    VaultSites.of(world).updateRun(rig.site().key(), run -> run.withFailsafe(at, 0, 0L));
    final VaultFailsafe tide =
        VaultFailsafes.of(VaultTypes.of(context.getWorld(), VaultTypes.CUSTOMS_HOUSE));
    tide.run(world, rig.site(), 0L);
    context.assertTrue(world.getFluidState(far).isIn(FluidTags.WATER), "Far end fills first");
    context.assertTrue(!world.getFluidState(near).isIn(FluidTags.WATER), "Near end waits");
    for (int step = 1; step < RUN_STEPS; step++) {
      tide.run(world, rig.site(), step * 20L);
    }
    context.assertTrue(rig.site().run().failsafeStage() > 1, "The water should rise by layers");
    context.waitAndRun(
        40,
        () -> {
          context.assertTrue(countInWard(context, FluidTags.WATER) > 0, "Water should fill");
          assertNothingOutsideTheWard(context, FluidTags.WATER);
          restore(rig, context);
          afterRestore(
              context,
              rig,
              () -> {
                context.assertTrue(
                    countInWard(context, FluidTags.WATER) == 0, "The ward should drain");
                rig.finish();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void drainingAlsoDriesBlocksTheWaterSoakedInto(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.CUSTOMS_HOUSE, LockMetal.COPPER);
    rig.with(VaultFixture.FLUID_SOURCE, FAR_SOURCE);
    final BlockPos soaked = new BlockPos(4, 1, 5);
    context.setBlockState(soaked, Blocks.IRON_TRAPDOOR.getDefaultState());
    final BlockPos dry = context.getAbsolutePos(soaked);
    final ServerWorld world = context.getWorld();
    runFor(rig, context, 1);
    world.setBlockState(dry, world.getBlockState(dry).with(Properties.WATERLOGGED, true));
    restore(rig, context);
    afterRestore(
        context,
        rig,
        () -> {
          context.assertTrue(
              world.getBlockState(dry).isOf(Blocks.IRON_TRAPDOOR), "The trapdoor stays");
          context.assertTrue(
              !world.getBlockState(dry).get(Properties.WATERLOGGED), "The trapdoor dries out");
          context.assertTrue(countInWard(context, FluidTags.WATER) == 0, "Nothing keeps running");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theMintPourKeepsTheWayOutClearAndDrains(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    rig.with(VaultFixture.FLUID_SOURCE, FAR_SOURCE);
    runFor(rig, context, RUN_STEPS);
    context.waitAndRun(
        80,
        () -> {
          context.assertTrue(countInWard(context, FluidTags.LAVA) > 0, "Lava should pour");
          assertNothingOutsideTheWard(context, FluidTags.LAVA);
          assertWayOutClear(rig, context);
          restore(rig, context);
          afterRestore(
              context,
              rig,
              () -> {
                context.assertTrue(
                    countInWard(context, FluidTags.LAVA) == 0, "The ward should clear");
                rig.finish();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void drainingLeavesLavaTheStructureBuiltIn(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    final BlockPos moat = new BlockPos(0, 1, 8);
    context.setBlockState(moat, Blocks.LAVA);
    rig.with(VaultFixture.FLUID_SOURCE, FAR_SOURCE);
    runFor(rig, context, 6);
    restore(rig, context);
    afterRestore(
        context,
        rig,
        () -> {
          context.assertTrue(context.getBlockState(moat).isOf(Blocks.LAVA), "The moat should stay");
          context.assertTrue(
              context.getBlockState(FAR_SOURCE).isAir(), "The poured lava should go");
          context.setBlockState(moat, Blocks.AIR);
          rig.finish();
        });
  }

  private static void assertWayOutClear(final VaultTestRig rig, final TestContext context) {
    final ServerWorld world = context.getWorld();
    final VaultSite site = rig.site();
    for (final BlockPos pos :
        BlockPos.iterate(
            context.getAbsolutePos(VaultTestRig.WARD_MIN),
            context.getAbsolutePos(VaultTestRig.WARD_MAX))) {
      if (VaultExits.keptClear(site, pos)) {
        context.assertTrue(!world.getFluidState(pos).isIn(FluidTags.LAVA), "Lava at exit " + pos);
      }
    }
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theBankCageDropsAndTheCisternFillsOnlyTheLowestWard(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.DIAMOND);
    final BlockPos cage = new BlockPos(1, 3, 2);
    rig.with(VaultFixture.CAGE, cage).with(VaultFixture.FLUID_SOURCE, FAR_SOURCE);
    final VaultFailsafe bank =
        VaultFailsafes.of(VaultTypes.of(context.getWorld(), VaultTypes.BANK));
    bank.onAlarm(context.getWorld(), rig.site());
    context.assertTrue(
        context.getBlockState(cage).isOf(VaultAlarmBlocks.cage()), "The cage should drop");
    runFor(rig, context, RUN_STEPS);
    context.assertTrue(countInWard(context, FluidTags.WATER) > 0, "The cistern should open");
    restore(rig, context);
    afterRestore(
        context,
        rig,
        () -> {
          context.assertTrue(context.getBlockState(cage).isAir(), "The cage should lift");
          context.assertTrue(countInWard(context, FluidTags.WATER) == 0, "The cistern drains");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theReserveCallsOneWardenAndDismissesIt(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.DEEP_RESERVE, LockMetal.DIAMOND);
    rig.with(VaultFixture.WARDEN_POST, new BlockPos(2, 1, 2));
    final VaultFailsafe reserve =
        VaultFailsafes.of(VaultTypes.of(context.getWorld(), VaultTypes.DEEP_RESERVE));
    reserve.onAlarm(context.getWorld(), rig.site());
    reserve.onAlarm(context.getWorld(), rig.site());
    final Box bounds = Box.from(rig.site().bounds());
    context.assertTrue(
        context
                .getWorld()
                .getEntitiesByClass(
                    WardenEntity.class, bounds, w -> w.getCommandTags().contains(WardenCall.TAG))
                .size()
            == 1,
        "One warden should come");
    restore(rig, context);
    context.assertTrue(
        context
            .getWorld()
            .getEntitiesByClass(
                WardenEntity.class, bounds, w -> w.getCommandTags().contains(WardenCall.TAG))
            .isEmpty(),
        "The warden should leave on restore");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void treasuryFloorsDropFarFirstAndComeBack(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.BLACK_TREASURY, LockMetal.NETHERITE);
    final BlockPos farFloor = new BlockPos(7, 1, 7);
    for (final BlockPos pos : BlockPos.iterate(new BlockPos(0, 1, 5), new BlockPos(8, 1, 8))) {
      context.setBlockState(pos.toImmutable(), Blocks.POLISHED_BLACKSTONE_BRICKS);
    }
    rig.with(VaultFixture.DROP_FLOOR, farFloor.up());
    rig.with(VaultFixture.DROP_FLOOR, new BlockPos(4, 2, 6));
    final BlockState before = context.getBlockState(farFloor);
    final BlockPos underDoor = new BlockPos(4, 1, 5);
    runFor(rig, context, 4);
    context.assertTrue(context.getBlockState(farFloor).isAir(), "The far floor should fall");
    context.assertTrue(
        !context.getBlockState(underDoor).isAir(), "Floor at the way out should stay");
    restore(rig, context);
    afterRestore(
        context,
        rig,
        () -> {
          context.assertTrue(
              context.getBlockState(farFloor).equals(before), "The floor should return");
          context.assertTrue(
              !FailsafeCells.of(context.getWorld()).remembersFloors(rig.site().key()),
              "Nothing should stay recorded");
          rig.finish();
        });
  }

  private void neverSealedIn(final TestContext context, final int heat) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    final BlockPos routeShutter = new BlockPos(4, 1, 6);
    context.setBlockState(routeShutter, VaultAlarmBlocks.shutter());
    rig.with(VaultFixture.SHUTTER, routeShutter).with(VaultFixture.FLUID_SOURCE, FAR_SOURCE);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, rig.clearOfTheSwing())
            .player();
    rig.heatTo(heat);
    if (rig.site().run().failsafeRunning()) {
      runFor(rig, context, RUN_STEPS);
    }
    context.waitAndRun(
        20,
        () -> {
          context.assertTrue(
              !context.getBlockState(routeShutter).get(VaultShutterBlock.LOWERED),
              "A shutter on the way out must stay up");
          assertWayOutClear(rig, context);
          rig.use(player);
          context.waitAndRun(
              6,
              () -> {
                context.assertTrue(!rig.lock().locked(), "The door should free a player inside");
                context.assertTrue(!rig.isShut(), "The door should open from inside");
                restore(rig, context);
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void neverSealedInAtQuiet(TestContext context) {
    neverSealedIn(context, 0);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void neverSealedInAtStirring(TestContext context) {
    neverSealedIn(context, 30);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void neverSealedInAtAlarm(TestContext context) {
    neverSealedIn(context, 70);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void neverSealedInAtFailsafe(TestContext context) {
    neverSealedIn(context, 95);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-failsafe-rescue", tickLimit = LIMIT)
  public void burningItemsReachTheRescueWhenLavaKeepsThem(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, new BlockPos(7, 1, 7))
            .player();
    final List<ItemStack> rescued = new CopyOnWriteArrayList<>();
    final List<UUID> owners = new CopyOnWriteArrayList<>();
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final var original = service.get();
    service.update(original.withVaults(original.vaults().withFailsafeLavaDestroysItems(false)));
    ItemRescues.install(
        (world, site, owner, stack) -> {
          rescued.add(stack);
          owners.add(owner);
        });
    final long at = context.getWorld().getTime();
    VaultSites.of(context.getWorld())
        .updateRun(rig.site().key(), run -> run.withFailsafe(at, 0, 0L));
    final BlockPos lava = new BlockPos(2, 1, 7);
    context.setBlockState(lava, Blocks.LAVA);
    final ItemEntity item =
        context.spawnItem(Items.DIAMOND, lava.getX() + 0.5f, 1.2f, lava.getZ() + 0.5f);
    item.getStack().setCount(5);
    item.setThrower(player);
    context.waitAndRun(
        30,
        () -> {
          service.update(original);
          ItemRescues.install(null);
          context.assertTrue(item.isRemoved(), "The item should have left the lava");
          context.assertTrue(rescued.size() == 1, "One deposit should arrive");
          context.assertTrue(rescued.getFirst().getCount() == 5, "All five should be kept");
          context.assertTrue(owners.getFirst().equals(player.getUuid()), "The thrower owns them");
          restore(rig, context);
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-failsafe-burn", tickLimit = LIMIT)
  public void lavaBurnsItemsWhenTheSettingIsOn(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    final List<ItemStack> rescued = new CopyOnWriteArrayList<>();
    ItemRescues.install((world, site, owner, stack) -> rescued.add(stack));
    final long at = context.getWorld().getTime();
    VaultSites.of(context.getWorld())
        .updateRun(rig.site().key(), run -> run.withFailsafe(at, 0, 0L));
    final BlockPos lava = new BlockPos(2, 1, 7);
    context.setBlockState(lava, Blocks.LAVA);
    final ItemEntity item =
        context.spawnItem(Items.DIAMOND, lava.getX() + 0.5f, 1.2f, lava.getZ() + 0.5f);
    context.waitAndRun(
        30,
        () -> {
          ItemRescues.install(null);
          context.assertTrue(item.isRemoved(), "Lava should burn the item");
          context.assertTrue(rescued.isEmpty(), "Nothing should be rescued");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-failsafe-clock", tickLimit = 400)
  public void theFailsafeRunsOnItsOwnClockAndQuietDrainsIt(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.CUSTOMS_HOUSE, LockMetal.COPPER);
    rig.with(VaultFixture.FLUID_SOURCE, FAR_SOURCE);
    final ServerPlayerEntity watcher =
        ConnectedTestPlayer.join(context).standingAt(context, VaultTestRig.OUTSIDE).player();
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final var original = service.get();
    service.update(original.withVaults(original.vaults().withFailsafeWarningSeconds(5)));
    rig.heatTo(95);
    context.waitAndRun(
        60,
        () ->
            context.assertTrue(
                countInWard(context, FluidTags.WATER) == 0, "The warning comes first"));
    context.waitAndRun(
        160,
        () -> {
          service.update(original);
          context.assertTrue(countInWard(context, FluidTags.WATER) > 0, "The trap should run");
          rig.heatTo(0);
          context.waitAndRun(
              30,
              () -> {
                context.assertTrue(
                    countInWard(context, FluidTags.WATER) == 0, "Quiet should drain the ward");
                context.assertTrue(!rig.site().run().failsafeRunning(), "The trap should stop");
                rig.finish(watcher);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-failsafe-pause", tickLimit = 400)
  public void withNobodyThereTheFailsafeWaitsAndKeepsItsWarning(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.MINT, LockMetal.IRON);
    rig.with(VaultFixture.FLUID_SOURCE, FAR_SOURCE);
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final var original = service.get();
    service.update(original.withVaults(original.vaults().withFailsafeWarningSeconds(2)));
    rig.heatTo(95);
    service.update(original);
    final long warned = rig.site().run().failsafeAtTick() - context.getWorld().getTime();
    context.waitAndRun(
        120,
        () -> {
          context.assertTrue(
              countInWard(context, FluidTags.LAVA) == 0, "No fluid should run with nobody there");
          final long left = rig.site().run().failsafeAtTick() - context.getWorld().getTime();
          context.assertTrue(left + 20L >= warned, "The warning should wait, left " + left);
          final ServerPlayerEntity returning =
              ConnectedTestPlayer.join(context).standingAt(context, VaultTestRig.OUTSIDE).player();
          TestWaits.when(
              context,
              200,
              () -> countInWard(context, FluidTags.LAVA) > 0,
              "The trap should go on when someone is back",
              () -> {
                rig.heatTo(0);
                rig.finish(returning);
              });
        });
  }
}
