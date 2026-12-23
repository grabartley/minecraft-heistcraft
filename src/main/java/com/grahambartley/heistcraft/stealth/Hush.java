package com.grahambartley.heistcraft.stealth;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.Entity;

public final class Hush {

  private static final Set<UUID> STILL = ConcurrentHashMap.newKeySet();
  private static final Set<UUID> MUTE = ConcurrentHashMap.newKeySet();

  private Hush() {}

  public static void still(final Entity entity) {
    STILL.add(entity.getUuid());
  }

  public static void mute(final Entity entity) {
    still(entity);
    MUTE.add(entity.getUuid());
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
