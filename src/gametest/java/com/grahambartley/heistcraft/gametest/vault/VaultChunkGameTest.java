package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.failsafe.FailsafeCells;
import com.grahambartley.heistcraft.vault.failsafe.RestoreJob;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestoration;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestores;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class VaultChunkGameTest implements FabricGameTest {

  private static final long LONG_AGO = -100L;
  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-chunks";
  private static final int FAR_CHUNK = 900_000;
  private static final int WATCH_TICKS = 45;
  private static final long HEAT_RESET_TICKS = 72_000L;
  private static final long LONG_HOLD = 288_000L;
  private static final Set<Long> LOADED = ConcurrentHashMap.newKeySet();
  private static boolean listening;

  private static synchronized void listen() {
    if (!listening) {
      listening = true;
      ServerChunkEvents.CHUNK_LOAD.register((world, chunk) -> LOADED.add(chunk.getPos().toLong()));
    }
  }

  private static VaultSite farSite(final ServerWorld world, final int chunk) {
    final BlockPos corner = new ChunkPos(chunk, FAR_CHUNK).getStartPos().withY(-60);
    final BlockBox bounds = BlockBox.create(corner, corner.add(9, 8, 9));
    final VaultSite site =
        VaultSite.fresh(
                new ChunkPos(chunk, FAR_CHUNK), VaultTypes.MINT, bounds, List.of(bounds), corner)
            .withFixture(VaultFixture.LAMP, corner.up())
            .withFixture(VaultFixture.FLUID_SOURCE, corner.add(4, 4, 4));
    return site.withRun(
        site.run()
            .withHeat(95, HeatBand.FAILSAFE)
            .withLastInside(world.getTime())
            .withFailsafe(world.getTime(), 0, 0L));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 100)
  public void aRunningFailsafeLoadsNothingWithNobodyThere(TestContext context) {
    listen();
    final ServerWorld world = context.getWorld();
    final VaultSite site = farSite(world, FAR_CHUNK);
    VaultSites.of(world).put(site);
    context.waitAndRun(
        WATCH_TICKS,
        () -> {
          final VaultRun run = VaultSites.of(world).byKey(site.key()).orElseThrow().run();
          VaultSites.of(world).remove(site.key());
          context.assertTrue(
              !LOADED.contains(site.key()), "A site nobody is at should load no chunks");
          context.assertTrue(
              run.failsafeStage() == 0 && run.failsafeProgress() == 0L, "Nothing should advance");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 200)
  public void aRestoreLoadsItsChunksInTurnAndPutsTheFloorBack(TestContext context) {
    listen();
    final ServerWorld world = context.getWorld();
    final VaultSite alarmed = farSite(world, FAR_CHUNK + 20);
    final VaultSite site = alarmed.withRun(VaultRun.quiet().withLastInside(world.getTime()));
    final BlockPos floor = site.entrance();
    VaultSites.of(world).put(site);
    FailsafeCells.of(world).addFloor(site.key(), floor, Blocks.GOLD_BLOCK.getDefaultState());
    VaultRestoration.rearm(world, site);
    context.assertTrue(
        !world.isChunkLoaded(floor), "Starting a restore should not load anything on the spot");
    TestWaits.when(
        context,
        180,
        () -> !VaultRestores.of(world).isRunning(site.key()),
        "The restore should walk the whole site",
        () -> {
          final boolean restored = world.getBlockState(floor).isOf(Blocks.GOLD_BLOCK);
          VaultSites.of(world).remove(site.key());
          context.assertTrue(restored, "The floor should come back");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 100)
  public void aRestoreWaitsOutAnAlarmAndHoldsBackTheReArm(TestContext context) {
    final ServerWorld world = context.getWorld();
    final VaultSite site = farSite(world, FAR_CHUNK + 40);
    final VaultSites sites = VaultSites.of(world);
    sites.put(
        site.withRun(
            site.run()
                .withHeat(70, HeatBand.ALARM)
                .withFailsafe(VaultRun.NO_FAILSAFE, 0, 0L)
                .withClocksStarted(List.of(), Set.of(), 0L, LONG_AGO)));
    VaultRestoration.afterFailsafe(world, site);
    final int walk =
        VaultRestores.of(world).jobs().stream()
            .filter(job -> job.site() == site.key())
            .findFirst()
            .orElseThrow()
            .chunks()
            .size();
    context.waitAndRun(
        WATCH_TICKS,
        () -> {
          final VaultRun run = sites.byKey(site.key()).orElseThrow().run();
          final int left =
              VaultRestores.of(world).jobs().stream()
                  .filter(job -> job.site() == site.key())
                  .findFirst()
                  .orElseThrow()
                  .chunks()
                  .size();
          sites.remove(site.key());
          context.assertTrue(left == walk, "A restore should not run through an alarm");
          context.assertTrue(
              run.clockStartedDay() == LONG_AGO, "No re-arm while a restore is open");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 200)
  public void aHeldPlaceDoesNotDelayTheReArmEvenAfterAnAlarm(TestContext context) {
    final ServerWorld world = context.getWorld();
    final VaultSite site = farSite(world, FAR_CHUNK + 60);
    final VaultSites sites = VaultSites.of(world);
    final UUID away = UUID.randomUUID();
    sites.put(
        site.withRun(
            VaultRun.quiet()
                .withClocksStarted(List.of(away), Set.of(), 0L, LONG_AGO)
                .withHeat(70, HeatBand.ALARM)
                .withLastInside(world.getTime() - HEAT_RESET_TICKS)
                .withHeldUntil(away, world.getTime() + LONG_HOLD)));
    TestWaits.when(
        context,
        180,
        () -> sites.byKey(site.key()).orElseThrow().run().shownOut().contains(away),
        "The re-arm should end the hold",
        () -> {
          final VaultRun run = sites.byKey(site.key()).orElseThrow().run();
          sites.remove(site.key());
          context.assertTrue(run.heldUntil().isEmpty(), "No place should be held");
          context.assertTrue(run.clocks().isEmpty(), "A new run should have no clocks");
          context.assertTrue(run.heat() == 0, "A new run should start quiet");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void anOpenRestoreSurvivesARestart(TestContext context) {
    final ServerWorld world = context.getWorld();
    final RestoreJob job =
        RestoreJob.over(77L, BlockBox.create(BlockPos.ORIGIN, new BlockPos(40, 1, 3)), true, true)
            .advanced();
    final VaultRestores restores = new VaultRestores();
    restores.start(job);
    final NbtCompound saved = restores.writeNbt(new NbtCompound(), world.getRegistryManager());
    final VaultRestores read = VaultRestores.read(saved, world.getRegistryManager());
    context.assertTrue(read.jobs().equals(List.of(job)), "The walk should resume where it stood");
    context.complete();
  }
}
