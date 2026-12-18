package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.explosive.ExplosiveClouds;
import com.grahambartley.heistcraft.stun.Stuns;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class SmokeSightMixin {

  @Inject(method = "canSee", at = @At("HEAD"), cancellable = true)
  private void heistcraft$seeNothingThroughSmoke(
      final Entity target, final CallbackInfoReturnable<Boolean> cir) {
    final LivingEntity looker = (LivingEntity) (Object) this;
    if (looker.getWorld().isClient) {
      return;
    }
    if (Stuns.seesNothing(looker)
        || ExplosiveClouds.hides(looker.getWorld(), looker.getEyePos(), target.getEyePos())) {
      cir.setReturnValue(false);
    }
  }
}
