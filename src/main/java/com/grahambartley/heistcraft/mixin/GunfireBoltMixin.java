package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.hearing.ShotReactions;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.mob.PathAwareEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EscapeDangerGoal.class)
abstract class GunfireBoltMixin {

  @Shadow @Final protected PathAwareEntity mob;

  @ModifyReturnValue(method = "isInDanger", at = @At("RETURN"))
  private boolean heistCraft$boltFromGunfire(final boolean inDanger) {
    return inDanger || ShotReactions.isBolting(mob);
  }
}
