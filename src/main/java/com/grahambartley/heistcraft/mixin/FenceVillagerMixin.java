package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.fence.FenceNotice;
import com.grahambartley.heistcraft.fence.FenceOffers;
import com.grahambartley.heistcraft.fence.Fences;
import com.grahambartley.heistcraft.wanted.WantedLevels;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.village.TradeOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerEntity.class)
abstract class FenceVillagerMixin {

  @Inject(method = "interactMob", at = @At("HEAD"))
  private void heistCraft$settleTheFence(
      final PlayerEntity player, final Hand hand, final CallbackInfoReturnable<ActionResult> info) {
    final VillagerEntity villager = (VillagerEntity) (Object) this;
    if (player instanceof ServerPlayerEntity customer && Fences.isFence(villager)) {
      FenceOffers.settle(villager, WantedLevels.of(customer));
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
}
