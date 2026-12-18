package com.grahambartley.heistcraft.vault.world;

import net.minecraft.util.math.BlockBox;

public final class VaultReach {

  public static final int REFERENCED_CHUNKS = 8;
  private static final int FEATURE_REACH_CHUNKS = 1;

  private VaultReach() {}

  public static boolean isReferenced(
      final BlockBox box, final int startChunkX, final int startChunkZ) {
    return within(box, startChunkX, startChunkZ, 0);
  }

  public static boolean isGuarded(
      final BlockBox box, final int startChunkX, final int startChunkZ) {
    return within(box, startChunkX, startChunkZ, FEATURE_REACH_CHUNKS);
  }

  private static boolean within(
      final BlockBox box, final int startChunkX, final int startChunkZ, final int margin) {
    final int limit = REFERENCED_CHUNKS - margin;
    return Math.abs((box.getMinX() >> 4) - startChunkX) <= limit
        && Math.abs((box.getMaxX() >> 4) - startChunkX) <= limit
        && Math.abs((box.getMinZ() >> 4) - startChunkZ) <= limit
        && Math.abs((box.getMaxZ() >> 4) - startChunkZ) <= limit;
  }
}
