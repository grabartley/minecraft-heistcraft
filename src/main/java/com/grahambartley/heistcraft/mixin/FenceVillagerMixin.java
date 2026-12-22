package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.fence.FenceOffers;
import com.grahambartley.heistcraft.fence.Fences;
import com.grahambartley.heistcraft.wanted.WantedLevels;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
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
}
