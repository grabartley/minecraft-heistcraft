package com.grahambartley.heistcraft.config;

public record GunConfig(
    int gunDamage, boolean explosivesBreakBlocks, boolean explosivesBreakBlocksInWard) {

  public static final int DEFAULT_GUN_DAMAGE = 100;
  public static final int LOWEST_GUN_DAMAGE = 10;
  public static final int HIGHEST_GUN_DAMAGE = 500;
  public static final boolean DEFAULT_EXPLOSIVES_BREAK_BLOCKS = true;
  public static final boolean DEFAULT_EXPLOSIVES_BREAK_BLOCKS_IN_WARD = false;

  public static final GunConfig DEFAULT =
      new GunConfig(
          DEFAULT_GUN_DAMAGE,
          DEFAULT_EXPLOSIVES_BREAK_BLOCKS,
          DEFAULT_EXPLOSIVES_BREAK_BLOCKS_IN_WARD);

  public GunConfig {
    gunDamage = Math.clamp(gunDamage, LOWEST_GUN_DAMAGE, HIGHEST_GUN_DAMAGE);
  }

  public GunConfig withGunDamage(final int updated) {
    return new GunConfig(updated, explosivesBreakBlocks, explosivesBreakBlocksInWard);
  }

  public GunConfig withExplosivesBreakBlocks(final boolean updated) {
    return new GunConfig(gunDamage, updated, explosivesBreakBlocksInWard);
  }

  public GunConfig withExplosivesBreakBlocksInWard(final boolean updated) {
    return new GunConfig(gunDamage, explosivesBreakBlocks, updated);
  }

  public double scaled(final double damage) {
    return damage * gunDamage / 100.0;
  }

  public boolean explosivesBreak(final boolean warded) {
    return warded ? explosivesBreakBlocksInWard : explosivesBreakBlocks;
  }
}
