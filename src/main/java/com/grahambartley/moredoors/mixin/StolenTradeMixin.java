package com.grahambartley.moredoors.mixin;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.fence.StolenMoney;
import com.grahambartley.moredoors.vault.loot.StolenStamp;
import net.minecraft.item.ItemStack;
import net.minecraft.village.TradedItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TradedItem.class)
abstract class StolenTradeMixin {

  @Inject(method = "matches", at = @At("HEAD"), cancellable = true)
  private void moreDoors$refuseStolenGoods(
      final ItemStack stack, final CallbackInfoReturnable<Boolean> info) {
    final boolean asks = StolenMoney.asksForStolen(((TradedItem) (Object) this).components());
    final MoreDoorsConfig config = ServerConfigHolder.current();
    if (StolenMoney.isRefused(StolenStamp.isStolen(stack), asks, config.vaults(), config.fence())) {
      info.setReturnValue(false);
    }
  }
}
