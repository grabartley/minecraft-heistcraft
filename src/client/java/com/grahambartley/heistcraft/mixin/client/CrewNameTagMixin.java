package com.grahambartley.heistcraft.mixin.client;

import com.grahambartley.heistcraft.client.crew.CrewClient;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public abstract class CrewNameTagMixin {

  @WrapOperation(
      method = "renderLabelIfPresent",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;isSneaky()Z"))
  private boolean heistCraftCrewTagThroughWalls(
      final Entity entity, final Operation<Boolean> original) {
    return !CrewClient.showsThroughWalls(entity) && original.call(entity);
  }
}
