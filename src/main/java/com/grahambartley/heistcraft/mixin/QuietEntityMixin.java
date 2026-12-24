package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.stealth.Hush;
import com.grahambartley.heistcraft.vault.kit.glass.GlassCutterItem;
import net.minecraft.entity.Entity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.event.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class QuietEntityMixin {

  @Inject(
      method = "playSound(Lnet/minecraft/sound/SoundEvent;FF)V",
      at = @At("HEAD"),
      cancellable = true)
  private void heistcraft$makeNoSoundWhileMuted(
      final SoundEvent sound, final float volume, final float pitch, final CallbackInfo ci) {
    if (Hush.mutes((Entity) (Object) this)) {
      ci.cancel();
    }
  }

  @Inject(
      method =
          "emitGameEvent(Lnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/entity/Entity;)V",
      at = @At("HEAD"),
      cancellable = true)
  private void heistcraft$flyUnheard(
      final RegistryEntry<GameEvent> event, final Entity entity, final CallbackInfo ci) {
    final Entity self = (Entity) (Object) this;
    if (Hush.shakesNothing(self) || GlassCutterItem.worksUnheard(self, event)) {
      ci.cancel();
    }
  }

  @Inject(method = "occludeVibrationSignals", at = @At("HEAD"), cancellable = true)
  private void heistcraft$shakeNothing(final CallbackInfoReturnable<Boolean> cir) {
    if (Hush.shakesNothing((Entity) (Object) this)) {
      cir.setReturnValue(true);
    }
  }
}
