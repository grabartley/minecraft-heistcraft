package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.attachment.DoorAttachmentCleanup;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBlock.class)
public class DoorRemovalMixin {

  @Inject(method = "onStateReplaced", at = @At("HEAD"))
  private void heistCraft$removeDoorAttachments(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final BlockState newState,
      final boolean moved,
      final CallbackInfo info) {
    if (world instanceof ServerWorld serverWorld) {
      DoorAttachmentCleanup.shared().doorRemoved(serverWorld, pos, state, newState, moved);
    }
  }
}
