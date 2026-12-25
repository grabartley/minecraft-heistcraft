package com.grahambartley.heistcraft.gunsmith;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.passive.LoudPassives;
import com.grahambartley.heistcraft.skill.DoorwayRush;
import com.grahambartley.heistcraft.skill.SkillGround;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public final class GunDamage {

  private GunDamage() {}

  public static void register() {
    GunEvents.HIT.register(
        (hit, damage) ->
            rushed(
                hit.shooter(),
                hit.target(),
                hit.gun(),
                scaled(hit.gun(), damage, ServerConfigHolder.current().guns())));
  }

  public static double scaled(final ItemStack gun, final double damage, final GunConfig config) {
    return ours(gun) ? config.scaled(damage) : damage;
  }

  static double rushed(
      final LivingEntity shooter, final Entity target, final ItemStack gun, final double damage) {
    return ours(gun)
            && shooter instanceof PlayerEntity player
            && !SkillGround.betweenPlayers(player, target)
            && DoorwayRush.isOn(player)
        ? damage * LoudPassives.doorwayDamage(player)
        : damage;
  }

  static boolean ours(final ItemStack gun) {
    return gun.getItem() instanceof GunItem item
        && HeistCraft.MOD_ID.equals(item.gun().getNamespace());
  }
}
