package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.downed.HiddenHands;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInventory.class)
public abstract class HiddenHandsDropMixin {

  @Shadow @Final public PlayerEntity player;

  @Inject(method = "dropSelectedItem", at = @At("HEAD"), cancellable = true)
  private void heistcraft$dropNothing(
      final boolean entireStack, final CallbackInfoReturnable<ItemStack> cir) {
    if (HiddenHands.areTaken(player)) {
      cir.setReturnValue(ItemStack.EMPTY);
    }
  }
}
