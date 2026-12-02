package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.seal.SealedDoors;
import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.minecraft.entity.ai.goal.DoorInteractGoal;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BreakDoorGoal.class)
public abstract class SealedDoorBreakMixin extends DoorInteractGoal {

  private SealedDoorBreakMixin(final MobEntity mob) {
    super(mob);
  }

  @Inject(method = "canStart", at = @At("RETURN"), cancellable = true)
  private void heistCraft$leaveSealedDoorsAlone(final CallbackInfoReturnable<Boolean> info) {
    if (info.getReturnValue() && SealedDoors.isSealed(mob.getWorld().getBlockState(doorPos))) {
      info.setReturnValue(false);
    }
  }
}
