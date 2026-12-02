package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.attachment.DoorAttachmentCleanup;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.piston.PistonHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonBlock.class)
public class PistonMoveMixin {

  @Inject(
      method = "move",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/block/piston/PistonHandler;getMovedBlocks()Ljava/util/List;",
              ordinal = 0))
  private void heistCraft$moveDoorAttachments(
      final World world,
      final BlockPos pos,
      final Direction direction,
      final boolean extending,
      final CallbackInfoReturnable<Boolean> info,
      @Local final PistonHandler handler) {
    if (world instanceof ServerWorld serverWorld) {
      DoorAttachmentCleanup.shared()
          .blocksMoved(serverWorld, handler.getMovedBlocks(), handler.getMotionDirection());
    }
  }
}
