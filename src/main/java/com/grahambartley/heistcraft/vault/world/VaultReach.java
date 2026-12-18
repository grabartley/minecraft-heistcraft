package com.grahambartley.heistcraft.vault.world;

import net.minecraft.util.math.BlockBox;

public final class VaultReach {

  private static final int REFERENCED_CHUNKS = 8;
  private static final int FEATURE_REACH_CHUNKS = 1;
  private static final int GUARDED_CHUNKS = REFERENCED_CHUNKS - FEATURE_REACH_CHUNKS;

  private VaultReach() {}

  public static boolean isGuarded(
      final BlockBox box, final int startChunkX, final int startChunkZ) {
    return Math.abs((box.getMinX() >> 4) - startChunkX) <= GUARDED_CHUNKS
        && Math.abs((box.getMaxX() >> 4) - startChunkX) <= GUARDED_CHUNKS
        && Math.abs((box.getMinZ() >> 4) - startChunkZ) <= GUARDED_CHUNKS
        && Math.abs((box.getMaxZ() >> 4) - startChunkZ) <= GUARDED_CHUNKS;
  }
}
