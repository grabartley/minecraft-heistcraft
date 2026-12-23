package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.jam.RedstoneJams;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.RedstoneView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RedstoneView.class)
public interface JammedConductorMixin {

  @ModifyReturnValue(
      method =
          "getEmittedRedstonePower(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)I",
      at = @At("RETURN"))
  private int heistcraft$cutPowerThroughBlocks(
      final int power, final BlockPos pos, final Direction direction) {
    return heistcraft$cut(power, pos, direction);
  }

  @ModifyReturnValue(
      method =
          "getEmittedRedstonePower(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;Z)I",
      at = @At("RETURN"))
  private int heistcraft$cutPowerIntoGateSides(
      final int power, final BlockPos pos, final Direction direction, final boolean onlyGates) {
    return heistcraft$cut(power, pos, direction);
  }

  private int heistcraft$cut(final int power, final BlockPos pos, final Direction direction) {
    final RedstoneView view = (RedstoneView) this;
    return power > 0
            && (RedstoneJams.jammed(view, pos)
                || RedstoneJams.jammed(view, pos.offset(direction.getOpposite())))
        ? 0
        : power;
  }
}
