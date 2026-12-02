package com.grahambartley.heistcraft.vault.world;

import net.minecraft.block.BlockState;

final class VaultFill {

  private static final int DEEPEST = 64;

  private VaultFill() {}

  static boolean canFill(final BlockState state) {
    return state.isAir() || state.isReplaceable() || !state.getFluidState().isEmpty();
  }

  static int lowest(final int bottomY, final int fromY) {
    return Math.max(bottomY, fromY - DEEPEST);
  }
}
