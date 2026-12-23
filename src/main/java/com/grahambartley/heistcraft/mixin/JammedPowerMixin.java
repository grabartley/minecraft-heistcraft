package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.jam.RedstoneJams;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.block.AbstractBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractBlock.AbstractBlockState.class)
public class JammedPowerMixin {

  @ModifyReturnValue(
      method = {"getWeakRedstonePower", "getStrongRedstonePower"},
      at = @At("RETURN"))
  private int heistcraft$cutJammedPower(
      final int power, final BlockView world, final BlockPos pos, final Direction direction) {
    return power > 0
            && (RedstoneJams.jammed(world, pos)
                || RedstoneJams.jammed(world, pos.offset(direction.getOpposite())))
        ? 0
        : power;
  }
}
