package com.grahambartley.heistcraft.frame;

import net.minecraft.util.math.BlockPos;

@FunctionalInterface
public interface OpeningSpace {

  boolean isOpen(BlockPos pos);
}
