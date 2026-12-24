package com.grahambartley.heistcraft.vault.disguise;

import com.grahambartley.shared.guns.api.FittedMods;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;

public final class ConcealedGuns {

  private static final Map<UUID, Set<ItemStack>> SHOWN = new HashMap<>();

  private ConcealedGuns() {}

  public static void register() {
    GunEvents.FIRED.register(
        shot -> {
          if (shot.shooter() instanceof ServerPlayerEntity player) {
            show(player, player.getStackInHand(shot.hand()));
          }
        });
    ServerTickEvents.END_WORLD_TICK.register(ConcealedGuns::tick);
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> SHOWN.remove(handler.player.getUuid()));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> SHOWN.clear());
  }

  public static boolean hides(final PlayerEntity player, final ItemStack gun) {
    return canHide(gun) && !GunShooting.aiming(player) && !isShown(player, gun);
  }

  private static boolean canHide(final ItemStack gun) {
    return FittedMods.list(gun).values().stream()
        .anyMatch(mod -> mod.isIn(DisguiseTags.CONCEALS_GUN));
  }

  private static boolean isShown(final PlayerEntity player, final ItemStack gun) {
    final Set<ItemStack> guns = SHOWN.get(player.getUuid());
    return guns != null && guns.contains(gun);
  }

  private static void show(final PlayerEntity player, final ItemStack gun) {
    if (canHide(gun)) {
      SHOWN
          .computeIfAbsent(
              player.getUuid(), id -> Collections.newSetFromMap(new IdentityHashMap<>()))
          .add(gun);
    }
  }

  private static void tick(final ServerWorld world) {
    for (final ServerPlayerEntity player : world.getPlayers()) {
      if (GunShooting.aiming(player)) {
        show(player, player.getMainHandStack());
      }
      SHOWN.computeIfPresent(
          player.getUuid(),
          (id, guns) -> {
            guns.removeIf(gun -> !isHeld(player, gun));
            return guns.isEmpty() ? null : guns;
          });
    }
  }

  private static boolean isHeld(final PlayerEntity player, final ItemStack gun) {
    return player.getStackInHand(Hand.MAIN_HAND) == gun
        || player.getStackInHand(Hand.OFF_HAND) == gun;
  }
}
