package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.hearing.BoltGoal;
import com.grahambartley.heistcraft.hearing.ComeToLookGoal;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnimalEntity.class)
abstract class GunfireAnimalMixin extends PassiveEntity {

  private GunfireAnimalMixin(final EntityType<? extends PassiveEntity> type, final World world) {
    super(type, world);
  }

  @Inject(method = "<init>", at = @At("TAIL"))
  private void heistCraft$answerGunfire(final CallbackInfo info) {
    if (!getWorld().isClient) {
      BoltGoal.giveIfNeeded((AnimalEntity) (Object) this, goalSelector);
      ComeToLookGoal.giveIfNeeded(this, goalSelector);
    }
  }
}
