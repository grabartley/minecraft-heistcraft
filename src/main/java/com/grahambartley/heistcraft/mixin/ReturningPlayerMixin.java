package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.clock.HeldPlaces;
import net.minecraft.network.ClientConnection;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ConnectedClientData;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerManager.class)
public abstract class ReturningPlayerMixin {

  @Inject(method = "onPlayerConnect", at = @At("TAIL"))
  private void heistcraft$settleOnReturning(
      final ClientConnection connection,
      final ServerPlayerEntity player,
      final ConnectedClientData clientData,
      final CallbackInfo ci) {
    HeldPlaces.comeBack(player);
  }
}
