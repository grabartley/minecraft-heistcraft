package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.jam.RedstoneJams;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class VaultTripwireHeat {

  private VaultTripwireHeat() {}

  public static void tripped(final ServerWorld world, final BlockPos wire) {
    if (!RedstoneJams.jammed(world, wire)
        && VaultSites.of(world).at(wire).isPresent()
        && playerOn(world, wire)) {
      VaultHeat.add(world, wire, HeatSource.TRIPWIRE);
    }
  }

  private static boolean playerOn(final ServerWorld world, final BlockPos wire) {
    return !world
        .getEntitiesByClass(
            PlayerEntity.class, new Box(wire), player -> !VaultWards.isExempt(player))
        .isEmpty();
  }
}
