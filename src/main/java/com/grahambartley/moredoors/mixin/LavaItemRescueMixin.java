package com.grahambartley.moredoors.mixin;

import com.grahambartley.moredoors.vault.failsafe.LavaItemRescue;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public class LavaItemRescueMixin {

  @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
  private void moreDoors$rescueFromFailsafeLava(
      final DamageSource source, final float amount, final CallbackInfoReturnable<Boolean> info) {
    if (LavaItemRescue.rescues((ItemEntity) (Object) this, source)) {
      info.setReturnValue(false);
    }
  }
}
