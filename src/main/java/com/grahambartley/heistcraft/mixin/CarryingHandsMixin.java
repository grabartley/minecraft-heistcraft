package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class CarryingHandsMixin {

  @Inject(method = "getEquippedStack", at = @At("HEAD"), cancellable = true)
  private void heistcraft$holdNothing(
      final EquipmentSlot slot, final CallbackInfoReturnable<ItemStack> cir) {
    if (slot.getType() == EquipmentSlot.Type.HAND
        && BodyCarrying.isCarrying((PlayerEntity) (Object) this)) {
      cir.setReturnValue(ItemStack.EMPTY);
    }
  }

  @Inject(method = "equipStack", at = @At("HEAD"), cancellable = true)
  private void heistcraft$keepWhatIsPutAway(
      final EquipmentSlot slot, final ItemStack stack, final CallbackInfo ci) {
    final PlayerEntity player = (PlayerEntity) (Object) this;
    if (slot.getType() != EquipmentSlot.Type.HAND
        || player.getWorld().isClient
        || !BodyCarrying.isCarrying(player)) {
      return;
    }
    if (!stack.isEmpty()) {
      player.getInventory().offerOrDrop(stack);
    }
    ci.cancel();
  }
}
