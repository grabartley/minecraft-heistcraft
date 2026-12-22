package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.fence.FenceNotice;
import com.grahambartley.heistcraft.fence.Fences;
import com.grahambartley.heistcraft.wanted.WantedLevels;
import com.grahambartley.heistcraft.wanted.WantedPrices;
import com.grahambartley.heistcraft.wanted.WantedRecord;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.village.TradeOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VillagerEntity.class, priority = 1100)
abstract class WantedTradeMixin {

  @Shadow
  private void sayNo() {}

  @Inject(method = "beginTradeWith", at = @At("HEAD"), cancellable = true)
  private void heistCraft$refuseTheWanted(final PlayerEntity customer, final CallbackInfo info) {
    if (heistCraft$honestlySees(customer) >= WantedRecord.SHUNNED) {
      sayNo();
      info.cancel();
    }
  }

  @Inject(method = "prepareOffersFor", at = @At("TAIL"))
  private void heistCraft$overchargeTheWanted(
      final PlayerEntity customer, final CallbackInfo info) {
    if (heistCraft$honestlySees(customer) >= WantedRecord.KNOWN) {
      WantedPrices.raise(((VillagerEntity) (Object) this).getOffers());
    }
  }

  @Inject(method = "afterUsing", at = @At("HEAD"))
  private void heistCraft$tearUpTheNotice(final TradeOffer offer, final CallbackInfo info) {
    final VillagerEntity villager = (VillagerEntity) (Object) this;
    if (FenceNotice.isSoldBy(offer)
        && Fences.isFence(villager)
        && villager.getCustomer() instanceof ServerPlayerEntity customer) {
      WantedLevels.lower(customer);
    }
  }

  @Unique
  private int heistCraft$honestlySees(final PlayerEntity customer) {
    return customer instanceof ServerPlayerEntity player
            && !Fences.isFence((VillagerEntity) (Object) this)
        ? WantedLevels.of(player)
        : WantedRecord.NONE;
  }
}
