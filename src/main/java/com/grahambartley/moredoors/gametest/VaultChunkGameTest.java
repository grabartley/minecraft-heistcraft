package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.vault.VaultType;
import com.grahambartley.moredoors.vault.heat.HeatBand;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.site.VaultRun;
import com.grahambartley.moredoors.vault.site.VaultSite;
import com.grahambartley.moredoors.vault.site.VaultSites;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class VaultChunkGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-chunks";
  private static final int FAR_CHUNK = 900_000;
  private static final int WATCH_TICKS = 45;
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
                new ChunkPos(chunk, FAR_CHUNK), VaultType.MINT, bounds, List.of(bounds), corner)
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
}
