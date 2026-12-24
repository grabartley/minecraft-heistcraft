package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.alarm.VaultBells;
import net.minecraft.block.BellBlock;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BellBlock.class)
public class VaultBellMixin {

  @Inject(
      method =
          "ring(Lnet/minecraft/entity/Entity;Lnet/minecraft/world/World;"
              + "Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z",
      at = @At("HEAD"),
      cancellable = true)
  private void heistCraft$stayQuietWhenCut(
      final Entity entity,
      final World world,
      final BlockPos pos,
      final Direction direction,
      final CallbackInfoReturnable<Boolean> info) {
    if (world instanceof ServerWorld server && VaultBells.isCut(server, pos)) {
      info.setReturnValue(false);
    }
  }

  @Inject(
      method =
          "ring(Lnet/minecraft/entity/Entity;Lnet/minecraft/world/World;"
              + "Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z",
      at = @At("RETURN"))
  private void heistCraft$raiseTheAlarm(
      final Entity entity,
      final World world,
      final BlockPos pos,
      final Direction direction,
      final CallbackInfoReturnable<Boolean> info) {
    if (info.getReturnValue() && world instanceof ServerWorld server) {
      VaultBells.rung(server, pos, entity);
    }
  }
}
