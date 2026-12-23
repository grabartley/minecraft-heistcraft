package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.jam.RedstoneJams;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = RedstoneWireBlock.class, priority = 1500)
public class JammedWireMixin {

  @ModifyReturnValue(method = "getReceivedRedstonePower", at = @At("RETURN"))
  private int heistcraft$carryNothingWhileJammed(
      final int power, final World world, final BlockPos pos) {
    return power > 0 && RedstoneJams.jammed(world, pos) ? 0 : power;
  }
}
