package com.grahambartley.moredoors.vault.enemy;

import com.grahambartley.moredoors.lock.PickAttempts;
import com.grahambartley.moredoors.vault.alarm.VaultAudience;
import com.grahambartley.moredoors.vault.seal.VaultWards;
import com.grahambartley.moredoors.vault.site.VaultSite;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class VaultWitnesses {

  private static final double NEAR_ANCHOR = PickAttempts.STRAY_ALLOWANCE + 2.0;

  private VaultWitnesses() {}

  public static boolean seen(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    return seenBesides(world, site, player, Optional.empty());
  }

  public static boolean seenBesides(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final Optional<Entity> excluded) {
    final boolean[] witnessed = {false};
    world
        .getEntitiesByClass(
            CountingOrderEntity.class,
            Box.from(site.bounds()),
            npc -> npc.isAlive() && excluded.filter(npc::equals).isEmpty() && sees(npc, player))
        .forEach(
            npc -> {
              npc.witnessedCrime();
              witnessed[0] = true;
            });
    return witnessed[0];
  }

  public static boolean seenNear(
      final ServerWorld world, final VaultSite site, final BlockPos anchor) {
    return VaultAudience.of(world, site).stream()
        .filter(player -> !VaultWards.isExempt(player))
        .filter(player -> player.getBlockPos().isWithinDistance(anchor, NEAR_ANCHOR))
        .anyMatch(player -> seen(world, site, player));
  }

  private static boolean sees(final CountingOrderEntity npc, final ServerPlayerEntity player) {
    final Vec3d facing = npc.facing();
    final Vec3d toward = player.getPos().subtract(npc.getPos());
    return SightRules.inView(
            facing.x, facing.z, toward.x, toward.z, player.isSneaking(), player.isInvisible())
        && npc.canSee(player);
  }
}
