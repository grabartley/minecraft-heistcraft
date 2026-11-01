package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.network.VaultBandPayload;
import com.grahambartley.moredoors.vault.alarm.VaultBandSync;
import com.grahambartley.moredoors.vault.heat.HeatBand;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public final class VaultBandSyncGameTest implements FabricGameTest {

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
