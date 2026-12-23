package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.stun.Pins;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class PinnedRidingMixin {

  @Inject(
      method = "startRiding(Lnet/minecraft/entity/Entity;Z)Z",
      at = @At("HEAD"),
      cancellable = true)
  private void heistcraft$stayInTheNet(
      final Entity vehicle, final boolean force, final CallbackInfoReturnable<Boolean> cir) {
    if (Pins.holds((Entity) (Object) this) || Pins.holds(vehicle)) {
      cir.setReturnValue(false);
    }
  }
}
