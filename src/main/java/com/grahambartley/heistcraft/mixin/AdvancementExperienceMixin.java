package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.advancement.AdvancementExperience;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.advancement.PlayerAdvancementTracker;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerAdvancementTracker.class)
public abstract class AdvancementExperienceMixin {

  @Shadow private ServerPlayerEntity owner;

  @Inject(
      method = "grantCriterion",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/advancement/AdvancementRewards;apply(Lnet/minecraft/server/network/ServerPlayerEntity;)V"))
  private void heistCraft$payExperience(
      final AdvancementEntry advancement,
      final String criterionName,
      final CallbackInfoReturnable<Boolean> callback) {
    AdvancementExperience.pay(owner, advancement);
  }
}
