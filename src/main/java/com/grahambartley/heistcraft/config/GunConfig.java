package com.grahambartley.heistcraft.config;

public record GunConfig(int gunDamage) {

  public static final int DEFAULT_GUN_DAMAGE = 100;
  public static final int LOWEST_GUN_DAMAGE = 10;
  public static final int HIGHEST_GUN_DAMAGE = 500;

  public static final GunConfig DEFAULT = new GunConfig(DEFAULT_GUN_DAMAGE);

  public GunConfig {
    gunDamage = Math.clamp(gunDamage, LOWEST_GUN_DAMAGE, HIGHEST_GUN_DAMAGE);
  }

  public GunConfig withGunDamage(final int updated) {
    return new GunConfig(updated);
  }

  public double scaled(final double damage) {
    return damage * gunDamage / 100.0;
  }
}
