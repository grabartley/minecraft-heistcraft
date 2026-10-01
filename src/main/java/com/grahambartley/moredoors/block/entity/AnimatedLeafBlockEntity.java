package com.grahambartley.moredoors.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

public class AnimatedLeafBlockEntity extends MovingDoorBlockEntity {

  public AnimatedLeafBlockEntity(final BlockPos pos, final BlockState state) {
    super(ModBlockEntities.animatedLeaf(), pos, state);
  }
}
