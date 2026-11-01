package com.grahambartley.moredoors.mixin;

import com.grahambartley.moredoors.vault.seal.VaultWards;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ChorusFruitItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChorusFruitItem.class)
public class ChorusFruitWardMixin {

  @WrapOperation(
      method = "finishUsing",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;teleport(DDDZ)Z"))
  private boolean moreDoors$stopAtTheWard(
      final LivingEntity user,
      final double x,
      final double y,
      final double z,
      final boolean particles,
      final Operation<Boolean> original) {
    return !VaultWards.bars(user, x, y, z) && original.call(user, x, y, z, particles);
  }
}
