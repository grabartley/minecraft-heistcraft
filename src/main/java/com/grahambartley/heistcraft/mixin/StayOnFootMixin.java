package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.downed.HiddenHands;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerEntity.class)
public abstract class StayOnFootMixin {

  @Inject(method = "startRiding", at = @At("HEAD"), cancellable = true)
  private void heistcraft$stayOnFoot(
      final Entity vehicle, final boolean force, final CallbackInfoReturnable<Boolean> cir) {
    final ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
    if (HiddenHands.areTaken(player)) {
      cir.setReturnValue(false);
    }
  }
}
