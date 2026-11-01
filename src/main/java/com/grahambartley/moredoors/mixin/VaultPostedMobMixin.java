package com.grahambartley.moredoors.mixin;

import com.grahambartley.moredoors.vault.enemy.VaultPostings;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public class VaultPostedMobMixin {

  @Inject(method = "mobTick", at = @At("HEAD"))
  private void moreDoors$standDownIfStale(final CallbackInfo info) {
    VaultPostings.standDownIfStale((MobEntity) (Object) this);
  }
}
