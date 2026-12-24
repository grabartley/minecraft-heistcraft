package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.network.RangedSoundPayload;
import com.grahambartley.heistcraft.sound.DoorSoundEvents;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.alarm.VaultAlarmBlocks;
import com.grahambartley.heistcraft.vault.alarm.VaultLampBlock;
import com.grahambartley.heistcraft.vault.alarm.VaultShutterBlock;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BellBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public final class VaultAlarmGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-alarm";
  private static final int LIMIT = 80;
  private static final BlockPos LAMP = new BlockPos(1, 3, 3);
  private static final BlockPos SHUTTER = new BlockPos(1, 2, 3);
  private static final BlockPos BELL = new BlockPos(0, 1, 2);
  private static final BlockPos CUT_BELL = new BlockPos(0, 1, 1);

  private static VaultTestRig rig(final TestContext context) {
    context.setBlockState(LAMP, VaultAlarmBlocks.lamp());
    context.setBlockState(SHUTTER, VaultAlarmBlocks.shutter());
    context.setBlockState(BELL, Blocks.BELL);
    context.setBlockState(CUT_BELL, Blocks.BELL);
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    context.setBlockState(LAMP, VaultAlarmBlocks.lamp());
    context.setBlockState(SHUTTER, VaultAlarmBlocks.shutter());
    return rig.with(VaultFixture.LAMP, LAMP)
        .with(VaultFixture.SHUTTER, SHUTTER)
        .with(VaultFixture.BELL, BELL)
        .with(VaultFixture.BELL, CUT_BELL);
  }

  private static HeatBand lampBand(final TestContext context) {
    return context.getBlockState(LAMP).get(VaultLampBlock.BAND);
  }

  private static boolean shutterDown(final TestContext context) {
    return context.getBlockState(SHUTTER).get(VaultShutterBlock.LOWERED);
  }

  private static boolean ringing(final TestContext context, final BlockPos bell) {
    return ((BellBlockEntity) context.getBlockEntity(bell)).ringing;
  }

  private static ServerPlayerEntity listener(
      final TestContext context, final ConnectedTestPlayer player) {
    return player.inSurvival().standingAt(context, VaultTestRig.OUTSIDE).player();
  }

  private static boolean heard(final ConnectedTestPlayer player, final SoundEvent sound) {
    final List<RangedSoundPayload> sounds = player.receivedSounds();
    return sounds.stream().anyMatch(payload -> payload.sound().equals(sound.getId()));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void stirringGlowsTheLampsAndLeavesTheShutters(TestContext context) {
    final VaultTestRig rig = rig(context);
    rig.heatTo(30);
    context.waitAndRun(
        6,
        () -> {
          context.assertTrue(rig.site().run().band() == HeatBand.STIRRING, "Should be stirring");
          context.assertTrue(lampBand(context) == HeatBand.STIRRING, "Lamp should show stirring");
          context.assertTrue(
              context.getBlockState(LAMP).getLuminance() > 3, "Lamp should glow brighter");
          context.assertTrue(!shutterDown(context), "Shutters wait for the alarm");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void atAlarmOnlyATripwireAndSeenLootingAddHeat(TestContext context) {
    final VaultTestRig rig = rig(context);
    rig.heatTo(60);
    for (final HeatSource source : HeatSource.values()) {
      if (source != HeatSource.TRIPWIRE && source != HeatSource.EXTRA_BOX) {
        VaultHeat.add(context.getWorld(), rig.site(), source.byNobody());
        context.assertTrue(rig.site().run().heat() == 60, source + " added heat at alarm");
      }
    }
    VaultHeat.add(context.getWorld(), rig.site(), HeatSource.TRIPWIRE.byNobody());
    context.assertTrue(rig.site().run().heat() == 72, "A tripwire adds 12 at alarm");
    VaultHeat.add(context.getWorld(), rig.site(), HeatSource.EXTRA_BOX.byNobody());
    context.assertTrue(rig.site().run().heat() == 80, "Seen looting adds 8 at alarm");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void belowAlarmEverySourceAddsItsOwnHeat(TestContext context) {
    final VaultTestRig rig = rig(context);
    for (final int start : List.of(0, 30)) {
      for (final HeatSource source : HeatSource.values()) {
        if (source.heat() > 0) {
          rig.heatTo(start);
          VaultHeat.add(context.getWorld(), rig.site(), source.byNobody());
          context.assertTrue(
              rig.site().run().heat() == start + source.heat(),
              source + " added the wrong heat from " + start);
        }
      }
    }
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void atFailsafeOnlyATripwireAndSeenLootingAddHeat(TestContext context) {
    final VaultTestRig rig = rig(context);
    for (final HeatSource source : HeatSource.values()) {
      rig.heatTo(90);
      VaultHeat.add(context.getWorld(), rig.site(), source.byNobody());
      final int expected =
          switch (source) {
            case TRIPWIRE -> 100;
            case EXTRA_BOX -> 98;
            default -> 90;
          };
      context.assertTrue(
          rig.site().run().heat() == expected, source + " added the wrong heat at failsafe");
    }
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void oneBigShotBelowAlarmStopsShortOfTheFailsafe(TestContext context) {
    final VaultTestRig rig = rig(context);
    rig.heatTo(59);
    VaultHeat.raise(context.getWorld(), rig.site(), HeatSource.HEAVY_SHOT.byNobody(), 45);
    context.assertTrue(rig.site().run().heat() == 89, "A shot should stop at 89");
    context.assertTrue(rig.site().run().band() == HeatBand.ALARM, "A shot should reach alarm");
    rig.heatTo(59);
    VaultHeat.raise(context.getWorld(), rig.site(), HeatSource.TRIPWIRE.byNobody(), 45);
    context.assertTrue(rig.site().run().band() == HeatBand.FAILSAFE, "A tripwire should go on");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void alarmRingsBellsExceptCutOnesAndDropsShutters(TestContext context) {
    final VaultTestRig rig = rig(context);
    final BlockPos cut = context.getAbsolutePos(CUT_BELL);
    VaultSites.of(context.getWorld()).updateRun(rig.site().key(), run -> run.withCutBell(cut));
    rig.heatTo(70);
    context.assertTrue(ringing(context, BELL), "An uncut bell should ring");
    context.assertTrue(!ringing(context, CUT_BELL), "A cut bell should stay silent");
    context.waitAndRun(
        6,
        () -> {
          context.assertTrue(lampBand(context) == HeatBand.ALARM, "Lamp should show the alarm");
          context.assertTrue(shutterDown(context), "The shutter should have fallen");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aLoweredShutterHasACollisionShapeAndARaisedOneDoesNot(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerWorld world = context.getWorld();
    final BlockPos pos = context.getAbsolutePos(SHUTTER);
    context.assertTrue(
        world.getBlockState(pos).getCollisionShape(world, pos).isEmpty(), "Raised blocks nothing");
    rig.heatTo(70);
    context.waitAndRun(
        6,
        () -> {
          context.assertTrue(
              !world.getBlockState(pos).getCollisionShape(world, pos).isEmpty(),
              "Lowered should block the way");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void failsafeSchedulesTheWarningWindow(TestContext context) {
    final VaultTestRig rig = rig(context);
    final long before = context.getWorld().getTime();
    rig.heatTo(95);
    final VaultRun run = rig.site().run();
    context.assertTrue(run.band() == HeatBand.FAILSAFE, "Should be at failsafe");
    context.assertTrue(run.failsafeRunning(), "The failsafe clock should run");
    context.assertTrue(
        run.failsafeAtTick() >= before + 30 * 20L, "The warning should last thirty seconds");
    context.waitAndRun(
        6,
        () -> {
          context.assertTrue(shutterDown(context), "A jump past alarm still drops shutters");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void quietRestoresLampsAndShutters(TestContext context) {
    final VaultTestRig rig = rig(context);
    rig.heatTo(95);
    context.waitAndRun(
        6,
        () -> {
          rig.heatTo(0);
          context.waitAndRun(
              16,
              () -> {
                context.assertTrue(lampBand(context) == HeatBand.QUIET, "Lamp should settle");
                context.assertTrue(!shutterDown(context), "The shutter should rise");
                context.assertTrue(!rig.site().run().failsafeRunning(), "The clock should stop");
                rig.finish();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aRungBellRaisesHeatToAlarm(TestContext context) {
    final VaultTestRig rig = rig(context);
    ((BellBlock) Blocks.BELL)
        .ring(null, context.getWorld(), context.getAbsolutePos(BELL), Direction.NORTH);
    context.assertTrue(rig.site().run().band() == HeatBand.ALARM, "A rung bell means alarm");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCutBellCannotBeRung(TestContext context) {
    final VaultTestRig rig = rig(context);
    final BlockPos bell = context.getAbsolutePos(BELL);
    VaultSites.of(context.getWorld()).updateRun(rig.site().key(), run -> run.withCutBell(bell));
    final boolean rang =
        ((BellBlock) Blocks.BELL).ring(null, context.getWorld(), bell, Direction.NORTH);
    context.assertTrue(!rang, "A cut bell should not ring");
    context.assertTrue(rig.site().run().heat() == 0, "A cut bell adds no heat");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void bothPlayersHearTheSameCues(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ConnectedTestPlayer first = ConnectedTestPlayer.join(context);
    final ConnectedTestPlayer second = ConnectedTestPlayer.join(context);
    final ServerPlayerEntity one = listener(context, first);
    final ServerPlayerEntity two = listener(context, second);
    rig.heatTo(70);
    context.waitAndRun(
        3,
        () -> {
          context.assertTrue(heard(first, DoorSoundEvents.VAULT_CUE_ALARM), "First missed it");
          context.assertTrue(heard(second, DoorSoundEvents.VAULT_CUE_ALARM), "Second missed it");
          context.assertTrue(rig.site().run().heat() == 70, "Both share one heat value");
          rig.finish(one, two);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theKlaxonSoundsThroughTheWarning(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ConnectedTestPlayer connected = ConnectedTestPlayer.join(context);
    final ServerPlayerEntity player = listener(context, connected);
    rig.heatTo(95);
    context.waitAndRun(
        50,
        () -> {
          context.assertTrue(heard(connected, DoorSoundEvents.VAULT_KLAXON), "No klaxon heard");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theKlaxonSoundsAtAlarm(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ConnectedTestPlayer connected = ConnectedTestPlayer.join(context);
    final ServerPlayerEntity player = listener(context, connected);
    rig.heatTo(70);
    context.waitAndRun(
        50,
        () -> {
          context.assertTrue(heard(connected, DoorSoundEvents.VAULT_KLAXON), "No klaxon at alarm");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void heatSurvivesARestart(TestContext context) {
    final VaultTestRig rig = rig(context);
    rig.heatTo(70);
    final ServerWorld world = context.getWorld();
    final NbtCompound saved =
        VaultSites.of(world).writeNbt(new NbtCompound(), world.getRegistryManager());
    final VaultSite read =
        VaultSites.read(saved, world.getRegistryManager()).byKey(rig.site().key()).orElseThrow();
    context.assertTrue(read.run().heat() == 70, "Heat should come back");
    context.assertTrue(read.run().band() == HeatBand.ALARM, "The band should come back");
    context.assertTrue(
        read.fixtures(VaultFixture.LAMP).equals(rig.site().fixtures(VaultFixture.LAMP)),
        "Fixtures should come back");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-alarm-dimensions", tickLimit = LIMIT)
  public void aSiteWithTheSameKeyInAnotherDimensionIsAnotherSite(TestContext context) {
    final VaultTestRig rig = rig(context);
    final long key = rig.site().key();
    final ServerWorld nether = context.getWorld().getServer().getWorld(World.NETHER);
    VaultSites.of(nether).put(rig.site());
    final AtomicInteger entered = new AtomicInteger();
    VaultEvents.ENTERED.register(
        (world, site, player) -> entered.addAndGet(site.key() == key ? 1 : 0));
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, VaultTestRig.INSIDE)
            .player();
    context.waitAndRun(
        60,
        () -> {
          VaultSites.of(nether).remove(key);
          context.assertTrue(entered.get() == 1, "One entry only, got " + entered.get());
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aHeldPlaceKeepsHeatAsItWasWithoutCooling(TestContext context) {
    final VaultTestRig rig = rig(context);
    rig.heatTo(10);
    final long until = context.getWorld().getTime() + LIMIT * 10L;
    VaultSites.of(context.getWorld())
        .updateRun(rig.site().key(), run -> run.withHeldUntil(new UUID(0L, 1L), until));
    context.waitAndRun(
        45,
        () -> {
          context.assertTrue(rig.site().run().heat() == 10, "Heat should stay as it was");
          context.assertTrue(
              rig.site().run().coolingTenths() == 0, "Nobody here means nothing cools");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aTrippedWireAddsHeat(TestContext context) {
    final VaultTestRig rig = rig(context);
    final BlockPos wire = new BlockPos(2, 1, 2);
    context.setBlockState(wire, Blocks.TRIPWIRE);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, wire).player();
    final ServerWorld world = context.getWorld();
    final BlockPos absolute = context.getAbsolutePos(wire);
    world.getBlockState(absolute).onEntityCollision(world, absolute, player);
    context.assertTrue(rig.site().run().heat() >= 12, "The wire should add heat");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void sprintingOnStoneAddsHeat(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, VaultTestRig.OUTSIDE)
            .player();
    player.setSprinting(true);
    context.runAtEveryTick(
        () -> {
          player.setSprinting(true);
          player.setOnGround(true);
        });
    context.waitAndRun(
        25,
        () -> {
          context.assertTrue(rig.site().run().heat() >= 1, "A sprint should be heard");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void sprintingOnWoolIsSilent(TestContext context) {
    final VaultTestRig rig = rig(context);
    context.setBlockState(VaultTestRig.OUTSIDE.down(), Blocks.WHITE_WOOL);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, VaultTestRig.OUTSIDE)
            .player();
    context.runAtEveryTick(
        () -> {
          player.setSprinting(true);
          player.setOnGround(true);
        });
    context.waitAndRun(
        25,
        () -> {
          context.assertTrue(rig.site().run().heat() == 0, "Wool should muffle a sprint");
          rig.finish(player);
        });
  }
}
