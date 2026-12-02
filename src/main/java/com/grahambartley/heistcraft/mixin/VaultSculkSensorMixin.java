package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.vault.heat.VaultSculkNoise;
import net.minecraft.block.BlockState;
import net.minecraft.block.SculkSensorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SculkSensorBlock.class)
public class VaultSculkSensorMixin {

  @Inject(method = "setActive", at = @At("HEAD"))
  private void heistCraft$countTheNoise(
      final Entity source,
      final World world,
      final BlockPos pos,
      final BlockState state,
      final int power,
      final int frequency,
      final CallbackInfo info) {
    if (world instanceof ServerWorld server) {
      VaultSculkNoise.heard(server, pos, source);
    }
  }
}
