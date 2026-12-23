package com.grahambartley.heistcraft.downed;

import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.network.DownedPayload;
import com.grahambartley.heistcraft.network.ReviveHoldPayload;
import com.grahambartley.heistcraft.stealth.Garrotting;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;

public final class Reviving {

  private static final double REACH_MARGIN = 1.0;
  private static final ReviveHolds HOLDS = new ReviveHolds();

  private Reviving() {}

  static void register() {
    ServerPlayNetworking.registerGlobalReceiver(
        ReviveHoldPayload.ID, (payload, context) -> hold(context.player(), payload.target()));
    DownedLimits.first(
        UseEntityCallback.EVENT,
        (player, world, hand, entity, hit) ->
            player instanceof ServerPlayerEntity reviver
                    && entity instanceof ServerPlayerEntity target
                    && mayRevive(reviver, target)
                ? ActionResult.SUCCESS
                : ActionResult.PASS);
    ServerTickEvents.END_SERVER_TICK.register(Reviving::tick);
    ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> stop(handler.getPlayer()));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> HOLDS.clear());
  }

  public static void hold(final ServerPlayerEntity reviver, final int targetId) {
    final Entity target = reviver.getServerWorld().getEntityById(targetId);
    if (!(target instanceof ServerPlayerEntity downed) || !mayRevive(reviver, downed)) {
      stop(reviver);
      return;
    }
    if (HOLDS
        .by(reviver.getUuid())
        .filter(hold -> !hold.target().equals(downed.getUuid()))
        .isPresent()) {
      stop(reviver);
    }
    if (HOLDS.start(reviver.getUuid(), downed.getUuid())) {
      Downed.show(reviver);
      Downed.show(downed);
    }
  }

  static void stop(final ServerPlayerEntity reviver) {
    HOLDS
        .stop(reviver.getUuid())
        .ifPresent(
            hold -> {
              Downed.show(reviver);
              final ServerPlayerEntity target = online(reviver.getServer(), hold.target());
              if (target != null) {
                Downed.show(target);
              }
            });
  }

  static void stopAllOn(final ServerPlayerEntity target) {
    for (final ReviveHolds.Hold hold : HOLDS.all()) {
      if (hold.target().equals(target.getUuid())) {
        HOLDS.stop(hold.reviver());
        final ServerPlayerEntity reviver = online(target.getServer(), hold.reviver());
        if (reviver != null) {
          Downed.show(reviver);
        }
      }
    }
  }

  static DownedPayload view(final ServerPlayerEntity viewer) {
    final MinecraftServer server = viewer.getServer();
    final Optional<BleedOut> bleed = Downed.bleeding(viewer);
    final Optional<ReviveHolds.Hold> hold =
        bleed.isPresent() ? HOLDS.closestToReviving(viewer.getUuid()) : HOLDS.by(viewer.getUuid());
    final ServerPlayerEntity other =
        hold.map(held -> online(server, bleed.isPresent() ? held.reviver() : held.target()))
            .orElse(null);
    return new DownedPayload(
        bleed.map(BleedOut::left).orElse(0),
        bleed.map(BleedOut::total).orElse(0),
        hold.map(ReviveHolds.Hold::ticks).orElse(0),
        other == null ? "" : other.getGameProfile().getName());
  }

  private static void tick(final MinecraftServer server) {
    for (final ReviveHolds.Hold hold : HOLDS.all()) {
      final ServerPlayerEntity reviver = online(server, hold.reviver());
      final ServerPlayerEntity target = online(server, hold.target());
      if (reviver == null) {
        HOLDS.stop(hold.reviver());
      } else if (target == null || !mayRevive(reviver, target)) {
        stop(reviver);
      } else if (HOLDS.advance(hold).done()) {
        Downed.revive(target);
      }
    }
  }

  private static boolean mayRevive(
      final ServerPlayerEntity reviver, final ServerPlayerEntity target) {
    return reviver != target
        && reviver.isAlive()
        && !reviver.isSpectator()
        && !Downed.isDown(reviver)
        && !BodyCarrying.isCarrying(reviver)
        && !Garrotting.isHeldStill(reviver)
        && Downed.isDown(target)
        && target.isAlive()
        && reviver.getWorld() == target.getWorld()
        && Crews.of(reviver.getServer())
            .roster()
            .membersWith(reviver.getUuid())
            .contains(target.getUuid())
        && reviver.canInteractWithEntity(target, REACH_MARGIN)
        && reviver.canSee(target);
  }

  private static ServerPlayerEntity online(final MinecraftServer server, final UUID player) {
    return server.getPlayerManager().getPlayer(player);
  }
}
