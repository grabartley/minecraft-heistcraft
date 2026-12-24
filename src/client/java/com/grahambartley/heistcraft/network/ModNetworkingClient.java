package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraftClient;
import com.grahambartley.heistcraft.client.camouflage.CamouflageRebuilds;
import com.grahambartley.heistcraft.client.crew.CrewClient;
import com.grahambartley.heistcraft.client.glass.GlassCutView;
import com.grahambartley.heistcraft.client.gui.downed.DownedHud;
import com.grahambartley.heistcraft.client.gui.heat.VaultHeatHud;
import com.grahambartley.heistcraft.client.gui.plan.PlanScreen;
import com.grahambartley.heistcraft.client.gui.wanted.WantedHud;
import com.grahambartley.heistcraft.client.heist.LatestHeist;
import com.grahambartley.heistcraft.client.plan.MarkedGuards;
import com.grahambartley.heistcraft.client.pocket.PocketHold;
import com.grahambartley.heistcraft.client.render.siren.VaultSiren;
import com.grahambartley.heistcraft.client.sound.ClientSoundPlayer;
import com.grahambartley.heistcraft.menu.LockpickingScreenHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ModNetworkingClient {

  private ModNetworkingClient() {}

  public static void register() {
    ClientPlayNetworking.registerGlobalReceiver(
        SyncServerConfigPayload.ID,
        (payload, context) -> HeistCraftClient.serverConfig().receive(payload.config()));
    ClientPlayNetworking.registerGlobalReceiver(
        DoorLockSyncPayload.ID,
        (payload, context) ->
            HeistCraftClient.doorLocks().receive(payload.replacesEverything(), payload.entries()));
    ClientPlayNetworking.registerGlobalReceiver(
        CamouflageSyncPayload.ID,
        (payload, context) ->
            CamouflageRebuilds.rebuild(
                context.client().world,
                HeistCraftClient.camouflage()
                    .receive(payload.replacesEverything(), payload.entries())));
    ClientPlayNetworking.registerGlobalReceiver(
        PickingSyncPayload.ID,
        (payload, context) -> HeistCraftClient.picking().receive(payload.pickers()));
    ClientPlayNetworking.registerGlobalReceiver(
        PickFeelPayload.ID,
        (payload, context) -> {
          if (context.player().currentScreenHandler instanceof LockpickingScreenHandler handler) {
            handler.reportFeel(payload.turn(), payload.strain(), payload.stuck(), payload.finish());
          }
        });
    ClientPlayNetworking.registerGlobalReceiver(
        VaultBandPayload.ID, (payload, context) -> VaultSiren.receive(payload.band()));
    ClientPlayNetworking.registerGlobalReceiver(
        VaultHeatPayload.ID, (payload, context) -> VaultHeatHud.receive(payload));
    ClientPlayNetworking.registerGlobalReceiver(
        CoverPayload.ID, (payload, context) -> VaultHeatHud.receiveCover(payload));
    ClientPlayNetworking.registerGlobalReceiver(
        HeistResultPayload.ID, (payload, context) -> LatestHeist.receive(payload));
    ClientPlayNetworking.registerGlobalReceiver(
        WantedLevelPayload.ID, (payload, context) -> WantedHud.receive(payload));
    ClientPlayNetworking.registerGlobalReceiver(
        DownedPayload.ID, (payload, context) -> DownedHud.receive(payload));
    ClientPlayNetworking.registerGlobalReceiver(
        PocketProgressPayload.ID, (payload, context) -> PocketHold.receive(payload));
    ClientPlayNetworking.registerGlobalReceiver(
        GlassCutPayload.ID, (payload, context) -> GlassCutView.receive(payload));
    ClientPlayNetworking.registerGlobalReceiver(
        CrewSyncPayload.ID, (payload, context) -> CrewClient.receive(payload));
    ClientPlayNetworking.registerGlobalReceiver(
        PlanSheetPayload.ID,
        (payload, context) -> context.client().setScreen(new PlanScreen(payload.sheet())));
    ClientPlayNetworking.registerGlobalReceiver(
        PlanAnswerPayload.ID,
        (payload, context) -> {
          if (context.client().currentScreen instanceof PlanScreen screen) {
            screen.answered(payload.refusal());
          }
        });
    ClientPlayNetworking.registerGlobalReceiver(
        GuardMarksPayload.ID, (payload, context) -> MarkedGuards.receive(payload));
    ClientPlayNetworking.registerGlobalReceiver(
        RangedSoundPayload.ID,
        (payload, context) -> ClientSoundPlayer.of(context.client()).playRanged(payload));
    ClientPlayConnectionEvents.DISCONNECT.register(
        (handler, client) -> {
          HeistCraftClient.serverConfig().clear();
          HeistCraftClient.doorLocks().clear();
          HeistCraftClient.camouflage().clear();
          HeistCraftClient.picking().clear();
          LatestHeist.clear();
        });
  }
}
