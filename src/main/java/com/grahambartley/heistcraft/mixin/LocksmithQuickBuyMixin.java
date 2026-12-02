package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.locksmith.KeyCutting;
import com.grahambartley.heistcraft.locksmith.LockQuickBuy;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.MerchantScreenHandler;
import net.minecraft.village.MerchantInventory;
import net.minecraft.village.TradeOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MerchantScreenHandler.class)
public abstract class LocksmithQuickBuyMixin {

  @Unique private static final int heistCraft$FIRST_PLAYER_SLOT = 3;
  @Unique private static final int heistCraft$PAST_PLAYER_SLOTS = 39;

  @Shadow @Final private MerchantInventory merchantInventory;

  @Inject(method = "quickMove", at = @At("HEAD"), cancellable = true)
  private void heistCraft$prepareTheLock(
      final PlayerEntity player, final int slot, final CallbackInfoReturnable<ItemStack> result) {
    if (slot != LockQuickBuy.OUTPUT_SLOT) {
      return;
    }
    final ItemStack bought = merchantInventory.getStack(slot);
    if (LockQuickBuy.hasNowhereToGo(player, bought)) {
      result.setReturnValue(ItemStack.EMPTY);
      return;
    }
    LockQuickBuy.mintBeforeTheCopy(player, bought);
  }

  @Inject(method = "quickMove", at = @At("RETURN"), cancellable = true)
  private void heistCraft$oneClickOneKey(
      final PlayerEntity player, final int slot, final CallbackInfoReturnable<ItemStack> result) {
    if (slot == LockQuickBuy.OUTPUT_SLOT && LockQuickBuy.stopsAtOne(result.getReturnValue())) {
      LockQuickBuy.handOverTheKey(player, result.getReturnValue());
      result.setReturnValue(ItemStack.EMPTY);
    }
  }

  @Inject(method = "switchTo", at = @At("TAIL"))
  private void heistCraft$fetchACutKey(final int offerIndex, final CallbackInfo info) {
    final MerchantScreenHandler handler = (MerchantScreenHandler) (Object) this;
    if (offerIndex < 0 || offerIndex >= handler.getRecipes().size()) {
      return;
    }
    final TradeOffer offer = handler.getRecipes().get(offerIndex);
    if (KeyCutting.isCuttingOffer(offer)) {
      KeyCutting.offerTheKeySlot(
          merchantInventory,
          handler.slots.subList(heistCraft$FIRST_PLAYER_SLOT, heistCraft$PAST_PLAYER_SLOTS));
    }
  }
}
