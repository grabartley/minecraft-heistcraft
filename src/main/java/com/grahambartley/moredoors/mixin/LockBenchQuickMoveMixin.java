package com.grahambartley.moredoors.mixin;

import com.grahambartley.moredoors.lock.LockMinting;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.CraftingScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(CraftingScreenHandler.class)
public abstract class LockBenchQuickMoveMixin {

  @ModifyArg(
      method = "quickMove",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/screen/slot/Slot;onQuickTransfer(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)V"),
      index = 1)
  private ItemStack moreDoors$keyTheDiscardedResultCopy(final ItemStack discardedCopy) {
    return LockMinting.keyedIfLock(discardedCopy);
  }
}
