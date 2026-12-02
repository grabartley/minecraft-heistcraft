package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.enemy.VaultPostings;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public class VaultPostedMobMixin {

  @Inject(method = "mobTick", at = @At("HEAD"))
  private void heistCraft$standDownIfStale(final CallbackInfo info) {
    VaultPostings.standDownIfStale((MobEntity) (Object) this);
  }
}
