package com.grahambartley.heistcraft.vault.world;

import net.minecraft.util.math.BlockBox;

public final class VaultReach {

  public static final int REFERENCED_CHUNKS = 8;

  private VaultReach() {}

  public static BlockBox reachingApproaches(final BlockBox box) {
    return box.expand(VaultApproach.LENGTH, 0, VaultApproach.LENGTH);
  }

  public static boolean isReferenced(
      final BlockBox box, final int startChunkX, final int startChunkZ) {
    return Math.abs((box.getMinX() >> 4) - startChunkX) <= REFERENCED_CHUNKS
        && Math.abs((box.getMaxX() >> 4) - startChunkX) <= REFERENCED_CHUNKS
        && Math.abs((box.getMinZ() >> 4) - startChunkZ) <= REFERENCED_CHUNKS
        && Math.abs((box.getMaxZ() >> 4) - startChunkZ) <= REFERENCED_CHUNKS;
  }
}
