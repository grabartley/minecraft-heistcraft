package com.grahambartley.heistcraft.wanted;

import net.minecraft.util.math.BlockPos;

final class WantedFade {

  static final long TICKS_PER_DAY = 24000L;
  static final double FAR_AWAY = 1000.0;

  private static final int WHEN_LYING_LOW = 2;

  private WantedFade() {}

  static long passed(final long worldTicks, final long dayTicks) {
    return Math.max(0L, Math.max(worldTicks, dayTicks));
  }

  static long faded(final long passed, final boolean lyingLow) {
    return lyingLow ? passed * WHEN_LYING_LOW : passed;
  }

  static boolean isFar(
      final BlockPos from, final double fromScale, final BlockPos to, final double toScale) {
    return Math.hypot(
            from.getX() * fromScale - to.getX() * toScale,
            from.getZ() * fromScale - to.getZ() * toScale)
        > FAR_AWAY;
  }
}
