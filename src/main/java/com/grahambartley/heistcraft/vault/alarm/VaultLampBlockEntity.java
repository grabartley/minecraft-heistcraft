package com.grahambartley.heistcraft.vault.alarm;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

public final class VaultLampBlockEntity extends BlockEntity {

  public VaultLampBlockEntity(final BlockPos pos, final BlockState state) {
    super(VaultAlarmBlocks.lampEntity(), pos, state);
  }
}
