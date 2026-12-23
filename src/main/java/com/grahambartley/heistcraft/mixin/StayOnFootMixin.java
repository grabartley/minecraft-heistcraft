package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.downed.Downed;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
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
    if (BodyCarrying.isCarrying(player) || Downed.isDown(player)) {
      cir.setReturnValue(false);
    }
  }
}
