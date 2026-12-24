package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.hearing.VillagerCover;
import net.minecraft.entity.ai.brain.task.PanicTask;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PanicTask.class)
abstract class GunfireVillagerMixin {

  @Inject(
      method =
          "run(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/passive/VillagerEntity;J)V",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/entity/ai/brain/Brain;doExclusively(Lnet/minecraft/entity/ai/brain/Activity;)V"))
  private void heistCraft$panicBeforeHiding(
      final ServerWorld world,
      final VillagerEntity villager,
      final long time,
      final CallbackInfo info) {
    VillagerCover.leaveToPanic(villager);
  }
}
