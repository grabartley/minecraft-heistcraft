package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.stealth.Garrotting;
import com.grahambartley.heistcraft.stealth.Hush;
import com.grahambartley.heistcraft.stun.Pins;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class HeldPlayerMixin {

  @Inject(method = "isImmobile", at = @At("HEAD"), cancellable = true)
  private void heistcraft$standStillWhileHeld(final CallbackInfoReturnable<Boolean> cir) {
    final PlayerEntity player = (PlayerEntity) (Object) this;
    if (Garrotting.isHeldStill(player) || Pins.isHeldStill(player)) {
      cir.setReturnValue(true);
    }
  }

  @Inject(
      method = "playSound(Lnet/minecraft/sound/SoundEvent;FF)V",
      at = @At("HEAD"),
      cancellable = true)
  private void heistcraft$makeNoSoundWhileMuted(
      final SoundEvent sound, final float volume, final float pitch, final CallbackInfo ci) {
    if (Hush.mutes((PlayerEntity) (Object) this)) {
      ci.cancel();
    }
  }
}
