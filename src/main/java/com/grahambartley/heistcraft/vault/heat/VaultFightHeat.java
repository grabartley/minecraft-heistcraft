package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.GuardSight;
import com.grahambartley.heistcraft.vault.enemy.VaultWitnesses;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class VaultFightHeat {

  private VaultFightHeat() {}

  public static void register() {
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (entity, source, base, taken, blocked) -> onHurt(entity, source));
    ServerLivingEntityEvents.AFTER_DEATH.register(VaultFightHeat::onHurt);
  }

  private static void onHurt(final LivingEntity victim, final DamageSource source) {
    if (victim instanceof CountingOrderEntity npc
        && source.getAttacker() instanceof ServerPlayerEntity player
        && !VaultWards.isExempt(player)
        && npc.getWorld() instanceof ServerWorld world) {
      npc.site()
          .filter(site -> !site.run().retired())
          .ifPresent(
              site ->
                  GuardSight.report(
                      world,
                      site,
                      player,
                      HeatSource.FIGHTING,
                      VaultWitnesses.besides(world, site, player, victim)));
    }
  }
}
