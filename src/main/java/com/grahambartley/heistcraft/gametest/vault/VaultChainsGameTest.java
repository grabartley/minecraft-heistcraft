package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.vault.enemy.AuditorEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.failsafe.FloorDrop;
import com.grahambartley.heistcraft.vault.failsafe.TreasuryChains;
import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class VaultChainsGameTest implements FabricGameTest {

  private static final String BATCH = "vault-chains";
  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LIMIT = 300;
  private static final int ALL_CHAINS = 8;
  private static final int START_Y = 90;
  private static final int FAR = 7000;
  private static final int READ_TICKS = 25;
  private static final int FORCED_REACH = 2;

  private static VaultStructureRig treasury(final TestContext context, final int row) {
    return VaultStructureRig.build(
        context.getWorld(),
        "black_treasury",
        "vault/black_treasury/gatehouse",
        new ChunkPos(FAR, FAR + row * 40),
        START_Y,
        1L);
  }

  private static void keepTicking(
      final ServerWorld world, final ChunkPos middle, final boolean forced) {
    for (int x = -FORCED_REACH; x <= FORCED_REACH; x++) {
      for (int z = -FORCED_REACH; z <= FORCED_REACH; z++) {
        world.setChunkForced(middle.x + x, middle.z + z, forced);
      }
    }
  }

  private static void restoreFloors(final ServerWorld world, final VaultSite site) {
    SiteChunks.of(site.bounds())
        .forEach(chunk -> FloorDrop.restoreIn(world, site, new ChunkPos(chunk)));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void chainsGoOneAtATimeAndComeBackWhenTheRoomRestores(TestContext context) {
    final ServerWorld world = context.getWorld();
    final VaultStructureRig rig = treasury(context, 0);
    final VaultSite site = rig.adoptAll();
    context.assertTrue(TreasuryChains.standing(world, site) == ALL_CHAINS, "All chains stand");
    TreasuryChains.cutNextIfDue(world, site, 3);
    context.assertTrue(TreasuryChains.standing(world, site) == ALL_CHAINS - 1, "One cut per call");
    TreasuryChains.cutNextIfDue(world, site, 1);
    context.assertTrue(
        TreasuryChains.standing(world, site) == ALL_CHAINS - 1, "A cut waits until it is due");
    restoreFloors(world, site);
    context.assertTrue(TreasuryChains.standing(world, site) == ALL_CHAINS, "Restore rehangs them");
    rig.remove();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theAuditorsLastPhaseCutsAChainAndDeathCutsTheRest(TestContext context) {
    final ServerWorld world = context.getWorld();
    final VaultStructureRig rig = treasury(context, 1);
    final VaultSite site = rig.adoptAll();
    final BlockPos post = site.fixtures(VaultFixture.BOSS_POST).getFirst();
    final ChunkPos middle = new ChunkPos(post);
    keepTicking(world, middle, true);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, BlockPos.ORIGIN.up())
            .player();
    player.refreshPositionAndAngles(post.north(6), 0.0f, 0.0f);
    final AuditorEntity auditor = VaultEnemies.AUDITOR.create(world);
    auditor.refreshPositionAndAngles(post, 0.0f, 0.0f);
    auditor.initialize(world, world.getLocalDifficulty(post), SpawnReason.STRUCTURE, null);
    auditor.stationAt(site, post);
    world.spawnEntity(auditor);
    auditor.setHealth(auditor.getMaxHealth() * 0.9f);
    context.waitAndRun(
        READ_TICKS,
        () -> {
          context.assertTrue(
              TreasuryChains.standing(world, rig.site()) == ALL_CHAINS,
              "No chain goes before the last phase");
          auditor.setHealth(auditor.getMaxHealth() * 0.3f);
          context.waitAndRun(
              READ_TICKS,
              () -> {
                final int standing = TreasuryChains.standing(world, rig.site());
                context.assertTrue(standing < ALL_CHAINS, "The last phase should cut a chain");
                context.assertTrue(standing >= ALL_CHAINS - 2, "They go one by one: " + standing);
                auditor.kill();
                context.waitAndRun(
                    2,
                    () -> {
                      context.assertTrue(
                          TreasuryChains.standing(world, rig.site()) == 0, "Death cuts the rest");
                      restoreFloors(world, rig.site());
                      keepTicking(world, middle, false);
                      rig.remove();
                      ConnectedTestPlayer.finish(context, player);
                    });
              });
        });
  }
}
