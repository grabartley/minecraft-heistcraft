package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.downed.Downed;
import com.grahambartley.heistcraft.downed.DownedLimits;
import net.minecraft.network.packet.c2s.play.CraftRequestC2SPacket;
import net.minecraft.network.packet.c2s.play.PickFromInventoryC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class DownedPacketsMixin {

  @Shadow public ServerPlayerEntity player;

  @Inject(
      method = "onPlayerAction",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/server/world/ServerWorld;)V",
              shift = At.Shift.AFTER),
      cancellable = true)
  private void heistcraft$keepHandsStill(
      final PlayerActionC2SPacket packet, final CallbackInfo ci) {
    if (DownedLimits.refuses(player, packet.getAction())) {
      ci.cancel();
    }
  }

  @Inject(
      method = "onCraftRequest",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/server/world/ServerWorld;)V",
              shift = At.Shift.AFTER),
      cancellable = true)
  private void heistcraft$craftNothing(final CraftRequestC2SPacket packet, final CallbackInfo ci) {
    if (Downed.isDown(player)) {
      ci.cancel();
    }
  }

  @Inject(
      method = "onPickFromInventory",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/server/world/ServerWorld;)V",
              shift = At.Shift.AFTER),
      cancellable = true)
  private void heistcraft$swapNothing(
      final PickFromInventoryC2SPacket packet, final CallbackInfo ci) {
    if (Downed.isDown(player)) {
      ci.cancel();
    }
  }
}
