package com.grahambartley.heistcraft.gore;

import com.grahambartley.heistcraft.gunsmith.AmmoType;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Round;
import org.jetbrains.annotations.Nullable;

public record GunWound(double limbChance, double headChance, boolean scattered) {

  public static final double LIMB_CHANCE = 0.2;
  public static final double HOLLOW_POINT_LIMB_CHANCE = 0.4;
  public static final double HEAD_CHANCE = 0.5;
  public static final double SHOTGUN_REACH = 5.0;
  public static final int SHOTGUN_PELLETS = 5;

  public static GunWound of(
      @Nullable final Firearm gun,
      @Nullable final Round round,
      final double distance,
      final int pellets,
      final double limbMultiplier) {
    return new GunWound(
        limbChance(gun, round, distance, pellets) * limbMultiplier,
        gun == Firearm.MARKSMAN_RIFLE ? HEAD_CHANCE : 0.0,
        gun == Firearm.PUMP_SHOTGUN && pellets > 1);
  }

  private static double limbChance(
      @Nullable final Firearm gun,
      @Nullable final Round round,
      final double distance,
      final int pellets) {
    if (round != null && round.type() == AmmoType.HOLLOW_POINT) {
      return HOLLOW_POINT_LIMB_CHANCE;
    }
    final boolean closeBlast =
        gun == Firearm.PUMP_SHOTGUN && distance <= SHOTGUN_REACH && pellets >= SHOTGUN_PELLETS;
    return closeBlast || gun == Firearm.MARKSMAN_RIFLE ? LIMB_CHANCE : 0.0;
  }
}
