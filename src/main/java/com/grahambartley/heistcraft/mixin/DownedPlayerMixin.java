package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.downed.Downed;
import com.grahambartley.heistcraft.downed.DownedLimits;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class DownedPlayerMixin {

  @Inject(method = "jump", at = @At("HEAD"), cancellable = true)
  private void heistcraft$stayDown(final CallbackInfo ci) {
    if (Downed.isDown((PlayerEntity) (Object) this)) {
      ci.cancel();
    }
  }

  @ModifyReturnValue(method = "getOffGroundSpeed", at = @At("RETURN"))
  private float heistcraft$steerSlowlyInTheAir(final float push) {
    return Downed.isDown((PlayerEntity) (Object) this)
        ? (float) (push * (1.0 + Downed.SPEED_LOST))
        : push;
  }

  @Inject(method = "checkFallFlying", at = @At("HEAD"), cancellable = true)
  private void heistcraft$glideNowhere(final CallbackInfoReturnable<Boolean> cir) {
    if (Downed.isDown((PlayerEntity) (Object) this)) {
      cir.setReturnValue(false);
    }
  }

  @Inject(method = "canFoodHeal", at = @At("HEAD"), cancellable = true)
  private void heistcraft$spendNoFoodOnHealing(final CallbackInfoReturnable<Boolean> cir) {
    if (Downed.isDown((PlayerEntity) (Object) this)) {
      cir.setReturnValue(false);
    }
  }

  @Inject(method = "collideWithEntity", at = @At("HEAD"), cancellable = true)
  private void heistcraft$pickNothingUp(final Entity touched, final CallbackInfo ci) {
    if (DownedLimits.leavesLying((PlayerEntity) (Object) this, touched)) {
      ci.cancel();
    }
  }
}
