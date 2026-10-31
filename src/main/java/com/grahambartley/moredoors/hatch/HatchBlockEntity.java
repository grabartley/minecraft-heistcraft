package com.grahambartley.moredoors.hatch;

import com.grahambartley.moredoors.block.entity.ModBlockEntities;
import com.grahambartley.moredoors.block.entity.MovingDoorBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

public class HatchBlockEntity extends MovingDoorBlockEntity {

  public HatchBlockEntity(final BlockPos pos, final BlockState state) {
    super(ModBlockEntities.hatch(), pos, state);
  }
}
