package com.grahambartley.heistcraft.block;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.explosion.Explosion;

public final class OneBurstOneToggle {

  private static final Map<Explosion, Set<BlockPos>> TOGGLED =
      Collections.synchronizedMap(new WeakHashMap<>());
  private static final ThreadLocal<Explosion> BURST = new ThreadLocal<>();

  private OneBurstOneToggle() {}

  public static void during(final Explosion explosion, final Runnable action) {
    BURST.set(explosion);
    try {
      action.run();
    } finally {
      BURST.remove();
    }
  }

  public static boolean claims(final BlockPos door) {
    final Explosion burst = BURST.get();
    return burst == null
        || TOGGLED.computeIfAbsent(burst, ignored -> new HashSet<>()).add(door.toImmutable());
  }
}
