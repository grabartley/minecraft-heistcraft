package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.world.VaultFeatureGuard;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ChunkRegion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkRegion.class)
public abstract class ChunkRegionVaultGuardMixin {

  @Inject(
      method =
          "setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;II)Z",
      at = @At("HEAD"),
      cancellable = true)
  private void heistCraft$keepOutOfVaults(
      final BlockPos pos,
      final BlockState state,
      final int flags,
      final int maxUpdateDepth,
      final CallbackInfoReturnable<Boolean> info) {
    if (VaultFeatureGuard.refuses((ChunkRegion) (Object) this, pos)) {
      info.setReturnValue(false);
    }
  }
}
