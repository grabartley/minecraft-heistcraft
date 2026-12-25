package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.downed.Downed;
import com.grahambartley.heistcraft.downed.LastStand;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class DownedNotDeadMixin {

  @WrapOperation(
      method = "damage",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/entity/LivingEntity;tryUseTotem(Lnet/minecraft/entity/damage/DamageSource;)Z"))
  private boolean heistcraft$goDownInstead(
      final LivingEntity victim, final DamageSource source, final Operation<Boolean> totem) {
    if (LastStand.takes(victim, source)) {
      return true;
    }
    if (totem.call(victim, source)) {
      Downed.savedByTotem(victim);
      return true;
    }
    return Downed.takes(victim, source);
  }

  @Inject(method = "heal", at = @At("HEAD"), cancellable = true)
  private void heistcraft$healNothingWhileDowned(final float amount, final CallbackInfo ci) {
    if (Downed.isDown((LivingEntity) (Object) this)) {
      ci.cancel();
    }
  }
}
