package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.hearing.HopToShot;
import java.util.Optional;
import net.minecraft.entity.mob.SlimeEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.entity.mob.SlimeEntity$RandomLookGoal")
abstract class GunfireHopMixin {

  private static final int HOLD_COURSE = 2;

  @Unique private final HopToShot heistCraft$hop = new HopToShot();

  @Shadow @Final private SlimeEntity slime;
  @Shadow private float targetYaw;
  @Shadow private int timer;

  @Inject(method = "tick", at = @At("HEAD"))
  private void heistCraft$hopToTheShot(final CallbackInfo info) {
    final Optional<Float> yaw = heistCraft$hop.yaw(slime);
    if (yaw.isPresent()) {
      targetYaw = yaw.get();
      timer = HOLD_COURSE;
    }
  }
}
