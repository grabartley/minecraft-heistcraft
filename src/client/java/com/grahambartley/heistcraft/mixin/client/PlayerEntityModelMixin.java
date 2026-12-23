package com.grahambartley.heistcraft.mixin.client;

import com.grahambartley.heistcraft.HeistCraftClient;
import com.grahambartley.heistcraft.client.pose.PlayerPickPose;
import com.grahambartley.heistcraft.client.pose.ZiplinePose;
import com.grahambartley.heistcraft.gadget.ZiplineRideEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin {

  @Inject(method = "setAngles", at = @At("TAIL"))
  private void heistCraftHeldPose(
      final LivingEntity entity,
      final float limbAngle,
      final float limbDistance,
      final float animationProgress,
      final float headYaw,
      final float headPitch,
      final CallbackInfo info) {
    if (HeistCraftClient.picking().isPicking(entity.getUuid())) {
      PlayerPickPose.applyTo((PlayerEntityModel<?>) (Object) this, animationProgress);
    } else if (entity.getVehicle() instanceof ZiplineRideEntity) {
      ZiplinePose.applyTo((PlayerEntityModel<?>) (Object) this, animationProgress);
    }
  }
}
