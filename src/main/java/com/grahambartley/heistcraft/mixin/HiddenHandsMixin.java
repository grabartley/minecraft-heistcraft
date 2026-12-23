package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.downed.HiddenHands;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class HiddenHandsMixin {

  @Inject(method = "getEquippedStack", at = @At("HEAD"), cancellable = true)
  private void heistcraft$holdNothing(
      final EquipmentSlot slot, final CallbackInfoReturnable<ItemStack> cir) {
    if (HiddenHands.hides((PlayerEntity) (Object) this, slot)) {
      cir.setReturnValue(ItemStack.EMPTY);
    }
  }

  @Inject(method = "equipStack", at = @At("HEAD"), cancellable = true)
  private void heistcraft$keepWhatIsPutAway(
      final EquipmentSlot slot, final ItemStack stack, final CallbackInfo ci) {
    final PlayerEntity player = (PlayerEntity) (Object) this;
    if (player.getWorld().isClient || !HiddenHands.hides(player, slot)) {
      return;
    }
    if (!stack.isEmpty()) {
      player.getInventory().offerOrDrop(stack);
    }
    ci.cancel();
  }
}
