package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.hearing.HeardNoises;
import com.grahambartley.heistcraft.thrown.ThrownPropEntity;
import com.grahambartley.heistcraft.vault.kit.gear.BreachingChargeEntity;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public final class BlastNoise {

  private static final double HEARD_AT = 80.0;

  private BlastNoise() {}

  public static void burst(
      final ServerWorld world,
      final Vec3d at,
      @Nullable final Entity source,
      @Nullable final Entity causedBy) {
    final BlockPos from = BlockPos.ofFloored(at);
    if (VaultSites.of(world).activeAt(from).isPresent()) {
      HeardNoises.lureGuards(world, from, HEARD_AT);
      VaultHeat.raiseToBandAt(world, from, HeatBand.ALARM, causeOf(source, causedBy));
    }
  }

  private static HeatCause causeOf(@Nullable final Entity source, @Nullable final Entity causedBy) {
    if (source instanceof BreachingChargeEntity charge) {
      return HeatSource.BREACHING_CHARGE.by(charge.placer());
    }
    return causedBy == null && source instanceof ThrownPropEntity thrown
        ? HeatSource.EXPLOSIVE.by(thrown.thrower())
        : HeatSource.EXPLOSIVE.by(causedBy);
  }
}
