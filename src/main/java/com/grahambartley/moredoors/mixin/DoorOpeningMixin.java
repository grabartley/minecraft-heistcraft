package com.grahambartley.moredoors.mixin;

import com.grahambartley.moredoors.door.DoorOperationGates;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DoorBlock.class)
public class DoorOpeningMixin {

  @Inject(method = "setOpen", at = @At("HEAD"), cancellable = true)
  private void moreDoors$refuseOpeningALockedDoor(
      final Entity entity,
      final World world,
      final BlockState state,
      final BlockPos pos,
      final boolean open,
      final CallbackInfo info) {
    if (open
        && world instanceof ServerWorld serverWorld
        && !DoorOperationGates.shared().allowsOpening(serverWorld, pos)) {
      info.cancel();
    }
  }

  @Inject(method = "neighborUpdate", at = @At("HEAD"), cancellable = true)
  private void moreDoors$refusePoweringALockedDoorOpen(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final Block sourceBlock,
      final BlockPos sourcePos,
      final boolean notify,
      final CallbackInfo info) {
    if (!state.get(DoorBlock.OPEN)
        && world instanceof ServerWorld serverWorld
        && !DoorOperationGates.shared().allowsOpening(serverWorld, pos)) {
      info.cancel();
    }
  }
}
