package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.vault.disguise.CoverBlowing;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class VaultWitnesses {

  private VaultWitnesses() {}

  public static List<CountingOrderEntity> of(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    return world.getEntitiesByClass(
        CountingOrderEntity.class,
        Box.from(site.bounds()),
        npc -> npc.isAlive() && sees(npc, player));
  }

  public static List<CountingOrderEntity> besides(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final Entity victim) {
    return of(world, site, player).stream().filter(npc -> !npc.equals(victim)).toList();
  }

  public static boolean caught(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    final List<CountingOrderEntity> witnesses = of(world, site, player);
    if (witnesses.isEmpty()) {
      return false;
    }
    witnesses.forEach(CountingOrderEntity::witnessedCrime);
    CoverBlowing.crimeSeen(world, site, player);
    return true;
  }

  private static boolean sees(final CountingOrderEntity npc, final ServerPlayerEntity player) {
    final Vec3d facing = npc.facing();
    final Vec3d toward = player.getPos().subtract(npc.getPos());
    return SightRules.inView(
            facing.x, facing.z, toward.x, toward.z, player.isSneaking(), player.isInvisible())
        && npc.canSee(player);
  }
}
