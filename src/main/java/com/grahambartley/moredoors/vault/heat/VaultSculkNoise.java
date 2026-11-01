package com.grahambartley.moredoors.vault.heat;

import com.grahambartley.moredoors.vault.seal.VaultWards;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class VaultSculkNoise {

  private VaultSculkNoise() {}

  public static void heard(final ServerWorld world, final BlockPos sensor, final Entity source) {
    if (!(source instanceof LivingEntity living && VaultWards.isExempt(living))) {
      VaultHeat.add(world, sensor, HeatSource.SCULK_NOISE);
      VaultSculkCreep.grow(world, source == null ? sensor : source.getBlockPos());
    }
  }
}
