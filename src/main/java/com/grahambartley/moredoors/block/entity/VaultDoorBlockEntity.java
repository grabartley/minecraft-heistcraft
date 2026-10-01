package com.grahambartley.moredoors.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

public class VaultDoorBlockEntity extends MovingDoorBlockEntity {

  public VaultDoorBlockEntity(final BlockPos pos, final BlockState state) {
    super(ModBlockEntities.vaultDoor(), pos, state);
  }
}
