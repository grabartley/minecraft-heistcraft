package com.grahambartley.moredoors.vault.seal;

import com.grahambartley.moredoors.block.VaultDoorBlock;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ai.pathing.NavigationType;

public final class SealedVaultDoorBlock extends VaultDoorBlock {

  public SealedVaultDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    super(blockSetType, settings);
  }

  @Override
  protected boolean canPathfindThrough(final BlockState state, final NavigationType type) {
    return false;
  }
}
