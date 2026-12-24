package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.hearing.ComeToLookGoal;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HostileEntity.class)
abstract class GunfireLookMixin extends PathAwareEntity {

  private GunfireLookMixin(final EntityType<? extends PathAwareEntity> type, final World world) {
    super(type, world);
  }

  @Inject(method = "<init>", at = @At("TAIL"))
  private void heistCraft$comeToLook(final CallbackInfo info) {
    if (!getWorld().isClient && !((Object) this instanceof CountingOrderEntity)) {
      goalSelector.add(3, new ComeToLookGoal(this));
    }
  }
}
