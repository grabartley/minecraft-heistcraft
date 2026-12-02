package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.fence.StolenMoney;
import com.grahambartley.heistcraft.vault.loot.StolenStamp;
import net.minecraft.item.ItemStack;
import net.minecraft.village.TradedItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TradedItem.class)
abstract class StolenTradeMixin {

  @Inject(method = "matches", at = @At("HEAD"), cancellable = true)
  private void heistCraft$refuseStolenGoods(
      final ItemStack stack, final CallbackInfoReturnable<Boolean> info) {
    final boolean asks = StolenMoney.asksForStolen(((TradedItem) (Object) this).components());
    final HeistCraftConfig config = ServerConfigHolder.current();
    if (StolenMoney.isRefused(StolenStamp.isStolen(stack), asks, config.vaults(), config.fence())) {
      info.setReturnValue(false);
    }
  }
}
