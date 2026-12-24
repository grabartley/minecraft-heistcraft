package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.stationed;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.AuditorEntity;
import com.grahambartley.heistcraft.vault.enemy.AuditorPhase;
import com.grahambartley.heistcraft.vault.enemy.AuditorScaling;
import com.grahambartley.heistcraft.vault.enemy.StolenGoods;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class AuditorGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-auditor";
  private static final int LIMIT = 120;
  private static final int STOLEN = 100;
  private static final BlockPos BOSS = new BlockPos(4, 1, 1);
  private static final BlockPos FIRST = new BlockPos(1, 1, 3);
  private static final BlockPos SECOND = new BlockPos(7, 1, 3);
  private static final Map<UUID, Integer> CARRIED = new ConcurrentHashMap<>();
  private static final List<UUID> DEFEATED = new ArrayList<>();
  private static boolean listening;

  @BeforeBatch(batchId = BATCH)
  public void readCarriedGoods(final ServerWorld world) {
    StolenGoods.install(player -> CARRIED.getOrDefault(player.getUuid(), 0));
    if (!listening) {
      listening = true;
      VaultEvents.AUDITOR_DEFEATED.register(
          (defeatedIn, site, player) -> DEFEATED.add(player.getUuid()));
    }
  }

  @AfterBatch(batchId = BATCH)
  public void readNothing(final ServerWorld world) {
    StolenGoods.install(player -> 0);
    CARRIED.clear();
  }

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.BLACK_TREASURY, LockMetal.NETHERITE);
  }

  private static ServerPlayerEntity survivor(final TestContext context, final BlockPos pos) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, pos).player();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBossBarShowsToEveryPlayerInRange(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity first = survivor(context, FIRST);
    final ServerPlayerEntity second = survivor(context, SECOND);
    final AuditorEntity auditor = stationed(context, rig, VaultEnemies.AUDITOR, BOSS);
    when(
        context,
        60,
        () -> auditor.isShownTo(first) && auditor.isShownTo(second),
        "Both players should see the boss bar",
        () -> rig.finish(first, second));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theAuditorScalesToWhatOnePlayerCarries(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, FIRST);
    CARRIED.put(player.getUuid(), STOLEN);
    final AuditorEntity auditor = stationed(context, rig, VaultEnemies.AUDITOR, BOSS);
    final double expected = AuditorScaling.BASE_HEALTH + AuditorScaling.bonusHealth(STOLEN, 1);
    when(
        context,
        40,
        () -> Math.abs(auditor.getMaxHealth() - expected) < 0.5,
        "Health should follow the stolen goods",
        () -> {
          context.assertTrue(
              Math.abs(auditor.getHealth() - expected) < 0.5,
              "An untouched Auditor should stay at full health");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theAuditorScalesToAParty(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity first = survivor(context, FIRST);
    final ServerPlayerEntity second = survivor(context, SECOND);
    CARRIED.put(first.getUuid(), STOLEN / 2);
    CARRIED.put(second.getUuid(), STOLEN / 2);
    final AuditorEntity auditor = stationed(context, rig, VaultEnemies.AUDITOR, BOSS);
    final double expected = AuditorScaling.BASE_HEALTH + AuditorScaling.bonusHealth(STOLEN, 2);
    when(
        context,
        40,
        () -> Math.abs(auditor.getMaxHealth() - expected) < 0.5,
        "Health should add up what the whole party carries",
        () -> rig.finish(first, second));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void losingHealthRaisesHeatThroughThePhases(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, FIRST);
    final AuditorEntity auditor = stationed(context, rig, VaultEnemies.AUDITOR, BOSS);
    context.waitAndRun(
        25,
        () -> {
          auditor.body().hurtBy(player.getUuid());
          auditor.setHealth(auditor.getMaxHealth() * 0.5f);
          when(
              context,
              30,
              () -> auditor.phase() == AuditorPhase.PENALTIES,
              "Half health should start the penalties",
              () -> {
                context.assertTrue(
                    rig.site().run().band().atLeast(HeatBand.ALARM), "Penalties raise the alarm");
                context.assertEquals(
                    Optional.of(player.getUuid()), rig.site().run().heatRaisedBy(), "who did it");
                auditor.setHealth(auditor.getMaxHealth() * 0.2f);
                when(
                    context,
                    30,
                    () -> auditor.phase() == AuditorPhase.FORECLOSURE,
                    "Low health should start the foreclosure",
                    () -> {
                      context.assertTrue(
                          rig.site().run().band() == HeatBand.FAILSAFE,
                          "The foreclosure should start the Treasury failsafe");
                      context.assertTrue(
                          rig.site().run().failsafeRunning(), "The failsafe clock should run");
                      rig.finish(player);
                    });
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void defeatIsCreditedOnceToEveryoneInTheFight(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity first = survivor(context, FIRST);
    final ServerPlayerEntity second = survivor(context, SECOND);
    final AuditorEntity auditor = stationed(context, rig, VaultEnemies.AUDITOR, BOSS);
    auditor.kill();
    context.waitAndRun(
        2,
        () -> {
          context.assertTrue(
              DEFEATED.stream().filter(first.getUuid()::equals).count() == 1,
              "The first player should be credited once");
          context.assertTrue(
              DEFEATED.stream().filter(second.getUuid()::equals).count() == 1,
              "The second player should be credited once");
          rig.finish(first, second);
        });
  }
}
