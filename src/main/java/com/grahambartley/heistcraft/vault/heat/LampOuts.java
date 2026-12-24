package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.awareness.GuardSight;
import com.grahambartley.heistcraft.jam.JamEvents;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.awareness.api.SightRange;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class LampOuts {

  private static final double JUST_OUTSIDE = 0.51;

  private LampOuts() {}

  public static void register() {
    JamEvents.LAMP_OUT.register(LampOuts::wentOut);
  }

  private static void wentOut(
      final ServerWorld world, final BlockPos lamp, final Optional<UUID> jammer) {
    VaultSites.of(world)
        .activeAt(lamp)
        .filter(site -> !site.run().band().atLeast(HeatBand.STIRRING))
        .flatMap(site -> whoSaw(world, lamp))
        .ifPresent(
            guard ->
                VaultHeat.raiseToBandAt(
                    world, lamp, HeatBand.STIRRING, HeatSource.LAMP_OUT.by(jammer)));
  }

  private static Optional<CountingOrderEntity> whoSaw(
      final ServerWorld world, final BlockPos lamp) {
    return Stream.of(Direction.values())
        .map(side -> Vec3d.ofCenter(lamp).offset(side, JUST_OUTSIDE))
        .flatMap(face -> GuardSight.whoSees(world, face, SightRange.FULL).stream())
        .findFirst();
  }
}
