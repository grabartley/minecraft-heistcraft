package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.downed.Downed;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class DownedMovementMixin {

  @ModifyExpressionValue(method = "travel", at = @At(value = "CONSTANT", args = "floatValue=0.02"))
  private float heistcraft$crawlThroughFluids(final float push) {
    return (float) heistcraft$slowed(push);
  }

  @ModifyArg(
      method = {"swimUpward", "knockDownwards"},
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/util/math/Vec3d;add(DDD)Lnet/minecraft/util/math/Vec3d;"),
      index = 1)
  private double heistcraft$riseAndSinkSlowly(final double push) {
    return heistcraft$slowed(push);
  }

  @ModifyExpressionValue(
      method = "travel",
      at =
          @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;doesNotCollide(DDD)Z"))
  private boolean heistcraft$hopOutOfNoFluid(final boolean clear) {
    return clear && !Downed.isDown((LivingEntity) (Object) this);
  }

  @Inject(method = "isClimbing", at = @At("HEAD"), cancellable = true)
  private void heistcraft$climbNothing(final CallbackInfoReturnable<Boolean> cir) {
    if (Downed.isDown((LivingEntity) (Object) this)) {
      cir.setReturnValue(false);
    }
  }

  @ModifyExpressionValue(
      method = "applyMovementInput",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/block/PowderSnowBlock;canWalkOnPowderSnow(Lnet/minecraft/entity/Entity;)Z"))
  private boolean heistcraft$climbNoSnow(final boolean climbs) {
    return climbs && !Downed.isDown((LivingEntity) (Object) this);
  }

  @Unique
  private double heistcraft$slowed(final double push) {
    return Downed.isDown((LivingEntity) (Object) this) ? push * (1.0 + Downed.SPEED_LOST) : push;
  }
}
