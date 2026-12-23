package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.bag.BagBurden;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class CarryingSprintMixin {

  @ModifyVariable(method = "setSprinting", at = @At("HEAD"), argsOnly = true)
  private boolean heistcraft$walkWhenLoaded(final boolean sprinting) {
    final LivingEntity carrier = (LivingEntity) (Object) this;
    return sprinting && !BodyCarrying.isCarrying(carrier) && !BagBurden.stopsSprinting(carrier);
  }
}
