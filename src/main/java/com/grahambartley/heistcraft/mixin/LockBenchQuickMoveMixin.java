package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.lock.LockItem;
import com.grahambartley.heistcraft.lock.LockMinting;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.CraftingScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CraftingScreenHandler.class)
public abstract class LockBenchQuickMoveMixin {

  @Inject(method = "quickMove", at = @At("HEAD"), cancellable = true)
  private void heistCraft$refuseALockWithNowhereToGo(
      final PlayerEntity player, final int slot, final CallbackInfoReturnable<ItemStack> result) {
    final CraftingScreenHandler bench = (CraftingScreenHandler) (Object) this;
    if (slot == bench.getCraftingResultSlotIndex()
        && bench.getSlot(slot).getStack().getItem() instanceof LockItem
        && player.getInventory().getEmptySlot() < 0) {
      result.setReturnValue(ItemStack.EMPTY);
    }
  }

  @ModifyArg(
      method = "quickMove",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/screen/slot/Slot;onQuickTransfer(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)V"),
      index = 1)
  private ItemStack heistCraft$keyTheDiscardedResultCopy(final ItemStack discardedCopy) {
    return LockMinting.keyedIfLock(discardedCopy);
  }
}
