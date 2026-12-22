package com.grahambartley.heistcraft.lock;

import net.minecraft.block.BlockState;

public interface SealedLock {

  static boolean on(final BlockState state) {
    return state.getBlock() instanceof SealedLock;
  }
}
