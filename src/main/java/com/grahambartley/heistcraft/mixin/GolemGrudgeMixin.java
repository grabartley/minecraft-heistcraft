package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.awareness.GolemGrudgeGoal;
import com.grahambartley.heistcraft.hearing.FaceShotGoal;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IronGolemEntity.class)
abstract class GolemGrudgeMixin extends MobEntity {

  private GolemGrudgeMixin(final EntityType<? extends MobEntity> type, final World world) {
    super(type, world);
  }

  @Inject(method = "initGoals", at = @At("TAIL"))
  private void heistCraft$holdGrudges(final CallbackInfo info) {
    goalSelector.add(1, new FaceShotGoal(this, () -> true, ready -> {}));
    targetSelector.add(2, new GolemGrudgeGoal((IronGolemEntity) (Object) this));
  }
}
