package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.vault.seal.VaultWards;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Ownable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class VaultSculkNoise {

  private VaultSculkNoise() {}

  public static void heard(final ServerWorld world, final BlockPos sensor, final Entity source) {
    if (isAPlayersDoing(source)) {
      VaultHeat.add(world, sensor, HeatSource.SCULK_NOISE);
      VaultSculkCreep.grow(world, source.getBlockPos());
    }
  }

  private static boolean isAPlayersDoing(final Entity source) {
    final Entity maker = source instanceof Ownable thrown ? thrown.getOwner() : source;
    return maker != null && maker.streamSelfAndPassengers().anyMatch(VaultSculkNoise::isHeard);
  }

  private static boolean isHeard(final Entity entity) {
    return entity instanceof PlayerEntity player && !VaultWards.isExempt(player);
  }
}
