package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.stealth.Garrotting;
import com.grahambartley.heistcraft.stun.Pins;
import com.grahambartley.heistcraft.stun.Stuns;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public class StunnedMobMixin {

  @Inject(method = "tickNewAi", at = @At("HEAD"), cancellable = true)
  private void heistcraft$sleepThroughAi(final CallbackInfo ci) {
    final MobEntity mob = (MobEntity) (Object) this;
    if (Stuns.isOut(mob) || Garrotting.grips(mob)) {
      Stuns.hold(mob);
      ci.cancel();
    } else if (Pins.holds(mob)) {
      Stuns.stop(mob);
      ci.cancel();
    }
  }

  @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
  private void heistcraft$targetNothingWhileStunned(
      final LivingEntity target, final CallbackInfo ci) {
    if (target != null && Stuns.seesNothing((MobEntity) (Object) this)) {
      ci.cancel();
    }
  }
}
