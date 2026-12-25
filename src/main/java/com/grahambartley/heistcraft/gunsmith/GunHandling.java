package com.grahambartley.heistcraft.gunsmith;

import com.grahambartley.heistcraft.passive.LoudPassives;
import com.grahambartley.heistcraft.skill.DoorwayRush;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public final class GunHandling {

  private static final List<GunStat> RELOADS =
      List.of(GunStat.RELOAD_TICKS, GunStat.EMPTY_RELOAD_TICKS, GunStat.SPEEDLOADER_RELOAD_TICKS);
  private static final List<GunStat> RECOIL = List.of(GunStat.RECOIL);
  private static final List<GunStat> AIMING =
      List.of(GunStat.AIM_TICKS, GunStat.SPRINT_TO_FIRE_TICKS);

  private GunHandling() {}

  public static void register() {
    GunEvents.STATS.register(GunHandling::inTheHandsOf);
  }

  static GunStats inTheHandsOf(
      final LivingEntity holder, final ItemStack gun, final GunStats stats) {
    if (!(holder instanceof PlayerEntity player) || !GunDamage.ours(gun)) {
      return stats;
    }
    final GunStats handled =
        scaled(
            scaled(stats, RELOADS, LoudPassives.reloadTimeLeft(player)),
            RECOIL,
            LoudPassives.recoilLeft(player));
    return DoorwayRush.isOn(player)
        ? scaled(handled, AIMING, LoudPassives.doorwayAimTimeLeft(player))
        : handled;
  }

  private static GunStats scaled(
      final GunStats stats, final List<GunStat> changed, final double left) {
    GunStats scaled = stats;
    for (final GunStat stat : changed) {
      scaled = scaled.with(stat, stats.get(stat) * left);
    }
    return scaled;
  }
}
