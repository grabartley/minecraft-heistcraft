package com.grahambartley.heistcraft.vault.seal;

import com.grahambartley.heistcraft.block.VaultDoorBlock;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public final class SealedVaultDoorBlock extends VaultDoorBlock {

  public SealedVaultDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    super(blockSetType, settings);
  }

  @Override
  protected boolean canPlaceAt(final BlockState state, final WorldView world, final BlockPos pos) {
    return true;
  }

  @Override
  protected boolean canPathfindThrough(final BlockState state, final NavigationType type) {
    return false;
  }
}
