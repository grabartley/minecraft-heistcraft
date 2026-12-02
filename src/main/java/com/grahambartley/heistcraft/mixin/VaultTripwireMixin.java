package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.heat.VaultTripwireHeat;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.block.TripwireBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TripwireBlock.class)
public class VaultTripwireMixin {

  @WrapOperation(
      method = "updatePowered",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)Z"))
  private boolean heistCraft$heatFromATrippedWire(
      final World world,
      final BlockPos pos,
      final BlockState state,
      final int flags,
      final Operation<Boolean> original) {
    if (state.get(TripwireBlock.POWERED) && world instanceof ServerWorld server) {
      VaultTripwireHeat.tripped(server, pos);
    }
    return original.call(world, pos, state, flags);
  }
}
