package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.village.theft.VillageGolems;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(VillagerEntity.class)
public abstract class VillageGrudgeMixin {

  @ModifyReturnValue(method = "getReputation", at = @At("RETURN"))
  private int heistCraft$holdTheGrudge(final int reputation, final PlayerEntity player) {
    return reputation - VillageGolems.grudgeAgainst((VillagerEntity) (Object) this, player);
  }
}
