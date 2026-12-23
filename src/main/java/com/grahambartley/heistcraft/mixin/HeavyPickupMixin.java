package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.bag.HeavyPickup;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemEntity.class)
public class HeavyPickupMixin {

  @WrapOperation(
      method = "onPlayerCollision",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/entity/player/PlayerInventory;insertStack(Lnet/minecraft/item/ItemStack;)Z"))
  private boolean heistcraft$bagHeavyLoot(
      final PlayerInventory inventory, final ItemStack stack, final Operation<Boolean> insert) {
    return HeavyPickup.pickUp(
        (ItemEntity) (Object) this, inventory.player, stack, () -> insert.call(inventory, stack));
  }
}
