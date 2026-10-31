package com.grahambartley.moredoors.mixin;

import com.grahambartley.moredoors.door.DoorOperationGates;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TrapdoorBlock.class)
public class TrapdoorOpeningMixin {

  @Inject(method = "flip", at = @At("HEAD"), cancellable = true)
  private void moreDoors$refuseOpeningALockedTrapdoor(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final PlayerEntity player,
      final CallbackInfo info) {
    if (moreDoors$wouldOpen(world, pos, !state.get(TrapdoorBlock.OPEN))) {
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
  private boolean moreDoors$powerALockedTrapdoorWithoutOpeningIt(
      final World world,
      final BlockPos pos,
      final BlockState powered,
      final int flags,
      final Operation<Boolean> original) {
    if (moreDoors$wouldOpen(world, pos, powered.get(TrapdoorBlock.OPEN))) {
      return original.call(world, pos, powered.with(TrapdoorBlock.OPEN, false), flags);
    }
    return original.call(world, pos, powered, flags);
  }

  @WrapOperation(
      method = "neighborUpdate",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/block/TrapdoorBlock;playToggleSound(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Z)V"))
  private void moreDoors$keepALockedTrapdoorQuiet(
      final TrapdoorBlock trapdoor,
      final PlayerEntity player,
      final World world,
      final BlockPos pos,
      final boolean open,
      final Operation<Void> original) {
    if (!moreDoors$wouldOpen(world, pos, open)) {
      original.call(trapdoor, player, world, pos, open);
    }
  }

  private static boolean moreDoors$wouldOpen(
      final World world, final BlockPos pos, final boolean opening) {
    return opening
        && world instanceof ServerWorld serverWorld
        && !world.getBlockState(pos).get(TrapdoorBlock.OPEN)
        && !DoorOperationGates.shared().allowsOpening(serverWorld, pos);
  }
}
