package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class CarryingSprintMixin {

  @ModifyVariable(method = "setSprinting", at = @At("HEAD"), argsOnly = true)
  private boolean heistcraft$walkWithABody(final boolean sprinting) {
    return sprinting && !BodyCarrying.isCarrying((LivingEntity) (Object) this);
  }
}
