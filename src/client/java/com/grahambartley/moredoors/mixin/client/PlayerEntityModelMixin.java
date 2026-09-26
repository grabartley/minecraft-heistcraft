package com.grahambartley.moredoors.mixin.client;

import com.grahambartley.moredoors.MoreDoorsClient;
import com.grahambartley.moredoors.client.pose.PlayerPickPose;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin {

  @Inject(method = "setAngles", at = @At("TAIL"))
  private void moreDoorsPickingPose(
      final LivingEntity entity,
      final float limbAngle,
      final float limbDistance,
      final float animationProgress,
      final float headYaw,
      final float headPitch,
      final CallbackInfo info) {
    if (MoreDoorsClient.picking().isPicking(entity.getUuid())) {
      PlayerPickPose.applyTo((PlayerEntityModel<?>) (Object) this, animationProgress);
    }
  }
}
