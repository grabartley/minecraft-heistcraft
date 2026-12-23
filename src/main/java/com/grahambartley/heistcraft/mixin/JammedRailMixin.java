package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.jam.RedstoneJams;
import net.minecraft.block.BlockState;
import net.minecraft.block.PoweredRailBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PoweredRailBlock.class)
public class JammedRailMixin {

  @Inject(
      method =
          "isPoweredByOtherRails(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;ZI)Z",
      at = @At("HEAD"),
      cancellable = true)
  private void heistcraft$passNoPowerWhileJammed(
      final World world,
      final BlockPos pos,
      final BlockState state,
      final boolean forward,
      final int distance,
      final CallbackInfoReturnable<Boolean> cir) {
    if (RedstoneJams.jammed(world, pos)) {
      cir.setReturnValue(false);
    }
  }
}
