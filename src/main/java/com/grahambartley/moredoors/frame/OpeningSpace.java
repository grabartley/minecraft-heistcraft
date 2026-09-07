package com.grahambartley.moredoors.frame;

import net.minecraft.util.math.BlockPos;

@FunctionalInterface
public interface OpeningSpace {

  boolean isOpen(BlockPos pos);
}
