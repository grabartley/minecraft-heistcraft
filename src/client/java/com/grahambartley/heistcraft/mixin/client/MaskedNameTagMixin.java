package com.grahambartley.heistcraft.mixin.client;

import com.grahambartley.heistcraft.client.crew.MaskedNames;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public abstract class MaskedNameTagMixin {

  @ModifyReturnValue(method = "hasLabel(Lnet/minecraft/entity/LivingEntity;)Z", at = @At("RETURN"))
  private boolean heistCraft$hideMaskedName(final boolean shown, final LivingEntity entity) {
    return MaskedNames.shows(entity, shown, MinecraftClient.getInstance().player);
  }
}
