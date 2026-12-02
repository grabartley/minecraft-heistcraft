package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.locksmith.KeyCuttingOffers;
import com.grahambartley.heistcraft.locksmith.Locksmiths;
import com.grahambartley.heistcraft.vault.kit.HeistKitOffers;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradeOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VillagerEntity.class)
public abstract class LocksmithVillagerMixin {

  @ModifyArg(
      method = "fillRecipes",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/entity/passive/VillagerEntity;fillRecipesFromPool(Lnet/minecraft/village/TradeOfferList;[Lnet/minecraft/village/TradeOffers$Factory;I)V"),
      index = 2)
  private int heistCraft$aLocksmithOffersTheWholeLevel(
      final TradeOfferList offers, final TradeOffers.Factory[] pool, final int count) {
    return heistCraft$isLocksmith() ? pool.length : count;
  }

  @Inject(method = "beginTradeWith", at = @At("HEAD"))
  private void heistCraft$settleKeyCutting(final PlayerEntity customer, final CallbackInfo info) {
    if (heistCraft$isLocksmith()) {
      KeyCuttingOffers.settle(((VillagerEntity) (Object) this).getOffers());
      HeistKitOffers.settle((VillagerEntity) (Object) this);
    }
  }

  @Unique
  private boolean heistCraft$isLocksmith() {
    return ((VillagerEntity) (Object) this).getVillagerData().getProfession()
        == Locksmiths.profession();
  }
}
