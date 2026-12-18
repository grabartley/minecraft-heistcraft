package com.grahambartley.heistcraft.mixin.client;

import com.grahambartley.heistcraft.client.crew.CrewClient;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class MaskedNameTagMixin {

  @Inject(
      method = "hasLabel(Lnet/minecraft/entity/LivingEntity;)Z",
      at = @At("HEAD"),
      cancellable = true)
  private void heistCraft$hideMaskedName(
      final LivingEntity entity, final CallbackInfoReturnable<Boolean> cir) {
    if (entity instanceof PlayerEntity player
        && player.getEquippedStack(EquipmentSlot.HEAD).isOf(HeistGear.heistMask())
        && player != MinecraftClient.getInstance().player
        && !CrewClient.isMate(player.getUuid())) {
      cir.setReturnValue(false);
    }
  }
}
