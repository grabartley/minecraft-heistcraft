package com.grahambartley.moredoors.mixin;

import com.grahambartley.moredoors.locksmith.KeyCutting;
import net.minecraft.item.ItemStack;
import net.minecraft.village.TradeOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TradeOffer.class)
public abstract class KeyCuttingOfferMixin {

  @Inject(method = "matchesBuyItems", at = @At("HEAD"), cancellable = true)
  private void moreDoors$anyCutKeyWillDo(
      final ItemStack payment, final ItemStack key, final CallbackInfoReturnable<Boolean> result) {
    final TradeOffer offer = (TradeOffer) (Object) this;
    if (KeyCutting.isCuttingOffer(offer)) {
      result.setReturnValue(KeyCutting.accepts(offer, payment, key));
    }
  }

  @Inject(method = "depleteBuyItems", at = @At("HEAD"), cancellable = true)
  private void moreDoors$theKeyStaysWithItsOwner(
      final ItemStack payment, final ItemStack key, final CallbackInfoReturnable<Boolean> result) {
    final TradeOffer offer = (TradeOffer) (Object) this;
    if (KeyCutting.isCuttingOffer(offer)) {
      result.setReturnValue(KeyCutting.spend(offer, payment, key));
    }
  }
}
