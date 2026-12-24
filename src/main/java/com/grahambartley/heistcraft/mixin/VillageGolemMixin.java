package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.village.theft.VillageGolems;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.TrackIronGolemTargetGoal;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TrackIronGolemTargetGoal.class)
public abstract class VillageGolemMixin {

  @Shadow @Final private IronGolemEntity golem;
  @Shadow private LivingEntity target;
  @Unique private boolean heistCraft$overAGrudge;

  @Inject(method = "canStart", at = @At("HEAD"))
  private void heistCraft$askAgainOnceAGrudgeHasFaded(final CallbackInfoReturnable<Boolean> info) {
    if (heistCraft$overAGrudge) {
      target = null;
      heistCraft$overAGrudge = false;
    }
  }

  @Inject(method = "start", at = @At("TAIL"))
  private void heistCraft$tellTheThief(final CallbackInfo info) {
    heistCraft$overAGrudge =
        target instanceof ServerPlayerEntity player
            && VillageGolems.turnedOverAGrudge(golem, player);
  }
}
