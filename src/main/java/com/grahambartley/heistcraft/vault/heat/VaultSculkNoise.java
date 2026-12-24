package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.thrown.ThrownPropEntity;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Ownable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class VaultSculkNoise {

  private VaultSculkNoise() {}

  public static void heard(final ServerWorld world, final BlockPos sensor, final Entity source) {
    whoMadeIt(source)
        .ifPresent(
            player -> {
              VaultHeat.add(world, sensor, HeatSource.SCULK_NOISE.by(Optional.of(player)));
              VaultSculkCreep.grow(world, source.getBlockPos());
            });
  }

  private static Optional<UUID> whoMadeIt(final Entity source) {
    final Entity maker = source instanceof Ownable thrown ? thrown.getOwner() : source;
    if (maker == null) {
      return source instanceof ThrownPropEntity prop ? prop.thrower() : Optional.empty();
    }
    return maker
        .streamSelfAndPassengers()
        .filter(VaultSculkNoise::isHeard)
        .findFirst()
        .map(Entity::getUuid);
  }

  private static boolean isHeard(final Entity entity) {
    return entity instanceof PlayerEntity player && !VaultWards.isExempt(player);
  }
}
