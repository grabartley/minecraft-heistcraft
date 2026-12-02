package com.grahambartley.heistcraft.hatch;

import com.grahambartley.heistcraft.block.entity.ModBlockEntities;
import com.grahambartley.heistcraft.block.entity.MovingDoorBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

public class HatchBlockEntity extends MovingDoorBlockEntity {

  public HatchBlockEntity(final BlockPos pos, final BlockState state) {
    super(ModBlockEntities.hatch(), pos, state);
  }
}
