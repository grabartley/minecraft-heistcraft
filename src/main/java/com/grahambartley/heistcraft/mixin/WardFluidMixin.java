package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.seal.VaultWards;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FlowableFluid.class)
public class WardFluidMixin {

  @Inject(method = "flow", at = @At("HEAD"), cancellable = true)
  private void heistCraft$stayInTheWard(
      final WorldAccess world,
      final BlockPos pos,
      final BlockState state,
      final Direction direction,
      final FluidState fluidState,
      final CallbackInfo info) {
    if (world instanceof ServerWorld server
        && VaultWards.holdsFluid(
            server, pos.offset(direction.getOpposite()), pos, fluidState.isIn(FluidTags.LAVA))) {
      info.cancel();
    }
  }
}
