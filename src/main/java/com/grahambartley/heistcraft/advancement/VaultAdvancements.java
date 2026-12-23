package com.grahambartley.heistcraft.advancement;

import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.kit.HeistLedger;
import com.grahambartley.heistcraft.vault.kit.HeistTally;
import com.grahambartley.heistcraft.vault.loot.BoxLevels;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class VaultAdvancements {

  private VaultAdvancements() {}

  public static void register() {
    VaultEvents.ENTERED.register(
        (world, site, player) ->
            ModCriteria.MILESTONE.trigger(player, DoorMilestone.VAULT_ENTERED));
    VaultEvents.DOOR_DRILLED.register(
        (world, site, player) ->
            ModCriteria.MILESTONE.trigger(player, DoorMilestone.VAULT_DOOR_DRILLED));
    VaultEvents.AUDITOR_DEFEATED.register(
        (world, site, player) ->
            ModCriteria.MILESTONE.trigger(player, DoorMilestone.AUDITOR_DEFEATED));
    VaultEvents.DEED_USED.register(
        (world, site, player) ->
            ModCriteria.MILESTONE.trigger(player, DoorMilestone.VAULT_RETIRED));
    VaultEvents.BOX_TAKEN.register(VaultAdvancements::onBoxTaken);
    VaultEvents.LEFT.register(VaultAdvancements::onLeft);
    VaultEvents.GOT_AWAY.register(
        (world, site, player) ->
            HeistMilestones.ofGetaway(site.run().quietRun(player.getUuid()))
                .ifPresent(milestone -> ModCriteria.MILESTONE.trigger(player, milestone)));
    VaultEvents.ARMED.register((world, site) -> HeistLedger.of(world).closeAll(site.key()));
    ServerLivingEntityEvents.AFTER_DEATH.register(VaultAdvancements::onDeath);
  }

  private static void onBoxTaken(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final BlockPos box,
      final boolean topPrize) {
    final VaultType type = VaultTypes.of(world, site.type());
    if (topPrize) {
      HeistMilestones.ofTopPrize(type, site.run().quietPrizes().contains(player.getUuid()))
          .ifPresent(milestone -> ModCriteria.MILESTONE.trigger(player, milestone));
    }
    type.milestones()
        .everyMetal()
        .ifPresent(
            milestone -> {
              final LockMetal level = BoxLevels.metalAt(world, site, box);
              final HeistTally tally =
                  HeistLedger.of(world)
                      .update(site.key(), player.getUuid(), run -> run.looted(level));
              if (tally.hasLooted(type.metals())) {
                ModCriteria.MILESTONE.trigger(player, milestone);
              }
            });
  }

  private static void onLeft(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    final HeistLedger ledger = HeistLedger.of(world);
    final VaultRun run = VaultSites.of(world).byKey(site.key()).orElse(site).run();
    final boolean failsafeBegun = run.failsafeRunning() && world.getTime() >= run.failsafeAtTick();
    final boolean fell = ledger.tally(site.key(), player.getUuid()).fell() || !player.isAlive();
    HeistMilestones.ofEscape(VaultTypes.of(world, site.type()), failsafeBegun, fell)
        .ifPresent(milestone -> ModCriteria.MILESTONE.trigger(player, milestone));
    ledger.close(site.key(), player.getUuid());
  }

  private static void onDeath(final LivingEntity entity, final DamageSource source) {
    if (entity instanceof ServerPlayerEntity player) {
      final ServerWorld world = player.getServerWorld();
      VaultSites.of(world)
          .at(player.getBlockPos())
          .ifPresent(
              site ->
                  HeistLedger.of(world).update(site.key(), player.getUuid(), HeistTally::fallen));
    }
  }
}
