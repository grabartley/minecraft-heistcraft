package com.grahambartley.moredoors.vault.heat;

import com.grahambartley.moredoors.vault.seal.VaultWards;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class VaultTripwireHeat {

  private VaultTripwireHeat() {}

  public static void tripped(final ServerWorld world, final BlockPos wire) {
    final boolean byPlayer =
        !world
            .getEntitiesByClass(
                PlayerEntity.class, new Box(wire), player -> !VaultWards.isExempt(player))
            .isEmpty();
    if (byPlayer) {
      VaultHeat.add(world, wire, HeatSource.TRIPWIRE);
    }
  }
}
