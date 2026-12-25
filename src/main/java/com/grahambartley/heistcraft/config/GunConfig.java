package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record GunConfig(
    int gunDamage, boolean explosivesBreakBlocks, boolean explosivesBreakBlocksInWard) {

  public static final Setting<Integer> GUN_DAMAGE =
      Setting.integer("gunDamage", 100, 10, 500).unit(SettingUnit.PERCENT);
  public static final Setting<Boolean> EXPLOSIVES_BREAK_BLOCKS =
      Setting.bool("explosivesBreakBlocks", true);
  public static final Setting<Boolean> EXPLOSIVES_BREAK_BLOCKS_IN_WARD =
      Setting.bool("explosivesBreakBlocksInWard", false);

  static final ConfigSection SECTION =
      ConfigSection.world(
          "guns", GUN_DAMAGE, EXPLOSIVES_BREAK_BLOCKS, EXPLOSIVES_BREAK_BLOCKS_IN_WARD);

  public static final GunConfig DEFAULT = from(Setting::defaultValue);

  static GunConfig from(final SettingReader settings) {
    return new GunConfig(
        settings.get(GUN_DAMAGE),
        settings.get(EXPLOSIVES_BREAK_BLOCKS),
        settings.get(EXPLOSIVES_BREAK_BLOCKS_IN_WARD));
  }

  public double scaled(final double damage) {
    return damage * gunDamage / 100.0;
  }

  public boolean explosivesBreak(final boolean warded) {
    return warded ? explosivesBreakBlocksInWard : explosivesBreakBlocks;
  }
}
