package com.grahambartley.heistcraft.plan.follow;

import com.grahambartley.heistcraft.sight.Sight;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

public final class PlanPresence {

  private PlanPresence() {}

  public static boolean inside(final ServerWorld world, final VaultSite site, final UUID member) {
    final ServerPlayerEntity online = world.getServer().getPlayerManager().getPlayer(member);
    return online == null
        ? site.run().heldUntil().getOrDefault(member, Long.MIN_VALUE) > world.getTime()
        : online.getServerWorld() == world && inside(site, online);
  }

  static boolean inside(final VaultSite site, final ServerPlayerEntity player) {
    return player.isAlive() && !VaultWards.isExempt(player) && site.contains(player.getBlockPos());
  }

  static boolean outOfDoors(final ServerWorld world, final VaultSite site, final BlockPos pos) {
    return !site.rooms().isEmpty()
            && site.rooms().stream().noneMatch(room -> room.box().contains(pos))
        || OpenSky.above(
            pos, (x, z) -> world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z));
  }

  static PlanVisit whereNow(
      final ServerWorld world, final VaultSite site, final UUID member, final PlanVisit visit) {
    if (!visit.inside() || inside(world, site, member)) {
      return visit;
    }
    return world.getServer().getPlayerManager().getPlayer(member) == null
        ? visit.loggedOut()
        : visit.left();
  }

  static Optional<VaultWay> wayBeside(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    VaultWay nearest = null;
    double best = VaultWay.REACH * VaultWay.REACH;
    for (final VaultWay way : VaultWay.values()) {
      for (final BlockPos mark : way.marks(site)) {
        final Vec3d floor = mark.toBottomCenterPos();
        final double distance = floor.squaredDistanceTo(player.getPos());
        if (distance <= best
            && Sight.clear(world, player.getEyePos(), floor.add(0.0, VaultWay.SIGHT_HEIGHT, 0.0))) {
          nearest = way;
          best = distance;
        }
      }
    }
    return Optional.ofNullable(nearest);
  }
}
