package com.grahambartley.heistcraft.mixin.client;

import com.grahambartley.heistcraft.client.crew.CrewClient;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public abstract class CrewNameTagRangeMixin {

  @WrapOperation(
      method = "hasLabel(Lnet/minecraft/entity/LivingEntity;)Z",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;isSneaky()Z"))
  private boolean heistCraftCrewTagRange(
      final LivingEntity entity, final Operation<Boolean> original) {
    return !CrewClient.showsThroughWalls(entity) && original.call(entity);
  }
}
