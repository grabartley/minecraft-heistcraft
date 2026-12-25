package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.skill.DamageTaken;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class DamageTakenMixin {

  @ModifyReturnValue(method = "modifyAppliedDamage", at = @At("RETURN"))
  private float heistcraft$takeLess(final float amount, final DamageSource source) {
    return DamageTaken.afterSkills((LivingEntity) (Object) this, source, amount);
  }
}
