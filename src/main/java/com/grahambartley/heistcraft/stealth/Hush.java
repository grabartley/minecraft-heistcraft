package com.grahambartley.heistcraft.stealth;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;

public final class Hush {

  private static final Set<UUID> STILL = ConcurrentHashMap.newKeySet();
  private static final Set<UUID> MUTE = ConcurrentHashMap.newKeySet();

  private static boolean leavingQuietly;

  private Hush() {}

  static void register() {
    ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> spawned(entity));
    ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> lift(entity));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> clear());
  }

  public static void still(final Entity entity) {
    STILL.add(entity.getUuid());
  }

  public static void mute(final Entity entity) {
    still(entity);
    MUTE.add(entity.getUuid());
  }

  public static void quietly(final Entity entity, final Runnable act) {
    final boolean hushed = STILL.add(entity.getUuid());
    final boolean nested = leavingQuietly;
    leavingQuietly = true;
    try {
      act.run();
    } finally {
      leavingQuietly = nested;
      if (hushed) {
        STILL.remove(entity.getUuid());
      }
    }
  }

  static void spawned(final Entity entity) {
    if (leavingQuietly && (entity instanceof ItemEntity || entity instanceof ExperienceOrbEntity)) {
      still(entity);
    }
  }

  public static void lift(final Entity entity) {
    STILL.remove(entity.getUuid());
    MUTE.remove(entity.getUuid());
  }

  public static void clear() {
    STILL.clear();
    MUTE.clear();
  }

  public static boolean shakesNothing(final Entity entity) {
    return !STILL.isEmpty() && STILL.contains(entity.getUuid()) || SleepDarts.isDart(entity);
  }

  public static boolean mutes(final Entity entity) {
    return !MUTE.isEmpty() && MUTE.contains(entity.getUuid());
  }
}
