package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.stealth.CoshItem;
import com.grahambartley.heistcraft.stealth.Hush;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerEntity.class)
public class QuietBlowMixin {

  @WrapOperation(
      method = "attack",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/entity/Entity;damage(Lnet/minecraft/entity/damage/DamageSource;F)Z"))
  private boolean heistcraft$strikeUnheard(
      final Entity target,
      final DamageSource source,
      final float amount,
      final Operation<Boolean> strike) {
    final PlayerEntity attacker = (PlayerEntity) (Object) this;
    if (attacker.getWorld().isClient
        || !(attacker.getMainHandStack().getItem() instanceof CoshItem)) {
      return strike.call(target, source, amount);
    }
    final boolean[] landed = new boolean[1];
    Hush.quietly(target, () -> landed[0] = strike.call(target, source, amount));
    return landed[0];
  }
}
