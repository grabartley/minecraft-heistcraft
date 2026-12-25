package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.ConfigValues;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record GunConfig(
    boolean gunsEnabled,
    int gunDamage,
    boolean gunJamsEnabled,
    int gunCleanShots,
    int gunJamStart,
    int gunJamMax,
    boolean explosivesBreakBlocks,
    boolean explosivesBreakBlocksInWard) {

  private static final String JAM_START_ABOVE_MAX = "heistcraft.bounds.gun_jam_start_above_max";

  public static final Setting<Boolean> GUNS_ENABLED = Setting.bool("gunsEnabled", true);
  public static final Setting<Integer> GUN_DAMAGE =
      Setting.integer("gunDamage", 100, 10, 500).unit(SettingUnit.PERCENT);
  public static final Setting<Boolean> GUN_JAMS_ENABLED = Setting.bool("gunJamsEnabled", true);
  public static final Setting<Integer> GUN_CLEAN_SHOTS =
      Setting.integer("gunCleanShots", 60, 10, 500);
  public static final Setting<Integer> GUN_JAM_START =
      Setting.integer("gunJamStart", 2, 0, 50)
          .unit(SettingUnit.PERCENT)
          .rule(GunConfig::jamsInOrder, JAM_START_ABOVE_MAX, GunConfig::lowerJamStart);
  public static final Setting<Integer> GUN_JAM_MAX =
      Setting.integer("gunJamMax", 15, 0, 90)
          .unit(SettingUnit.PERCENT)
          .rule(GunConfig::jamsInOrder, JAM_START_ABOVE_MAX, GunConfig::lowerJamStart);
  public static final Setting<Boolean> EXPLOSIVES_BREAK_BLOCKS =
      Setting.bool("explosivesBreakBlocks", true);
  public static final Setting<Boolean> EXPLOSIVES_BREAK_BLOCKS_IN_WARD =
      Setting.bool("explosivesBreakBlocksInWard", false);

  static final ConfigSection SECTION =
      ConfigSection.world(
          "guns",
          GUNS_ENABLED,
          GUN_DAMAGE,
          GUN_JAMS_ENABLED,
          GUN_CLEAN_SHOTS,
          GUN_JAM_START,
          GUN_JAM_MAX,
          EXPLOSIVES_BREAK_BLOCKS,
          EXPLOSIVES_BREAK_BLOCKS_IN_WARD);

  public static final GunConfig DEFAULT = from(Setting::defaultValue);

  static GunConfig from(final SettingReader settings) {
    return new GunConfig(
        settings.get(GUNS_ENABLED),
        settings.get(GUN_DAMAGE),
        settings.get(GUN_JAMS_ENABLED),
        settings.get(GUN_CLEAN_SHOTS),
        settings.get(GUN_JAM_START),
        settings.get(GUN_JAM_MAX),
        settings.get(EXPLOSIVES_BREAK_BLOCKS),
        settings.get(EXPLOSIVES_BREAK_BLOCKS_IN_WARD));
  }

  public double scaled(final double damage) {
    return damage * gunDamage / 100.0;
  }

  public boolean explosivesBreak(final boolean warded) {
    return warded ? explosivesBreakBlocksInWard : explosivesBreakBlocks;
  }

  private static boolean jamsInOrder(final ConfigValues values) {
    return values.get(GUN_JAM_START) <= values.get(GUN_JAM_MAX);
  }

  private static ConfigValues lowerJamStart(final ConfigValues values) {
    return values.with(GUN_JAM_START, values.get(GUN_JAM_MAX));
  }
}
