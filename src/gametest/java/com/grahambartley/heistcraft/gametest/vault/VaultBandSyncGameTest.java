package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.network.VaultBandPayload;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.alarm.VaultBandSync;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.kit.gear.BreachingChargeEntity;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class VaultBandSyncGameTest implements FabricGameTest {

  private static final BlockPos INSIDE = new BlockPos(5, 1, 7);
  private static final List<Integer> RISES = new ArrayList<>();
  private static final List<HeatSource> SOURCES = new ArrayList<>();

  static {
    VaultEvents.HEAT_CHANGED.register(
        (world, site, source, rise) -> {
          RISES.add(rise);
          source.ifPresent(SOURCES::add);
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = "vault-heat-event", tickLimit = 20)
  public void aRiseReportsItsSizeAndCause(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    RISES.clear();
    SOURCES.clear();
    VaultHeat.add(context.getWorld(), rig.site(), HeatSource.TRIPWIRE.byNobody());
    context.assertTrue(RISES.equals(List.of(12)), "The rise should be the tripwire's heat");
    context.assertTrue(
        SOURCES.equals(List.of(HeatSource.TRIPWIRE)), "The cause should be the tripwire");
    VaultHeat.setHeat(context.getWorld(), rig.site(), rig.site().run().heat());
    context.assertTrue(RISES.size() == 1, "No change in heat should report nothing");
    rig.finish();
  }

  @GameTest(
      templateName = VaultTestRig.TEMPLATE,
      batchId = "vault-charge-event",
      tickLimit = BreachingChargeEntity.FUSE_TICKS + 20)
  public void aBreachingChargeIsNamedAsTheCause(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    SOURCES.clear();
    context
        .getWorld()
        .spawnEntity(
            BreachingChargeEntity.placedOn(
                context.getWorld(), context.getAbsolutePos(INSIDE.down()), Direction.UP, null));
    context.waitAndRun(
        BreachingChargeEntity.FUSE_TICKS + 1,
        () -> {
          context.assertTrue(
              SOURCES.equals(List.of(HeatSource.BREACHING_CHARGE)),
              "The cause should be the charge, got " + SOURCES);
          rig.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = "vault-band-death", tickLimit = 20)
  public void aDeadPlayerIsNoLongerToldOfTheAlarm(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ConnectedTestPlayer robber =
        ConnectedTestPlayer.join(context)
            .listeningTo(VaultBandPayload.ID)
            .inSurvival()
            .standingAt(context, INSIDE);
    robber.forgetReceived();
    VaultHeat.raiseToBand(
        context.getWorld(), rig.site(), HeatBand.STIRRING, HeatSource.TRIPWIRE.byNobody());
    context.assertTrue(
        robber.receivedBands().equals(List.of(HeatBand.STIRRING)),
        "A living player should be told, got " + robber.receivedBands());
    robber.forgetReceived();

    robber.player().kill();
    VaultHeat.raiseToBand(
        context.getWorld(), rig.site(), HeatBand.ALARM, HeatSource.TRIPWIRE.byNobody());

    context.assertTrue(
        rig.site().contains(robber.player().getBlockPos()), "The body should still lie inside");
    context.assertTrue(
        rig.site().run().band() == HeatBand.ALARM, "The alarm should ring after the death");
    context.assertFalse(
        robber.receivedBands().contains(HeatBand.ALARM),
        "A dead player should not be told, got " + robber.receivedBands());
    rig.finish(robber.player());
  }

  @GameTest(templateName = LockTestSupport.FRAME_TEMPLATE, tickLimit = 20)
  public void aPlayerWithoutTheModIsNeverSentTheBand(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    context.assertFalse(
        ServerPlayNetworking.canSend(player, VaultBandPayload.ID), "This player has no channel");
    VaultBandSync.send(player, HeatBand.ALARM);
    VaultBandSync.left(player);
    context.assertFalse(player.isDisconnected(), "The player should stay connected");
    context.complete();
  }
}
