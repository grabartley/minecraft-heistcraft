package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.locksmith.KeyCutting;
import com.grahambartley.heistcraft.locksmith.LockQuickBuy;
import net.minecraft.village.MerchantInventory;
import net.minecraft.village.TradeOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantInventory.class)
public abstract class KeyCuttingInventoryMixin {

  @Inject(method = "updateOffers", at = @At("TAIL"))
  private void heistCraft$cutTheKeyInTheSlot(final CallbackInfo info) {
    final MerchantInventory trade = (MerchantInventory) (Object) this;
    final TradeOffer offer = trade.getTradeOffer();
    if (offer != null
        && KeyCutting.isCuttingOffer(offer)
        && !trade.getStack(LockQuickBuy.OUTPUT_SLOT).isEmpty()) {
      trade.setStack(
          LockQuickBuy.OUTPUT_SLOT,
          KeyCutting.copyOf(
              trade.getStack(KeyCutting.EMERALD_SLOT), trade.getStack(KeyCutting.KEY_SLOT)));
    }
  }
}
