package com.grahambartley.heistcraft.gunsmith;

import com.grahambartley.heistcraft.passive.Cuts;
import com.grahambartley.heistcraft.passive.LoudPassives;
import com.grahambartley.heistcraft.skill.DoorwayRush;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunInfo;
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

  private static final double UNCHANGED = 1.0;

  private GunHandling() {}

  public static void register() {
    GunEvents.STATS.register(GunHandling::inTheHandsOf);
  }

  static GunStats inTheHandsOf(
      final LivingEntity holder, final ItemStack gun, final GunStats stats) {
    if (!(holder instanceof PlayerEntity player) || !GunDamage.ours(gun)) {
      return stats;
    }
    final GunStats unmodded = GunInfo.of(player.getWorld(), gun).map(GunInfo::stats).orElse(stats);
    return handled(
        unmodded,
        stats,
        LoudPassives.reloadTimeLeft(player),
        LoudPassives.recoilLeft(player),
        DoorwayRush.isOn(player) ? LoudPassives.doorwayAimTimeLeft(player) : UNCHANGED);
  }

  static GunStats handled(
      final GunStats unmodded,
      final GunStats stats,
      final double reloadLeft,
      final double recoilLeft,
      final double aimLeft) {
    return cut(
        unmodded,
        cut(unmodded, cut(unmodded, stats, RELOADS, reloadLeft), RECOIL, recoilLeft),
        AIMING,
        aimLeft);
  }

  private static GunStats cut(
      final GunStats unmodded,
      final GunStats stats,
      final List<GunStat> changed,
      final double left) {
    if (left == UNCHANGED) {
      return stats;
    }
    GunStats cut = stats;
    for (final GunStat stat : changed) {
      cut = cut.with(stat, Cuts.after(unmodded.get(stat), stats.get(stat), left));
    }
    return cut;
  }
}
