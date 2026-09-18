package com.grahambartley.moredoors.mixin;

import com.grahambartley.moredoors.door.DoorOperationGates;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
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
    if (open && moreDoors$isShut(world, pos)) {
      info.cancel();
    }
  }

  @WrapOperation(
      method = "neighborUpdate",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)Z"))
  private boolean moreDoors$powerALockedDoorWithoutOpeningIt(
      final World world,
      final BlockPos pos,
      final BlockState powered,
      final int flags,
      final Operation<Boolean> original) {
    if (powered.get(DoorBlock.OPEN) && moreDoors$isShut(world, pos)) {
      return original.call(world, pos, powered.with(DoorBlock.OPEN, false), flags);
    }
    return original.call(world, pos, powered, flags);
  }

  @WrapOperation(
      method = "neighborUpdate",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/block/DoorBlock;playOpenCloseSound(Lnet/minecraft/entity/Entity;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Z)V"))
  private void moreDoors$keepALockedDoorQuiet(
      final DoorBlock door,
      final Entity entity,
      final World world,
      final BlockPos pos,
      final boolean open,
      final Operation<Void> original) {
    if (open && moreDoors$isShut(world, pos)) {
      return;
    }
    original.call(door, entity, world, pos, open);
  }

  private static boolean moreDoors$isShut(final World world, final BlockPos pos) {
    return world instanceof ServerWorld serverWorld
        && !DoorOperationGates.shared().allowsOpening(serverWorld, pos);
  }
}
