package com.grahambartley.heistcraft.stun;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.movement.SpeedModifiers;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public final class Pins {

  public static final double BOSS_SPEED = 0.5;
  private static final int SLOWNESS_VII = 6;
  private static final Identifier NETTED = Identifier.of(HeistCraft.MOD_ID, "netted");

  private static volatile EntityClock pinnedUntil;

  private Pins() {}

  public static synchronized void register() {
    if (pinnedUntil != null) {
      return;
    }
    pinnedUntil = EntityClock.register("pinned_until");
    ServerTickEvents.END_SERVER_TICK.register(
        server -> server.getPlayerManager().getPlayerList().forEach(Pins::showHeld));
  }

  public static void pin(final LivingEntity target, final int ticks) {
    if (pinnedUntil == null) {
      throw new IllegalStateException("Pins are not registered yet");
    }
    pinnedUntil.run(target, ticks);
    if (Stuns.isBoss(target)) {
      return;
    }
    target.stopRiding();
    target.removeAllPassengers();
    target.setVelocity(0.0, Math.min(0.0, target.getVelocity().y), 0.0);
    target.velocityModified = true;
    if (target instanceof ServerPlayerEntity player) {
      player.setSprinting(false);
      player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, ticks, SLOWNESS_VII));
      showHeld(player);
    }
  }

  public static boolean isPinned(final Entity entity) {
    return pinnedUntil != null && pinnedUntil.running(entity);
  }

  public static boolean holds(final Entity entity) {
    return isPinned(entity) && !Stuns.isBoss(entity);
  }

  public static boolean isHeldStill(final PlayerEntity player) {
    return SpeedModifiers.has(player, NETTED);
  }

  public static Vec3d slowed(final Entity entity, final Vec3d movement) {
    return isPinned(entity) && Stuns.isBoss(entity)
        ? movement.multiply(BOSS_SPEED, 1.0, BOSS_SPEED)
        : movement;
  }

  private static void showHeld(final ServerPlayerEntity player) {
    final boolean pinned = isPinned(player);
    if (pinned && !isHeldStill(player)) {
      SpeedModifiers.mark(player, NETTED);
    } else if (!pinned && isHeldStill(player)) {
      SpeedModifiers.clear(player, NETTED);
    }
  }
}
