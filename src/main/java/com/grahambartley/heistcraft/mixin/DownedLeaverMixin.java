package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.downed.Downed;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerManager.class)
public abstract class DownedLeaverMixin {

  @Inject(method = "remove", at = @At("HEAD"))
  private void heistcraft$dieOnLeaving(final ServerPlayerEntity player, final CallbackInfo ci) {
    Downed.leave(player);
  }
}
