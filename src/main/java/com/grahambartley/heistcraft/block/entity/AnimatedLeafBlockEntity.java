package com.grahambartley.heistcraft.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;

public class AnimatedLeafBlockEntity extends MovingDoorBlockEntity {

  public AnimatedLeafBlockEntity(final BlockPos pos, final BlockState state) {
    this(ModBlockEntities.animatedLeaf(), pos, state);
  }

  protected AnimatedLeafBlockEntity(
      final BlockEntityType<? extends AnimatedLeafBlockEntity> type,
      final BlockPos pos,
      final BlockState state) {
    super(type, pos, state);
  }
}
