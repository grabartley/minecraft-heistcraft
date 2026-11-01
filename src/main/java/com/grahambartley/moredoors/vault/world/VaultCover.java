package com.grahambartley.moredoors.vault.world;

import net.minecraft.util.math.BlockBox;

public final class VaultCover {

  private static final int SKIRT = 2;

  private VaultCover() {}

  public static BlockBox footprint(final BlockBox room) {
    return room.expand(SKIRT, 0, SKIRT);
  }

  public static int top(final BlockBox room, final int cover) {
    return room.getMaxY() + cover;
  }
}
