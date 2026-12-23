package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.downed.Downed;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class DownedMovementMixin {

  @ModifyExpressionValue(method = "travel", at = @At(value = "CONSTANT", args = "floatValue=0.02"))
  private float heistcraft$crawlThroughFluids(final float push) {
    return Downed.isDown((LivingEntity) (Object) this)
        ? push * (float) (1.0 + Downed.SPEED_LOST)
        : push;
  }

  @Inject(method = "isClimbing", at = @At("HEAD"), cancellable = true)
  private void heistcraft$climbNothing(final CallbackInfoReturnable<Boolean> cir) {
    if (Downed.isDown((LivingEntity) (Object) this)) {
      cir.setReturnValue(false);
    }
  }
}
