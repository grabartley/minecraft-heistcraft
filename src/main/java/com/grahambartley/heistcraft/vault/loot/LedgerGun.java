package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.enemy.AuditorEntity;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class LedgerGun {

  private LedgerGun() {}

  public static void register() {
    ServerLivingEntityEvents.AFTER_DEATH.register(LedgerGun::died);
  }

  private static void died(final LivingEntity victim, final DamageSource source) {
    if (!(victim.getWorld() instanceof ServerWorld world)) {
      return;
    }
    if (victim instanceof AuditorEntity auditor) {
      auditor
          .site()
          .ifPresent(
              site -> VaultAudience.robbing(world, site).forEach(player -> drop(auditor, player)));
    }
    if (victim instanceof Monster
        && source.getAttacker() instanceof PlayerEntity
        && isLedgerGun(source.getWeaponStack())) {
      final ItemStack emerald = new ItemStack(Items.EMERALD);
      StolenStamp.stamp(emerald);
      victim.dropStack(emerald);
    }
  }

  private static void drop(final AuditorEntity auditor, final ServerPlayerEntity player) {
    final ItemEntity gun = auditor.dropStack(new ItemStack(Gunsmithing.gun(Firearm.LEDGER_GUN)));
    if (gun != null) {
      gun.setOwner(player.getUuid());
      gun.setNeverDespawn();
    }
  }

  private static boolean isLedgerGun(final ItemStack weapon) {
    return weapon != null && weapon.isOf(Gunsmithing.gun(Firearm.LEDGER_GUN));
  }
}
