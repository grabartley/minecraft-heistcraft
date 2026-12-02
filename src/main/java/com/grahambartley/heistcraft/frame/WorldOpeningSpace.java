package com.grahambartley.heistcraft.frame;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public final class WorldOpeningSpace implements OpeningSpace {

  private final BlockView view;

  public WorldOpeningSpace(final BlockView view) {
    this.view = view;
  }

  @Override
  public boolean isOpen(final BlockPos pos) {
    return view.getBlockState(pos).isReplaceable();
  }
}
